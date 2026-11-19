# Executive Research Report — Download Module (Wave 1)

> **D-084 update (19:45, lead):** after D-084 the current counts are 2,609 prioritised (680 held); P0 446 / P1 1,446 / P2 536 / P3 98 / P4 83; R1a 350, R1b 101, R2 649 (R2a 426 / R2b 223), R3 481, R4 162, R5 25, R5+ 63, Unscheduled 83, legal review 15; not prioritised 254 (21 excluded as circumvention, 18 deferred). Figures below that say 2,615 / 648 / 26 / 64 / 20 are the pre-D-084 state.

| Field | Value |
|---|---|
| Phase | Deliverables_Map item 1 (Phase 4, final at 11) — executive summary for the Phase 11 package, fast track D-075, download module only |
| Owner role | CRO (BD-04), prepared by the Board for the sponsor |
| Date | 2026-11-18 |
| Status | **DRAFT — fast track D-075, not yet reviewed** — **Sync-pass note (2026-11-18, evening): written at 11:58; its counts (2,727-row master, 2,847 rows prioritised, FR-001…FR-381, 1,099 test cases) are superseded by correction round 3 and the sync pass (master 2,738; 2,615 prioritised; FR-001…FR-384; 1,117 cases); re-issue pending (PENDING_TASKS SY-6)** |
| Inputs used | `/home/claude/research/` (team1–team8 reports, board_A/B/C reviews, six APK readings, innovations_summary.md, requirements_report.md, build_plan_brief.md); `/home/claude/out/baseline_master.csv`; `/home/claude/project/SPIKES/SUMMARY.md`; `BEYOND_ADM/08_…`, `09_…`, `12_…`, `13_…` files; `PROJECT_CONTROL/BATCH_REPORTS/` reviews; `PROJECT_CONTROL/DEVICE_TESTS/` |
| Limits | A summary, not new research. Every number is quoted from the file named beside it. "Confirmed" in our files means **read** from a source or an APK, never tested. The six APK readings are static (nothing executed). Phases 1–7 do not exist in project form (Final_Board_Approval_Report §1), so this report summarises pre-Phase-1 research (D-074) plus the overnight Phase 8–10 drafts. No device was used |


> **Count note — Board ruling D-091 (2026-11-18), final sync:** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107); draft baseline 1,267; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,138 test cases (787 active). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## ملخص عربي

هذا ملخص تنفيذي لكل ما بُحث عن وحدة التنزيل حتى صباح 18 نوفمبر 2026. **السوق:** ADM هو الأوسع انتشاراً (أكثر من 100 مليون تثبيت) ومجاني بإعلانات، و1DM يليه (أكثر من 50 مليوناً)، وFDM نظيف بلا إعلانات لكنه أصغر، وIDM وJDownloader على الحاسوب فقط. أكبر شكاوى المستخدمين: توقف التنزيل في الخلفية، وانتهاء الروابط، والإعلانات. **خط الأساس:** 2,727 ميزة، منها 479 في ADM نفسه (الحد الأدنى T0). **قراءة ملفات APK** كشفت أن ADM يحمل نحو اثنتي عشرة حزمة إعلانات وتتبّع، وأن ترجمته العربية شبه كاملة (99.5%)، بينما Turbo بلا عربية، و1DM+ عربيته 37.5% فقط، والنسخة التي قرأناها من 1DM+ معدَّلة من طرف ثالث. **الابتكار:** 120 فكرة، أقوى تميّزها في اقتصاد البيانات والمشاركة بلا إنترنت لا في السرعة، وفحص الجِدّة محدود. **المعمارية:** نواة Kotlin/JVM خالصة، محرك تنزيل آلة حالات محفوظة في قاعدة البيانات، ومتصفح WebView، وحزمة استخراج GPL منفصلة (بشرط رأي محامٍ). **خارطة الطريق:** R0 إلى R5، بتقدير 90–116 أسبوعاً لمطوّر واحد مع AI، وهو تقدير غير مقيس. **الاختبارات:** تجارب على خادم Linux فقط: الاستئناف سليم في 55 من 55 ملفاً بعد 1,306 قتلاً مفاجئاً، والمحدِّد يفشل مع دفعة ثانية كاملة، وعميل JDK تجاوز إعداد البروكسي بصمت. لا شيء جُرِّب على هاتف. **المجهول الأكبر:** سلوك الهواتف الحقيقية، وOkHttp، والنسخة الأصلية من 1DM، ورأي المحامي، وتسجيل المطوّر من اليمن.

