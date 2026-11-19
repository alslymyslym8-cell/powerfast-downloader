# Application Dossier — Xunlei (迅雷) Android

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); **short form**, every section present |
| Owner role | Team A, Android download managers (Deliverables Map row 3). Verifier: VR-C2 (correction round, not the original author) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075; reviewed by IR-05 (ACCEPTED WITH CONDITIONS); conditions N-04 / N-06 / N-16 applied by VR-C2 (correction log). **Documentation-only dossier (D-086)** — excluded from audited-application counts. Tier 1 by D-081 (added by the Board; active product) |
| Inputs used | Tencent YYB listing (two WebFetch reads); Xunlei "Basic Functions Privacy Policy" (vendor document, WebFetch); zh.wikipedia 迅雷 (WebFetch); two IT之家 articles (WebFetch; both about the sibling product 光鸭云盘, used only to separate it out); two web searches; `board_B_review.md` §4 rows 1–8; `team3_desktop.md` (no Xunlei section — gap note 14); Wave1 records W1-0145 (AND-050), W1-0071 (DSK-035), AND-103, AND-115, ADJ-119; `baseline_master.csv` (11 rows cite Xunlei) |
| Limits | No APK, no install (D-079). www.xunlei.com is **blocked for this session** (WebFetch: robots disallowed; curl: proxy connect_rejected) — no vendor product page, help centre or changelog was read. The YYB permissions page returned a server error. D-080(3): Chinese stores beyond YYB stay NOT INVESTIGATED. No screenshot was opened. Most master rows on Xunlei come from Wikipedia and describe the **desktop** client (DSK-035); this dossier keeps desktop facts apart. This is a **Documentation-only dossier** (D-082(3) as amended by D-086 and D-087; definition in `_Dossier_Template.md`): no access to the product; lines are PARTIAL only where vendor documentation (A), a store listing (E) or credible third-party evidence (D) covers them, never INSPECTED; every other line NOT INVESTIGATED; **excluded from audited-application counts**. D-086 names AND-050 expressly; line 16 PARTIAL on the vendor privacy policy (A) is the intended use |