---

## 1. Where the research stands

Research ran in two layers on 2026-11-18.

- **Pre-Phase-1 research** (before the 09:16 authorisation): 8 team reports, 3 Board reviews, 6 APK readings, a baseline of 2,711 features, 120 innovations and a build plan, registered as input "not treated as verified" (Decision_Log D-074).
- **Overnight fast track** (D-075): Phases 8, 9 and 10 drafted, independently reviewed and corrected twice; JVM-only spikes run (AUTONOMOUS_PLAN Log). Ten teams for Phases 1, 2, 5, 6 and 7 were stopped by the system at a workspace restart and not restarted (AUTONOMOUS_PLAN Log 10:16).

The evidence below is therefore strong on breadth and on reading of sources, weak on verification in the project's format, and absent on real-device behaviour.

## 2. Market and competitors

### 2.1 Android

| App | Reach and price | What it is known for | Source |
|---|---|---|---|
| **ADM** (Advanced Download Manager) | 100M+ installs, 4.4 (~1.0M reviews); free with ads + in-app purchases | 16-part acceleration, torrents, built-in browser, per-network profiles, scheduler, widget. Reviews: buggy updates, stops with screen off | team8_user_needs §3.1 |
| **1DM** / 1DM+ | 1DM 50M+; 1DM+ 100K+ on Play, US$3.99 one-time | Browser and media grabber, refresh link, HLS, proxy. Free: 16 parts; 1DM+: 32 parts, 30 simultaneous, scheduler, no ads. YouTube explicitly not supported | team8 §3.1; team2_idm_1dm B1 |
| **FDM** for Android | 1M+, 4.7 (~57K); free, listing claims no data collected | Clean, ad-free, torrents, 3 traffic modes | team8 §3.1 |
| **Turbo Download Manager** | ~5.9M (AppWisp tracker), 4.3; last update 28 Aug 2024 | Multi-thread, light; "appears stagnant" | team8 §3.1 |
| Open-source newcomers | AB Download Manager (Apache-2.0), Gopeed (GPL-3.0), Seal and YTDLnis (yt-dlp front ends) | Modern UI, extensions, video capture; gaps in Wi-Fi-only, speed limit or scheduler | team8 §3.1 |

### 2.2 Desktop references

| Product | Key facts | Source |
|---|---|---|
| **IDM** (Tonec) | Windows only; no official Android app ("IDM" apps on Android are unrelated); 6.43 Build 18 dated 4 Nov 2026; lifetime licence 24.95 USD per PC | team2_idm_1dm A1 |
| **JDownloader 2** (AppWork) | Java; Windows, macOS, Linux, headless/NAS; GPLv3 but partly closed; chunks per file 1–20, default 1; "Pause" keeps a trickle of 10240 B/s to hold hoster sessions | team3_desktop §1.5 |
| **FDM** desktop | Windows, macOS, Linux, Android; proprietary freeware since v5; libtorrent-based torrents; three bandwidth modes | team3_desktop §1.6 |
| aria2 and front ends | 197 option directives counted in the manual source (board_B_review §1.1); AriaNg, Motrix, Persepolis, uGet build on it | team3_desktop §1.1–§1.11 |

Board B noted a whole category missing: Xunlei/Thunder offline-cloud and P2SP, plus Synology Download Station, Download Master, BitComet HTTP and Mipony (board_B_review §1.1).

### 2.3 Torrent apps

Flud 1.8.3.1 and tTorrent Lite 1.8.3 were read from their APKs. Flud has per-torrent speed limits, first-and-last-pieces-first and scheduled start/stop; tTorrent has seeding limits, create-torrent and a web interface (torrent_apps_apk §1). Neither engine supports BitTorrent v2 (same, §1).

### 2.4 What users say is missing

Team 8 ranked unmet needs (team8_user_needs §1): (1) **downloads die in the background** (screen off, app swiped, OEM battery killers); (2) **expired links** that cannot resume; (3) video and stream capture inside a general manager; (4) broken extractors users cannot fix; (5) one app for every protocol; (6) data-cap control; … (12) **ads and paywalled basics**, rated "High". Board C warned that demand evidence is thin (no Reddit, XDA, 4PDA or Arabic forums; three or four Play reviews per app), so these rankings are hypotheses (board_C_review §1).

## 3. The competitive baseline

The master list `/home/claude/out/baseline_master.csv` holds **2,727 features** after the four-app merge review added 16 rows hidden by wrong matches (AUTONOMOUS_PLAN Log 10:39). Counts below were recomputed read-only from that file (SHA-256 `89b6f423…5991ab`, matching Phase_8_10_Re_Review.md header).

| Tier | Meaning (FAST_TRACK_BRIEF "Inputs") | Features |
|---|---|---|
| T0 | In ADM — the minimum | 479 |
| T1 | In another Android app | 1,592 |
| T2 | Desktop only | 412 |
| T3 | Specialised tools | 185 |
| T4 | Outside download managers | 59 |
| **Total** | | **2,727** |

Evidence status: 2,512 "confirmed" (read), 177 "likely", 38 "unverified". Android feasibility: 2,134 high, 441 medium, 129 low, 23 blocked. Origin: 1,626 rows from the market baseline, 778 new rows from the 1DM+ 20.0 APK, 124 from gaps in the sponsor's requirements document, and the rest from the ADM, Turbo, FDM, Flud and tTorrent APKs and the completeness audit (all from `baseline_master.csv`, columns `status`, `android_feasibility`, `origin`).

**Caution.** 778 rows come from a third-party repackaged 1DM+ copy (onedm_android_apk §1). Phase 10 makes a re-check against the genuine app an entry gate for release R2, which holds 759 such rows (AUTONOMOUS_PLAN Log 11:01; DT-002).

The sponsor's requirements document was traced item by item: of 529 items, 471 COVERED, 54 PARTIAL and 4 GAP after additions (requirements_report §0).

Phase 8 prioritised every row: P0 492, P1 1,525, P2 543, P3 106, P4 90, 91 not prioritised (payment, deferred security, blocked or excluded, each with a reason), in 381 functional requirements FR-001…FR-381 (Phase_8_10_Re_Review §2 F-1; Overnight_Open_Decisions §2).

## 4. What the APK readings revealed

Six APKs were read as data; nothing was executed (FAST_TRACK_BRIEF "Inputs").