**ملخص عربي.** ملف مختصر لتطبيق «迅雷» (Xunlei) لأندرويد من شركة Shenzhen Xunlei Networking Technology، الإصدار V25.3.10 (25.3.10.294) بتاريخ 12 نوفمبر 2026 (صُحّح في جولة التصحيح؛ كانت المسودة الأولى تذكر V25.2.10 بتاريخ 28 أغسطس)، بـ260 مليون تنزيل وتقييم 4.7 على متجر Tencent YYB. لم نصل إلى التطبيق ولا إلى موقع الشركة (محجوب في هذه الجلسة)، فاعتمدنا على صفحة المتجر (فئة E) وسياسة الخصوصية الرسمية المحدَّثة في 28 أكتوبر 2026 (فئة A). الصورة العامة: التطبيق لم يعد مدير تنزيل محلياً فحسب، بل واجهة لخدمة سحابية: «التنزيل دون اتصال» حيث تُنزّل خوادم الشركة الملف أولاً، وقرص سحابي ضخم للأعضاء، وتشغيل الفيديو من السحابة مع البث إلى التلفاز، ومزامنة بين الحاسوب والهاتف والتلفاز وNAS، ومتصفح داخلي، ونسخ احتياطي لألبوم الصور، وقفل بالبصمة. سياسة الخصوصية تكشف تتبّعاً واسعاً: قراءة الحافظة حتى نحو 10 مرات في الدقيقة، ومعرّفات الجهاز، وعدة حِزم إعلانية. البروتوكولات المدعومة على أندرويد (BT، magnet، ed2k، thunder://) غير مؤكدة من مصدر أول — المعروف منها يخص نسخة الحاسوب. ميزات الخدمة السحابية تعتمد على خوادم الشركة ولا يمكن نسخها في منتج بلا خادم؛ أما «تسريع الأعضاء» فهو نموذج عمل خارج النطاق.

Application ID: AND-050 · Team: A · Lead Analyst: A-T1 (Phase 2 audit team A agent) · Verifier: VR-C2 (correction round, not the original author) · Batch: 2A (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

## Evidence-class rule

D-079: store listing (YYB, including its editorial "APP特点 / APP优势" sections, whose author — Tencent or Xunlei — is not stated) → **E**. Vendor privacy policy → **A** for what it says the apps do and collect; it covers Android, iOS, HarmonyOS, Windows, macOS and a mini program together, so an item is Android-specific only where the policy says so (confidence Medium otherwise). Wikipedia → **D** Low, and it describes the desktop client. Press articles → D.

## Sources

| Label | Source | Version / date | Access date | SRC ID |
|---|---|---|---|---|
| S1 | Tencent YYB https://sj.qq.com/appdetail/com.xunlei.downloadprovider | **V25.3.10 (版本号 25.3.10.294), "2026.11.12更新"**; 2.6亿 downloads; 4.7 (re-read by WebFetch on 2026-11-18 in the correction round; the first draft's V25.2.10 / 25.2.10.195 / 2026-08-28 was out of date — the 12 Nov update predates the first read) | 2026-11-18 | not registered (discovery record W1-0145 cites Wikipedia) |
| S2 | Xunlei privacy policy https://i.xunlei.com/policy/privacy.html ("迅雷基本功能隐私政策") | updated 2026-10-28, effective 2026-11-04 | 2026-11-18 | not registered |
| S3 | https://zh.wikipedia.org/wiki/迅雷 | version table marked stale (2020-07-30) | 2026-11-18 | not registered (en page SRC-00245) |
| S4 | IT之家 https://www.ithome.com/0/940/807.htm (2026-04-18) and https://www.ithome.com/0/981/120.htm (2026-07-24) — 光鸭云盘 (Guangya Cloud Drive) | — | 2026-11-18 | not registered |
| S5 | `/home/claude/research/board_B_review.md` §4 rows 1–8 (Xunlei rows from zh / en Wikipedia) | — | 2026-11-18 | — |
| S6 | `/home/claude/out/baseline_master.csv` (11 rows) | — | 2026-11-18 | — |

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: feature areas named (download, cloud drive, playback, casting, multi-device); no screen seen | E, A | S1, S2 |
| 2 | Every settings screen and submenu | NOT INVESTIGATED: no settings source; xunlei.com blocked | — | — |
| 3 | Advanced and expert settings | NOT INVESTIGATED: same | — | — |
| 4 | Hidden, contextual, long-press actions | NOT INVESTIGATED: no source (only "press-to-speed" playback via sensors, S2) | — | — |
| 5 | Task details and context menus | NOT INVESTIGATED | — | — |
| 6 | Queue management and scheduling | NOT INVESTIGATED: offline download is a server-side queue (S1, E); local queue rules unknown | — | — |
| 7 | Browser integrations and extensions | PARTIAL: in-app web browsing with local history; clipboard recognition of Xunlei share codes and links | A | S2 |
| 8 | Protocols and file formats | NOT INVESTIGATED for Android. Desktop: HTTP, FTP, BitTorrent, eDonkey (S3, D) — not carried over | — | S3 |
| 9 | Import and export | NOT INVESTIGATED | — | — |
| 10 | Notifications and background behavior | PARTIAL: push notifications for account and task status; auto-start and background activity for push and downloads, user can disable in system settings | A | S2 |
| 11 | Error handling and recovery | PARTIAL (marketing only): offline download "no failure from network interruption or device shutdown" | E | S1 |
| 12 | Advanced configuration | NOT INVESTIGATED | — | — |
| 13 | Accessibility and customization | NOT INVESTIGATED (skins are a desktop fact, S3 / S5) | — | — |
| 14 | Developer APIs and integrations | NOT INVESTIGATED (a third-party interface exists for the sibling 光鸭云盘, S4 — not this app) | — | S4 |
| 15 | Release-note-only features | NOT INVESTIGATED: YYB shows no changelog; vendor site blocked | — | S1 |
| 16 | Documentation, source code or testing discoveries | PARTIAL: privacy policy reveals features and data flows (album backup, safe-box biometric unlock, NAS library, broadband boost, risk-control checks) | A | S2 |
| 17 | Release history | NOT INVESTIGATED: only the current version and date; Wikipedia version table stale | — | S1, S3 |
| 18 | Developer documentation | NOT INVESTIGATED: none found; vendor site blocked | — | — |

## Screen and setting inventory

| Screen or menu | Path | Items found | Status | Class | Source IDs |
|---|---|---|---|---|---|
| Login | First use | Phone + SMS code (auto-registers); phone + password; one-tap carrier login; third-party account | PARTIAL (from policy, not seen) | A | S2 |
| Download area | UNKNOWN | Multi-thread download; add to cloud (offline download) | PARTIAL | E | S1 |
| Cloud drive (云盘) | UNKNOWN | Storage 10T–30T for members; upload, share; online playback | PARTIAL | E, A | S1, S2 |
| Player | Open a video | Variable speed, HD, one-tap casting; press-to-speed using sensors | PARTIAL | E, A | S1, S2 |
| Resource search / recommendations | UNKNOWN | Built-in search across resource sites; recommendations by habit | PARTIAL (store editorial only) | E | S1 |
| Web browser | UNKNOWN | Browsing with local history | PARTIAL | A | S2 |
| Personal library (NAS) | UNKNOWN | NAS device and file names | PARTIAL | A | S2 |
| Album backup | UNKNOWN | Auto-backup of photos and videos, Wi-Fi only by default | PARTIAL | A | S2 |
| App / safe-box lock | UNKNOWN | Fingerprint unlock on Android | PARTIAL | A | S2 |
| Settings, task details, context menus, notifications | — | — | NOT INVESTIGATED | — | — |

## Sections

1. **Identity and developer.** 迅雷, package `com.xunlei.downloadprovider`, 深圳市迅雷网络技术有限公司 (S1). Proprietary (W1-0145, via Wikipedia). Related registry items, kept separate: DSK-035 desktop, AND-103 迅雷私有云 (remote / NAS control), AND-115 迅雷浏览器, ADJ-119 Xunlei Cloud Drive, ADJ-037 PikPak; and 光鸭云盘 (Guangya Cloud Drive), launched 2026-04-20 by a Xunlei group company (S4) — **not registered**; flag for the registry owner.
2. **Platforms.** Android (this dossier); YYB also runs it on Windows through 应用宝电脑版 (S1). The vendor policy names Android, iOS, HarmonyOS, Windows, macOS, tablets and a WeChat mini program (S2). Minimum Android UNKNOWN.
3. **Version and research date.** **V25.3.10 (build 25.3.10.294), updated 2026-11-12** (S1, E; read 2026-11-18 by WebFetch, a summarising tool — the listing is class E either way). Corrected in the D-090 round (IR-05 N-04); the first draft recorded V25.2.10 (25.2.10.195), 2026-08-28. Research date 2026-11-18. Active.
4. **Official documentation.** Only the privacy policy could be read (S2). Product pages, help centre and changelog on xunlei.com: blocked in this session.
5. **Complete feature inventory.**

   | Local ID | Feature | Status | Class | Source |
   |---|---|---|---|---|
   | XL-01 | Multi-thread download (file split into parts) | Advertised | E | S1 |
   | XL-02 | Offline (cloud) download: task added to the cloud and completed by vendor servers | Advertised | E | S1; desktop history S3 |
   | XL-03 | "Cloud acceleration": move a task to vendor servers to speed it up | Advertised | E | S1 |
   | XL-04 | Cloud drive tied to the app; 10T–30T for members; upload and share | Advertised + policy | E, A | S1, S2 |
   | XL-05 | Cloud playback with variable speed, HD; one-tap casting (LAN discovery, reads Wi-Fi SSID / BSSID) | Advertised + policy | E, A | S1, S2 |
   | XL-06 | Built-in video player for downloaded files, many formats | Advertised | E | S1 |
   | XL-07 | Built-in resource search across sites; "smart" recommendations | Advertised (store editorial) | E | S1; recommendations also S2 (opt-in personalisation) |
   | XL-08 | Multi-device sync PC / phone / TV / NAS; personal library on NAS | Advertised + policy | E, A | S1, S2 |
   | XL-09 | In-app web browsing, history stored locally | Policy | A | S2 |
   | XL-10 | Clipboard recognition of Xunlei share codes and links; uploads only when matched locally; may read up to about 10 times a minute | Policy | A | S2 |
   | XL-11 | Phone album auto-backup to cloud, Wi-Fi only by default | Policy | A | S2 |
   | XL-12 | Fingerprint unlock of app or safe box (Android) | Policy | A | S2 |
   | XL-13 | Account: SMS, password, one-tap carrier, third-party login | Policy | A | S2 |
   | XL-14 | Broadband boost (carrier-linked) and carrier data-plan packages | Policy | A | S2 |
   | XL-15 | Cloud gaming | Policy | A | S2 (outside the download module) |
   | XL-16 | Forum; customer service; opt-in sharing of transfer error logs | Policy | A | S2 |
6. **Advanced features.** Server-side acquisition (XL-02, XL-03), cloud drive and cloud playback (XL-04, XL-05) — all depend on vendor servers.
7. **Small features and settings.** Wi-Fi-only default for album backup (XL-11); clipboard matching done locally first (XL-10).
8. **Hidden or less obvious capabilities.** Risk-control checks of root status, accessibility software, running processes (GET_TASKS), and installed apps when risk is triggered (S2, A) — recorded as fact; not researched further (§25).
9. **Download engine technologies.** UNKNOWN for Android. Desktop P2SP (vendor indexes HTTP / FTP / peer sources for the same file) per S3 (D) — not confirmed for Android.
10. **Protocols and file types.** UNKNOWN for Android (see line 8). The sibling 光鸭云盘 accepts magnet, ed2k, thunder, http, https for cloud add (S4) — a different app; not evidence for AND-050.
11. **Browser integrations.** XL-09, XL-10. System intent filters UNKNOWN.
12. **Automation capabilities.** Album auto-backup; background downloads (S2). Scheduler UNKNOWN.
13. **Interface and customization.** NOT INVESTIGATED. A user review on YYB notes ad interference (S1 editorial "部分用户反映…广告干扰"), while YYB's own badge says "无广告" — conflict C2.
14. **Performance characteristics.** No measurements. "20 years of technology" and "significantly faster" are marketing (S1, E; §9c).
15. **Security and privacy (§24, from the vendor policy; nothing tested).**
    - Credential storage: password optional; biometric data not collected (policy); storage method on device UNKNOWN.
    - Safe connections: "SSL encryption" in transit (S2, A); certificate handling UNKNOWN.
    - Authentication: phone number required; SMS, password, carrier one-tap, third-party login (XL-13).
    - Data protection: wide data collection — device IDs (Android_ID, OAID, GAID), periodic and background identifier collection, clipboard reads, Wi-Fi SSID / BSSID, sensors; ad / analytics SDKs Pangle, Ocean Engine, GDT / 优量汇, Tencent Ads; AES for sensitive data at rest; storage in mainland China (S2, A).
    - File integrity: hashing used for offline-download matching on desktop (S3, D); user-facing checksum UNKNOWN.
    - Archive extraction: UNKNOWN.
16. **Offline capabilities.** Playback of downloaded files (XL-06); others UNKNOWN. ("Offline download" means cloud-side download, not offline use.)
17. **Limitations.** Account required for cloud features (S2); heavy dependence on vendor servers; Chinese-language market; tracking SDKs.
18. **Missing features.** UNKNOWN (no settings or protocol evidence).
19. **Pricing and licensing.** Proprietary; membership exists (cloud space 10T–30T, perks) (S1, S2). Prices, tiers and payment flows NOT researched (§25, D-075).
20. **Strengths and weaknesses.** Strengths: scale (260 M YYB downloads), cloud-assisted acquisition, cloud playback and multi-device reach. Weaknesses for our purposes: server dependence, data collection, closed ecosystem; little verifiable feature detail.
21. **Features worth adopting.** Only patterns that need no vendor server: local-first clipboard matching before any network call (XL-10, applied to plain URLs); casting of downloaded media (master A-0405 exists); Wi-Fi-only default for any background bulk transfer.
22. **Features worth improving.** "Offline download" idea → our users' own remote engine (e.g. a home aria2 / NAS, master rows on remote control) instead of a vendor cloud.
23. **Features not worth implementing.** Vendor cloud acceleration and member high-speed channel (need our own servers; business model out of scope); resource search across third-party sites (terms and copyright risk, §8 — record only); risk-control process and app-list scanning; carrier broadband boost.
24. **Technical feasibility on Android.** Local features (player, casting, browser, clipboard matching, biometric lock) are feasible on minSdk 26. Cloud features are infeasible without a server, which this project does not plan (FR / ADR set has no vendor backend). Reading the clipboard in the background is blocked since Android 10 for apps not in focus (platform rule; source to be cited by Team I — NOT INVESTIGATED here), so XL-10's "about 10 reads a minute" likely applies only in the foreground.

## Master list cross-check (S6)

11 rows cite Xunlei. 4 are consistent with the Android sources read here: A-0424 (cloud drive, S1 / S2), A-0425 (offline download, S1), B-0169 (in-app browsing, S2), B-0708 (membership exists, S1 / S2). **Not confirmed for Android (7):**

| Master row | Finding |
|---|---|
| A-0110 P2SP multi-source acceleration | Desktop fact (S3); no Android source |
| A-0188 thunder:// link handler | No Android source; zh.wikipedia does not name thunder:// either |
| A-0426 High-speed member channel | Desktop fact (S3); membership business detail out of scope |
| A-0427 Membership tiers unlocking speed and removing ads | Speed unlock and ad removal not stated for Android; out of scope (§25) |
| A-0476 Remote download to NAS / router / PC | Android sources say NAS "sync" and a NAS library, not remote task control; remote control may belong to AND-103 |
| C-0217 Skins | Desktop fact (en.wikipedia via board_B) |
| C-0502 Membership tiers that remove ads and unlock speed | As A-0427 |

The 7 rows are T2 in the master (desktop-only), which fits: they likely describe DSK-035, and their `found_in` should say "Xunlei (desktop)". Proposed to the Phase 4 owner.

## Proposed new master rows (not added to the master)

| # | Proposed feature | Domain | Evidence | Note |
|---|---|---|---|---|
| P-XL-1 | Recognise share codes / links in the clipboard locally before any upload | BRW | A, S2 | No master row on share-code recognition |
| P-XL-2 | Cloud playback of stored videos (speed, HD) without downloading | CLD / MED | E, S1; A, S2 | Server-dependent; likely "infeasible without backend" |
| P-XL-3 | Multi-device library and task sync (PC, phone, TV, NAS) | SYN | E, S1 | No master row on cross-device sync |
| P-XL-4 | In-app resource search across sites with recommendations | MSC | E, S1 | Legal / terms flag (§8, §23); near A-0399 (torrent search) |
| P-XL-5 | Phone album auto-backup to cloud, Wi-Fi only by default | CLD | A, S2 | Outside the download module (T4); for a later wave |

## Conflicts between sources

| # | Topic | Claim A | Claim B | Resolution |
|---|---|---|---|---|
| C1 | Platforms of master Xunlei rows | Rows cite "Xunlei" with no platform | Sources are desktop Wikipedia | Treat as DSK-035 facts until an Android source confirms |
| C2 | Ads | YYB badge "无广告" (S1) | YYB editorial: users report ad interference (S1); policy lists ad SDKs (S2) | Open; ads are present per vendor policy (A) |
| C3 | Cloud add link types | 光鸭云盘: magnet, ed2k, thunder, http(s) (S4) | No Android Xunlei source | Different product; not carried over |

## Unknowns and investigation tasks

| Task | Question | How |
|---|---|---|
| T-A50-01 | Protocols and link types on Android (BT, magnet, ed2k, thunder://, FTP) | Vendor help centre (blocked here) or a genuine APK static reading; a person with access (D-080(3)) |
| T-A50-02 | Settings tree, queue and scheduling | Same |
| T-A50-03 | Register 光鸭云盘 as a candidate (cloud category) | Registry owner (Phase 1 staging) |
| T-A50-04 | Correct `found_in` of the 7 desktop rows | Phase 4 owner |

## Coverage statement

Documentation-only dossier (D-082(3), D-086; excluded from audited-application counts). `Tier1_Evidence_Verification.csv`: no rows for AND-050 (NOT CHECKED). Checklist: INSPECTED 0 / PARTIAL 5 (1, 7, 10, 11, 16) / NOT INVESTIGATED 13 (2, 3, 4, 5, 6, 8, 9, 12, 13, 14, 15, 17, 18) · Features by evidence class (16 rows, dual where two sources): A 11 / B 0 / C 0 / D 0 / E 8 / F 0 — A rows are documented by the vendor, not verified · Master: 11 rows cite Xunlei, 4 consistent, 7 not confirmed for Android · Proposed new rows: 5 · Open questions: 4 · Conflicts: 3

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | Vendor site blocked; no Android protocol evidence |
| IR-05 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (documentation-only) | N-04 (version V25.3.10, 2026-11-12), N-06, N-16, N-05 |
| VR-C2 (Verifier, correction round, not the original author) | 2026-11-18 | Conditions applied (log below) | Needs a re-check by a reviewer other than VR-C2 (IR-05 §7 step 5) |

## Correction log (D-090 correction round, VR-C2, 2026-11-18)

| # | Finding | Change made | Source |
|---|---|---|---|
| 1 | N-04 version | Current version corrected to V25.3.10 (25.3.10.294), updated 2026-11-12, in the Arabic summary, S1 and section 3 | YYB listing re-read 2026-11-18 (WebFetch; class E): "V25.3.10", 版本号 "25.3.10.294", "2026.11.12更新", 2.6亿下载, 4.7 |
| 2 | N-06 label | "Board to confirm the label" removed; labelled documentation-only dossier per D-086 (which names AND-050) | Decision_Log D-082(3), D-086 |
| 3 | N-16 Tier 1 file | Coverage states no AND-050 rows in `Tier1_Evidence_Verification.csv` (NOT CHECKED) | IR-05 N-16 |
| 4 | N-05 Verifier | Verifier named: VR-C2 | D-090 |
| 5 | Not changed | All other claims (IR-05: 10 checked, 1 failed = the version); the 7 desktop rows' relabel is D-088(4) | — |