| App (version) | Ads and trackers found | Arabic | Engines | Source |
|---|---|---|---|---|
| **ADM** 14.0.38 | AdMob + UMP, AppLovin MAX, Appodeal + BidMachine + Bidon, Pangle/ByteDance, Mintegral, Unity Ads, Vungle, Amazon APS, AppBrain, Huawei HMS + IAP, Sentry, IAB OMSDK, Play Billing; ad-ID and attribution permissions | 563 of 566 UI strings (99.5%) | jlibtorrent 1.2.19.0; no FFmpeg (TS→MP4 in Java) | team1_adm_android §2A rows A509–A514, A531–A547; row 179 |
| **1DM+** 20.0 (repackaged copy, signer `BALA.RSA`) | No ad SDK in this build (leftover AdMob/AppLovin strings show a shared code base with the ad-supported 1DM); Firebase Cloud Messaging; Play Licensing | 37.5% of app strings (1,150 of 3,068); password manager 0 of 148 | jlibtorrent, ffmpeg-kit, OkHttp 5.3.2, Lightning browser base, Media3 | onedm_android_apk §1, §5, §7 |
| **FDM** 6.36.0 | No ad SDK; Firebase Analytics; own crash reporter | Arabic file: 1,429 main strings + 32 torrent strings (fullest language, Russian: 1,526); RTL mirroring on | libcurl 8.7.1 + libssh2, libtorrent 2.x, FFmpeg, OpenSSL 3, Qt 6 | fdm_android_apk §1, §3; row FDM-0251 |
| **Turbo DM** 8.05 | AdMob with UMP consent; no Firebase | **No Arabic** (English, Spanish, French, Italian, Portuguese only) | Own HTTP engine: HTTP, HTTPS and `data:` only; FTP rejected; no torrent or HLS; WebView via Mozilla Android Components | turbodm_android_apk §1 |
| **Flud** 1.8.3.1 | AdMob, AppLovin, Unity Ads, Firebase Analytics, Crashlytics | 339 of 381 (89.0%) | libtorrent 1.1.13, OpenSSL 1.1.1d | torrent_apps_apk §1 |
| **tTorrent Lite** 1.8.3 | Unity Mediation, Unity Ads, Vungle, IAB OMID, Firebase Crashlytics and Performance | 459 of 479 (95.8%) | libtorrent 1.2.17, OpenSSL 1.1.1q | torrent_apps_apk §1 |

Three take-aways. First, the market leader carries a dense advertising stack, which matches the "ads" pain point (§2.4). Second, Arabic coverage ranges from none (Turbo) to near-complete (ADM); an Arabic-first product must at least match ADM's 99.5%. Third, every torrent-capable app reads uses libtorrent in some wrapper, and Turbo's "Turbo" is not multi-source: its only related setting is "Maximize All Open Connections" (turbodm_android_apk §1).

Limits: ADM slider ranges, 1DM's free-tier limits and Turbo's multi-network behaviour cannot be settled statically; they are device tests DT-001, DT-002 and DT-003 (all OPEN).

## 5. Innovations

The innovation file holds **120 ideas** (N-001…N-120): 52 "not found in any app examined" and 68 improvements over a named app; 30 proposed for launch, 57 for stage 2, 33 later; Android feasibility high 65, medium 52, low 3 (innovations_summary §2). The strongest differentiation is **data economy and offline distribution, not raw speed** (same, opening). Signature ideas include the commit card showing cost in the user's currency before a download (N-013), "use it before it expires" planning for bundles (N-016), visit mode for temporary good networks (N-021), the self-healing block ledger (N-004), a background-survival test with Arabic diagnosis (N-008), and offline sharing by QR (N-028) (same, §1).

Limits stated by the author: the novelty search was about ninety keywords over the team reports, five web searches and five page fetches, so "not found" is not evidence of absence and "first" must not be used in marketing (innovations_summary §5). Board C found that only 15 of Team 8's 50 original ideas stayed "not found" after cross-checking (board_C_review §1). Phase 6 has not run in project form.

## 6. Architecture in brief

The working decisions come from the sponsor's 09:33 instruction to follow the team's recommendations (Decision_Log D-076 (a)): a closed core using permissive libraries, with an optional, separately distributed GPL-3.0 "Extractor Pack" subject to a lawyer's review; Android System WebView for the browser; Android first with a pure Kotlin/JVM core; minSdk 26, targetSdk 36.

The engine is a state machine whose state lives in the database, not in memory, so it can be killed at any moment and resumed byte-exactly (System_Architecture Arabic summary). 19 ADRs cover the main decisions, among them OkHttp 5 with own segmentation (ADR-002), HTTP/1.1 multi-connection segments (ADR-003), the progress journal (ADR-004), an execution host per Android version (ADR-005), MediaStore/SAF/all-files storage (ADR-006), a libtorrent wrapper (ADR-007), the GPL extractor pack over IPC (ADR-009), Media3 with an LGPL FFmpeg build (ADR-011), an aria2-compatible local RPC (ADR-013), crash reporting without telemetry (ADR-014), a hierarchical rate limiter (ADR-017), an ad-block engine (ADR-018) and a proxy stack (ADR-019) (`09_SYSTEM_ARCHITECTURE/ADR/`). All 381 FRs are traced: 313 have a designed home, 68 are architecture-deferred (Overnight_Open_Decisions §2).

The licence choices rest on a verified table: libtorrent (BSD-3), jlibtorrent and libtorrent4j (MIT), yt-dlp (Unlicense) and Chaquopy (MIT) are usable; youtubedl-android, NewPipe Extractor and GPL FFmpeg builds are not usable in a closed APK (board_B_review §5).

Security is limited to the six essential considerations of Research_Standards §24; eleven items beyond them were removed overnight and await the sponsor (Overnight_Open_Decisions §3). Payment is out of current scope (D-040).

Independent review: Phase 9 "ACCEPTED WITH CONDITIONS" (Phase_8_10_Re_Review §8); the final check recommends Phases 8, 9 and 10 "APPROVED WITH CONDITIONS (provisional, sponsor approval pending)", with no effect until the sponsor rules on D-075 (Phase_8_10_Final_Check §7).

## 7. Roadmap in brief

| Release | Goal | Rows | Estimate (solo + AI / team of 4, weeks) |
|---|---|---|---|
| R0 Foundations | Sponsor actions, device spikes, ADM inventory, engineering base | 0 | 6–8 / 4–5 |
| R1 MVP | ADM parity core: "replace ADM for a Yemeni user from day one, without ads, more reliable" | 498 (491 P0 + 7 P3) | 18–22 / 10–12 |
| R2a + R2b | Android parity: engine and data (691) / browser and interface (708) | 1,399 | 16–20 / 9–11 together; no estimate per half |
| R3 | Desktop parity | 488 | 20–26 / 12–15 |
| R4 | Universal sources and plug-ins | 184 | 18–24 / 10–14 |
| R5 | Signature innovations | 29 | 12–16 / 7–9 |

Sources: Development_Roadmap §2 and §5.2; totals 90–116 / 52–66 weeks (build_plan_brief §3). These are the build-plan author's estimates with ±30%; no productivity measurement exists, so they are indicative only (Phase_8_10_Re_Review N-10). No calendar date is given. R1's exit includes ≥ 95% of the ADM parity list, and the build plan adds 10,000 kill/resume cycles and a 72-hour soak on three manufacturers (build_plan_brief §3; Development_Roadmap §4.2).

## 8. Test results so far

**No product test has been run.** The test inventory has 1,099 rows: 805 active, 294 retired; designs are reported for 330/330 P0 criteria and 187/200 P1 FRs (13 of them outlines); none executed; 81 P2–P4 FRs have no case (Testing_QA_Plan "Test design status"). The reviewers had found the earlier "330 of 330" claim formal only (Phase_8_10_Re_Review N-1). After the rewrite, the final independent check sampled 40 P0 criteria: 38 GOOD, 2 PARTIAL, 0 POOR; a P1 sample of 15 gave 4 GOOD, 8 PARTIAL, 3 POOR; and coverage statements in several files still contradict the inventory (Phase_8_10_Final_Check §2, NF-1, NF-3). These are designs only.

**Throwaway JVM spikes** ran on a Linux VM (2 vCPU, OpenJDK 21, localhost), never on a phone; OkHttp could not be fetched, so JDK clients were used (SPIKES/SUMMARY):

| Spike | Verdict | Result |
|---|---|---|
| S2 resume after kills | INCONCLUSIVE (partial PASS) | 1,306 `kill -9` over 55 downloads: 55 of 55 SHA-256 identical; re-download per kill median 0.80 s; power cuts not possible on a VM |
| S16 segmentation, HTTP/2, SOCKS5 | INCONCLUSIVE | Dynamic split 7.15 s vs fixed 26.44 s; shared HTTP/2 client put 4 segments on 1 connection (3.85 vs 15.09 MB/s); JDK HttpClient silently ignored the SOCKS proxy (IP leak) |
| X2 journal cost | PASS | SQLite WAL 0.53 ms p95 per checkpoint |
| X3 pre-allocation | INCONCLUSIVE for phones | 4 GiB sparse 0.001 s vs zero-fill 6.195 s (ext4) |
| X4 rate limiter | PASS at 0.1 s burst, FAIL at 1 s | One download 9.4% over its cap with a 1 s burst |
| X5 captive portal | PASS | 22 injected login pages, 10 of 10 files intact |
| X6 multi-mirror | PASS (own criterion) | Adaptive 6.29 s vs first-only 12.82 s |

The spikes exposed seven defects the design must prevent, from a thread interrupt closing a shared file channel to a proxy setting being silently bypassed (SPIKES/SUMMARY "Defects"); all now have a home in the architecture (Phase_8_10_Re_Review F-4 CLOSED).

**Source reviews** (pre-Phase-1): Board A checked 82 claims, 11 failed; Board B 85 claims, 9 failed; Board C confirmed 47 of 61 Team 7 claims (board_A/B/C_review §1). Overnight, IR-02 traced 58 claims and found 6 failed (Phase_8_9_Independent_Review summary).

## 9. Risks

| # | Risk | Source |
|---|---|---|
| 1 | Google developer verification refused or withdrawn; signing key lost before registration | build_plan_brief §4 risks 1, 3 |
| 2 | Legal notice over extraction or torrents; lawyer rejects the GPL split over IPC | same, risks 4, 5 |
| 3 | OEM background killers (Xiaomi, Huawei, Samsung); Google tightening user-initiated jobs or all-files access | same, risks 6, 7; team8 §1 need 1 |
| 4 | Silent file corruption after resume | same, risk 8; S2 inconclusive |
| 5 | Scope creep; incomplete ADM baseline | same, risk 9 |
| 6 | Extractors breaking weekly | same, risk 10; team8 §1 need 4 |
| 7 | 759 R2 rows rest on a repackaged 1DM+ copy | DT-002; Development_Roadmap §4.3 |
| 8 | Research gaps: Phases 1–7 missing; ten teams stopped | AUTONOMOUS_PLAN Log 10:16 |
| 9 | Proxy bypass (IP leak) if the HTTP stack ignores settings | SPIKES/SUMMARY defect 7; ADR-019 |
| 10 | Unmeasured estimates read as commitments | Phase_8_10_Re_Review N-10 |

The build plan's payment-channel risk is out of current scope (D-040) and is not assessed here. Reviewers and authors run on the same underlying model (Research_Standards §15 disclosure), which limits independence.

## 10. What remains unknown

- **Real-device behaviour:** background survival, power-cut resume, OEM killers, SAF write speed, 16 KB page alignment, Arabic rendering at target 36 — spikes S1, the power-cut part of S2, S3–S13, S15, S17–S20 need a phone (SPIKES/SUMMARY "Still needs a phone").
- **OkHttp behaviour** (connection count per segment, SOCKS5 auth, proxy bypass): untested; ADR-002 rests on documentation (System_Architecture header).
- **Genuine 1DM** content and free-tier limits (DT-002); **ADM** slider ranges and menus (DT-001); **Turbo** multi-network behaviour (DT-003); measured speed and background baselines that the performance thresholds wait for (DT-004). All OPEN.
- **Performance thresholds** PS-07, PS-13, PS-14 tolerance and PS-18 are unset (Testing_QA_Plan "Still open").
- **Legal:** the lawyer's opinion on the licence split; whether registration works from Yemen (spike S13).
- **Market coverage:** Xunlei/Thunder and other named products not examined (board_B_review §1.1); Chinese-market apps and most small Play apps not examined; Yemen-specific assumptions (night bundles, card Wi-Fi, download shops, operator message formats) unconfirmed (innovations_summary §5).
- **Demand strength:** user-need rankings are hypotheses on thin evidence (board_C_review §1).
- **Phase 5–7 findings:** no Red Team objections, no Phase 6 prior-art records and no feasibility sign-offs exist yet.

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header note: counts superseded; re-issue pending (SY-6) | Header |
