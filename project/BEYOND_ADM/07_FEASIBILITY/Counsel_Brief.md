# Counsel Brief: questions for the lawyer (download module, fast track)

| Field | Content |
|---|---|
| Phase | 7 Feasibility, hand-off document for the sponsor and counsel |
| Owner role | PM-1 (prepared for the sponsor to give to counsel) |
| Date | 2026-11-18 |
| Status | DRAFT (fast track D-075, not yet reviewed). Board ruling D-091 (2026-11-18): three questions added — C-32 (S-0014, S-0021, class (c)), C-33 (xdm-core 9.0.9 snapshot, D-091 (3)), C-34 (S-0012, legal-review row since D-088 (2) that had no question); 34 questions in all. **Not legal advice. This document asks questions and contains no legal conclusions.** Facts are as the cited project files report them. |
| Inputs used | `07_FEASIBILITY/Legal_Licensing_Review.md` (§1–§6, questions L1–L12, open facts O1–O9) = **LLR**. `07_FEASIBILITY/Legal_Restrictions_Report.md` (§1–§12, questions R1–R11) = **LRR**. `07_FEASIBILITY/Circumvention_Exclusions.md` §3, §4, §8 = **CE**. `07_FEASIBILITY/Distribution_Options.md` §3–§6 = **DO**. `09_SYSTEM_ARCHITECTURE/ADR/ADR-009`, `ADR-010`. `08_PRODUCT_REQUIREMENTS/Functional_Requirements.md` FR-149, §4 X-8. `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (the 15 rows with scope_status "IN SCOPE — LEGAL REVIEW REQUIRED BEFORE SCHEDULING", read 2026-11-18). `13_ROADMAP/Development_Roadmap.md` §2, `Release_Strategy.md` RS-Q4. `00_GOVERNANCE/Decision_Log.md` D-076, D-077, D-079, D-082, D-084, D-085. `PROJECT_CONTROL/UNRESOLVED_QUESTIONS.md` SP-C. |
| Limits | No new legal source was read for this brief. Yemeni domestic law, EU law beyond the cited cases, YouTube's terms of service and the sponsor's personal sanctions status are NOT INVESTIGATED in the project files. The project has not defined a list of target countries. The countries named below are the ones the files raise. The "current default" is what the project files say will happen if no opinion arrives. Where the files record no default, this brief says so and does not invent one. Payment and business models are OUT OF CURRENT SCOPE. |

## ملخص عربي

تحديث قرار المجلس D-091: صارت الأسئلة **34 سؤالاً** (أُضيف سؤال عن طلبات قوائم التشغيل أحادية الاستخدام S-0014 وS-0021 في R3، وسؤال عن نسخة xdm-core ‏9.0.9 بترخيص Apache لا يوقف أي إصدار، وسؤال عن البحث عن الموارد داخل التطبيق S-0012 في R3).

هذه الوثيقة تجمع كل ما نحتاج أن يجيب عنه المحامي، في مكان واحد. فيها **31 سؤالاً** (قبل D-091) مرتبة حسب الإصدار الذي يتوقف عليها:

- **R1a** (أول إصدار عام: نواة التنزيل): **9 أسئلة**. تشمل شروط الاستخدام وسياسة الخصوصية وسياسة DRM ونص إفصاح التورنت، وتصنيف التشفير للتصدير، واسم المنتج، ووضعك الشخصي بخصوص العقوبات (صنعاء أو عدن)، وبلد النشر، والتوزيع دون التسجيل لدى Google (D-077)، وقوانين الخصوصية، وأي دول يجب فحصها.
- **R1b** (التورنت والمتصفح والبث): **4 أسئلة**. FFmpeg بترخيص LGPL وبراءات الترميز، وتراخيص libtorrent وjlibtorrent، وقوائم حجب الإعلانات، وسلوك «تجربة نسخة غير محمية».
- **R2**: **4 أسئلة**. فك تشفير HLS بمفتاح AES-128 مكشوف (B-0357)، والمفتاح الذي يُدخله المستخدم (B-0358)، وعرض المفاتيح الملتقطة (ODM-0974)، وإعادة الاستخراج عند الإبطاء (A-0034).
- **R3**: **سؤال واحد**. التعامل مع توصيل YouTube بنظام SABR (B-0386).
- **R4**: **13 سؤالاً**. حزمة Extractor Pack المنفصلة بترخيص GPL (ADR-009 وADR-010)، والتنزيل من YouTube (B-0277)، وخدمات debrid بحساب المستخدم نفسه (10 صفوف)، وحاويات DLC، وسياسة الإضافات، وغيرها.

لكل سؤال: خلفية مبسطة، ثم السؤال بالضبط، ثم ما يتوقف عليه، ثم ما سيفعله المشروع إن لم يُجب المحامي. البنود المصنفة «تجاوز ضوابط وصول» (الفئة a) مستبعدة نهائياً ولا تُعرض هنا إلا إذا أراد المحامي إعادة فتحها كتابياً. ونقل تجاوز الفحص العميق للحزم (DPI، RTF-0005) قرار لك أنت، وليس للمحامي (الملحق ب). هذه الوثيقة ليست مشورة قانونية، ولا تتضمن أي استنتاج قانوني منا.

## 1. How to use this brief

- Each question has four parts: **Background** (plain language), **Question** (exact wording for counsel), **Blocks** (the release that waits for the answer) and **Default if no answer** (what the project files say happens).
- Release names: **R0** foundations (no features), **R1a** first public release (download core), **R1b** torrent, built-in browser and streams, **R2** Android-market parity (R2a/R2b), **R3** desktop parity, **R4** universal sources and plug-ins, **R5** later (`13_ROADMAP/Development_Roadmap.md` §2). The roadmap gives no dates, only order.
- The roadmap asks for the written opinion on the Extractor Pack in R0 so it is ready for R4 entry (Development_Roadmap line 151; UNRESOLVED_QUESTIONS SP-C).
- Items in CE class (a) are excluded under the sponsor's own rule "Do not circumvent access controls" (client_requirements §3). Examples are fake X-Forwarded-For, TLS-fingerprint imitation, peer-ID spoofing, YouTube JS-challenge solving and PO tokens, captcha solving, debrid link unlocking, IP reconnect to reset hoster limits, DRM keys and watermark-free variants. They are **not** questions here. Only a written opinion recorded in the Decision Log can reopen one (CE header; D-082 (2); D-084 (1)).
- The answer we need in every case is a **written** opinion. Rows held for legal review are released only by that opinion (Development_Roadmap line 232).

## 2. Summary table

| # | Topic | Source in project files | Blocks |
|---|---|---|---|
| C-01 | Legal texts: terms of use, privacy policy, DRM policy, torrent disclosure, copyright-complaint procedure, LGPL-compatible EULA | LLR L11; LRR R2, §3 item 4, §6 | R1a |
| C-02 | Encryption export classification | LLR L8; LRR R6, S-9 | R1a |
| C-03 | Product name trademark clearance | LLR L12 | R1a (before public beta) |
| C-04 | Arabic UI font licence | LLR L7, O7 | R1a |
| C-05 | Sponsor's personal sanctions position; Sana'a vs Aden; vendor acceptance | LRR R4, §7 S-1…S-9 | R1a |
| C-06 | Jurisdiction of publication; foreign entity | LRR R5 | R1a |
| C-07 | Distribution without Google developer registration (D-077): identity and package-name capture | DO §3–§4, §6; LRR §8 | R1a |
| C-08 | Privacy law: GDPR if EU users; Yemeni data protection | LRR §9 | R1a |
| C-09 | Target markets: which countries need a country check, including Yemen | LRR §1, §3, §5, §7; DO §3 | R1a |
| C-10 | FFmpeg own LGPL build: checklist sufficiency and codec patents | LLR L4, §3.2; ADR-011 | R1b |
| C-11 | libtorrent / jlibtorrent / libtorrent4j licences and bundled notices | LLR §2.3 | R1b |
| C-12 | Licences of bundled ad-block hosts and filter lists | LLR L6, O6; ADR-018 | R1b |
| C-13 | "Try an unprotected variant before warning about DRM" (IDM behaviour) | LRR §2 | R1b |
| C-14 | Clear-key AES-128 HLS decryption (B-0357, FR-149) | LRR R7, §2; FR-149 | R2 |
| C-15 | HLS key and IV supplied by the user (B-0358) | LRR R7; CE §4 | R2 |
| C-16 | Viewing captured AES-128 keys (ODM-0974) | LRR R10; CE §4 | R2 |
| C-17 | Throttle detection and re-extraction (A-0034) | LRR R10; CE §4 | R2 |
| C-18 | SABR-era YouTube delivery handling (B-0386) | LRR R10; CE §4 | R3 |
| C-19 | GPL separation: closed core + separate GPL Extractor Pack over IPC (ADR-009 / ADR-010), and optional aria2 bridge | LLR L1; S12 | R4 |
| C-20 | Core's certificate check on the pack vs. separation and GPLv3 installation information | LLR L2, T-1 | R4 |
| C-21 | Core offering, downloading or installing the pack for the user | LLR L3 | R4 |
| C-22 | Pack in F-Droid's main repository despite F-Droid re-signing | Release_Strategy RS-Q4 | R4 |
| C-23 | gallery-dl (GPL-2.0) together with youtubedl-android (GPL-3.0) in one pack | LLR L10 | R4 |
| C-24 | jed2k licence text (Apache-2.0 or BSD-style) | LLR L9, O8 | R4 |
| C-25 | Shipping site-specific extraction at all; Germany (Hamburg rulings); geo-aware defaults | LLR L5; LRR R1 | R4 |
| C-26 | YouTube downloading without challenge solving or PO tokens (B-0277) | LRR R10; CE §4 | R4 |
| C-27 | Pack extractors on other sites that de-obfuscate signed or ciphered URLs | LRR R10; ADR-010 Decision | R4 |
| C-28 | Debrid with the user's own account (10 rows) | LRR R3, R8, §5 | R4 |
| C-29 | Hoster integrations with the user's own accounts | LRR R3, §4, §5 | R4 |
| C-30 | DLC / CCF / RSDF link containers (A-0449) | LRR R10; CE §4 | R4 |
| C-31 | Plug-in repository and extractor plug-in system policy (B-0283, A-0441) | LRR R10; CE §4 | R4 |
| C-32 | Single-request playlists: skip repeated requests (S-0014) and page hook for signed playlists (S-0021) — D-091 (2) | CE §4; DSK-004 dossier P-03, P-04 | R3 |
| C-33 | xdm-core 9.0.9 Apache-2.0 snapshot after the GPL-3.0 change — D-091 (3) | DSK-004 dossier §19, C1, P-05 | none |
| C-34 | In-app resource search across sites (S-0012) | CE §4; AND-050 dossier | R3 |

**Count by release blocked (Board ruling D-091 (2026-11-18)):** R1a 9 · R1b 4 · R2 4 · R3 3 · R4 13 · none 1 · **total 34** (was 31: R3 1, no "none"). The DPI-circumvention transport (R11, RTF-0005) is a sponsor decision and is not counted (Annex B).

**The 18 legal-review rows of `Feature_Prioritization.csv` (Board ruling D-091 (2026-11-18); 15 before D-088)** are covered as follows: S-0014, S-0021 (C-32); S-0012 (C-34); S-0096, S-0098 (C-28, the transfer parts of A-0434 and A-0436); B-0277 (C-26); B-0358 (C-15); A-0034 (C-17); B-0386 (C-18); A-0449 (C-30); A-0429, A-0430, A-0432, A-0433, A-0434, A-0435, A-0436, A-0437, A-0438, B-0710 (C-28). ODM-0974 (C-16) is also class (c) in CE §4, but the CSV counts it among the rows held under D-079 (Development_Roadmap §2 "Not scheduled — legal review" row).

---

## 3. Questions blocking R1a (first public release)

### C-01. Legal texts for the app and website

- **Background.** The product needs terms of use, a privacy policy, a DRM policy (the app detects DRM and refuses it), a torrent disclosure (your IP address is visible to other peers; the app uploads while it downloads), and a copyright-complaint contact and procedure. All of these are needed in Arabic and English. The EULA must not forbid reverse engineering, because FFmpeg's LGPL terms require that (LLR §3.2 item 5). The files note that DMCA safe harbours protect hosts of user content and do not shield a tool-maker against §1201 claims ([K], LRR §3 item 4).
- **Question.** Please review or draft, in Arabic and English: (a) terms of use, including the statement that the user is responsible for what they download; (b) privacy policy; (c) DRM policy; (d) the torrent disclosure text in LRR §6; (e) the copyright-complaint contact and procedure; (f) EULA wording that is compatible with LGPL (no reverse-engineering ban). What must each contain for the countries in C-09?
- **Blocks.** R1a public release. The torrent disclosure (d) is needed at R1b.
- **Default if no answer.** The team's own wording is based on the product rules in LRR §2, §3, §6 and BP §8.2. It has not been reviewed by a lawyer. No public release under the files' gating (LLR L11 "R1").

### C-02. Encryption export classification

- **Background.** The app contains TLS (encrypted connections), as every modern app does. It will be a closed binary hosted on US services such as GitHub. A Board member recalled that public open-source encryption has a notification-based exemption and that closed binaries are treated differently. That recollection is UNVERIFIED (LRR §7 S-9; BC M14).
- **Question.** How is a closed-source Android APK that contains standard TLS libraries classified for export, given that it is published by a Yemen-resident developer and hosted on US services (GitHub Releases)? Is any filing or notification needed before the first public release?
- **Blocks.** R1a public release.
- **Default if no answer.** None recorded in the files. The item stays open.

### C-03. Product name trademark clearance

- **Background.** The product name has not been checked for trademarks (LLR L12: NOT INVESTIGATED). Separately, the files say we must not use the names "Seal" or "YTDLnis" (LLR §3.1).
- **Question.** Is the chosen product name (to be supplied by the sponsor) clear to use in the markets in C-09, in Arabic and Latin script?
- **Blocks.** Before the public beta (R1a).
- **Default if no answer.** None recorded. The name is not cleared.

### C-04. Arabic UI font licence

- **Background.** The app will bundle an Arabic font chosen in spike S9. Its licence has not been read (LLR O7).
- **Question.** Once the team names the font, does its licence allow bundling it inside a closed-source APK distributed free of charge, and what notice is required?
- **Blocks.** R1a (S9 is an R1a exit item).
- **Default if no answer.** None recorded. Read the font licence before shipping (LLR §2.4).

### C-05. Sponsor's sanctions position and service providers

- **Background.** The US Yemen-related sanctions programme rests on EO 13611, which blocks designated persons. Board C read it as list-based, not comprehensive (LRR §7 S-1, S-2). Since 2025, foreign banks and vendors have been "de-risking" Yemen-linked customers. Some vendors exclude Yemen; GitHub does not name Yemen (S-3, S-6, S-7). Whether the sponsor or any counterparty is designated, and whether living in Sana'a or Aden changes how vendors treat him, is UNKNOWN (S-8).
- **Question.** (a) Is there any sanctions restriction on the sponsor or on publishing this app from Yemen? (b) Does residence in Sana'a versus Aden change the answer or vendor treatment? (c) Can a Yemen-resident customer lawfully use code hosting (GitHub), a domain registrar, web hosting, a crash-report server, CI and e-mail providers? Which checks should be made first?
- **Blocks.** R1a public release (distribution needs these accounts).
- **Default if no answer.** Redundancy: two release mirrors at different providers and jurisdictions, and repository backups (LRR §7; BP §8.1 item 6, §9.4).

### C-06. Jurisdiction of publication and a possible foreign entity

- **Background.** The files raise the question of which country the app is published from, and whether a company abroad would be advisable for identity, hosting and export reasons (LRR R5). Nothing has been decided.
- **Question.** From which jurisdiction should the app be published? Is a foreign legal entity advisable, and what would it change for identity exposure, hosting, export (C-02) and complaints?
- **Blocks.** R1a public release.
- **Default if no answer.** None recorded. The sponsor publishes in his own name and location.

### C-07. Distribution without Google developer registration (D-077)

- **Background.** The sponsor decided not to register as a Google developer (D-077). Today, installs from the website or GitHub are unaffected. After Google's global rollout ("2027 and beyond", no date), users would need ADB or a one-day "advanced flow", and updates fail when that flow is off (DO §3 F1, F7; §4.1). The files list three effects. First, the developer's identity is not tied to the package in Google's registry. Second, the website, domain, GitHub account, e-mail and signing-certificate fields still identify him (LRR §8). Third, another party could register our package name with their own key. Google then gives priority to the key with most installs, otherwise to the first to register (DO F6, C-4).
- **Question.** (a) Does publishing without a verified developer identity create any legal duty to identify the publisher elsewhere, for example on the website or in the app, in the markets in C-09? (b) What can the sponsor do legally if a third party (for example a repackager) registers our package name with Google? (c) What should the signing certificate's subject fields contain, given (a)?
- **Blocks.** R1a public release.
- **Default if no answer.** D-077 stands. Package names are frozen and signing keys generated and backed up (SP-2, SP-3). The certificate fingerprint is published on the website and in the app (DO §4.3 items 1, 6). The decision is revisited when Google announces a global date (DO §4.3 item 4).

### C-08. Privacy law

- **Background.** The design is private by default. There is no account, no ads, no analytics, crash reports are opt-in with redaction, and no IP address is stored (ADR-014; LRR §9). The files mark as [counsel] the GDPR duties that would apply if EU users are targeted at scale, such as an EU representative. Yemeni data-protection law is NOT INVESTIGATED.
- **Question.** With this design, what privacy-law duties apply (a) in Yemen, (b) in the EU if the app is offered there, and (c) in the other markets in C-09? Does opt-in crash reporting change the answer?
- **Blocks.** R1a public release (opt-in crash reports are R1a).
- **Default if no answer.** Privacy by default as above. No EU-specific steps.

### C-09. Target markets and country-specific risk, including Yemen

- **Background.** The project has not fixed a list of target countries. The files raise several. **Germany:** courts in Hamburg held a host liable for youtube-dl's website in 2023 and 2024 (LRR §3). **United States:** §1201, the Yout v. RIAA case pending at least to April 2026, and the Cox intent standard (LRR §2, §3). **France:** distributors' pressure on Real-Debrid (LRR §5). **Brazil, Indonesia, Singapore and Thailand:** Google verification has been enforced there since 30 Sep 2026 (DO F1). **Yemen:** where the sponsor lives. Yemeni domestic law is NOT INVESTIGATED (LRR header).
- **Question.** (a) Which countries need a specific legal check before the first public release, given that the app is offered as a free direct download worldwide in Arabic and English? (b) Does Yemeni law (copyright, encryption, telecommunications, publication of software) impose any duty or restriction on this app or its publisher?
- **Blocks.** R1a public release. The answers also scope C-01, C-03, C-08 and C-25.
- **Default if no answer.** None recorded. The app is offered worldwide with no country-specific behaviour in the core.

## 4. Questions blocking R1b (torrent, browser, streams)

### C-10. FFmpeg: our own LGPL build and codec patents

- **Background.** FFmpeg is used only as our own LGPL build: no GPL or "nonfree" parts, no x264 or x265, dynamically linked, the exact source and configure line published, credit in About, and no reverse-engineering ban (LLR §3.2). The FFmpeg inside youtubedl-android is a GPL build and is not used in the core. FFmpeg's own legal page warns about patent claims against commercial products. The plan uses the phone's hardware codecs through Media3 first and remuxes without re-encoding (LLR §3.2 item 6).
- **Question.** (a) Is the checklist in LLR §3.2 sufficient for LGPL compliance in a closed-source APK? (b) What codec-patent exposure exists for H.264, HEVC and AAC decoding and for remux-only use (no encoding), and in which countries?
- **Blocks.** The optional FFmpeg media module, R1b (HLS/DASH merge, TS to MP4) and R2 (LLR L4 "R1–R2").
- **Default if no answer.** Media3 first, remux only, own LGPL dynamic build with the full checklist (ADR-011; BP §8.3 item 6).

### C-11. Torrent libraries: libtorrent, jlibtorrent, libtorrent4j

- **Background.** The torrent engine is libtorrent (BSD-3-Clause, with bundled parts under the Boost licence and others), wrapped by jlibtorrent (MIT; first choice) or libtorrent4j (MIT). Native builds also contain Boost (BSL-1.0) and OpenSSL (Apache-2.0 for 3.x; known, not re-read). The Boards read these licences from the licence files (LLR §2.3). GPL clients such as LibreTorrent and qBittorrent are reference only; no code is copied.
- **Question.** (a) Do these licences allow use in a closed-source APK on the terms the files record? (b) Is keeping copyright notices and licence texts in an in-app notices screen and an SBOM sufficient? (c) Do the "other" bundled components listed in libtorrent's licence file add any duty?
- **Blocks.** R1b (basic torrent).
- **Default if no answer.** Ship with all notices and licence texts, generated in CI. The build fails on any GPL or AGPL dependency in the core (NFR-COMP-08; LLR §3.1).

### C-12. Ad-block hosts and filter lists bundled in the app

- **Background.** R1b ships hosts-list ad blocking in the built-in browser with a default list (ADR-018 item 1; OD-6, approved by D-078). The licence of each list to be bundled has not been read (LLR O6). The engine adblock-rust (MPL-2.0) comes later and is listed separately.
- **Question.** Once the team names the candidate lists, may each be redistributed inside a closed-source APK, and with what notice? Is it different if the app downloads the list from its source at run time instead of bundling it?
- **Blocks.** R1b.
- **Default if no answer.** None recorded beyond "read each list's licence before R1" (LLR L6).

### C-13. "Try an unprotected variant before warning about DRM"

- **Background.** The app detects Widevine, PlayReady and FairPlay and refuses protected content (NFR-LEG-01). IDM has an optional panel that first tries an unprotected protocol before it warns. The files say the app "never present[s] an attempt to fetch an unprotected variant as a way around protection", and that IDM's behaviour is not copied without counsel (LRR §2).
- **Question.** When a page offers both a DRM-protected stream and an unprotected one, may the app offer the unprotected one? If so, under what conditions and with what wording?
- **Blocks.** R1b (DRM refusal is an R1b exit criterion: Development_Roadmap line 190).
- **Default if no answer.** Not copied. A DRM signal stops the task (FR-149 refusal rule).

## 5. Questions blocking R2

### C-14. Clear-key AES-128 HLS decryption (B-0357, FR-149)

- **Background.** Many streaming sites send video in small pieces (HLS) encrypted with AES-128, and give the player the key from a link in the playlist. This is a delivery method, not DRM in the project's sense (LRR §2). The app would use only the key the playlist itself points to, in the same session the user is allowed to watch. Any DRM signal stops the task before a key is fetched: a KEYFORMAT other than identity, SAMPLE-AES, DASH ContentProtection, or an EME licence request (FR-149; FR §4 X-8). The project classes this as legitimate compatibility (class b) but refers it to counsel before R2 (CE §8; FR-149). Whether a given site's key delivery counts as an access control is "a per-site legal question" (LRR §2).
- **Question.** Is decrypting clear-key AES-128 HLS, with the key fetched from the playlist's own key URI in the user's authorised session and with the DRM refusal rules above, lawful in the markets in C-09? Are there conditions (wording, logging, site types) under which it is not?
- **Blocks.** R2 (B-0357 is scheduled in R2 and "referred to counsel with this FR before R2").
- **Default if no answer.** Kept in R2 with the boundary above (Feature_Prioritization.csv B-0357, scope "IN SCOPE"). **Sponsor note:** the files schedule this row but also send it to counsel before R2. If no opinion arrives, someone must decide whether R2 ships it. The files do not say who.

### C-15. HLS key and IV supplied by the user (B-0358)

- **Background.** This is a field where the user types in a decryption key and starting value for an HLS stream. It is lawful for clear-key streams the user is entitled to. But the same field can be used with keys obtained outside the authorised flow (CE §4). If released, it would accept only METHOD=AES-128 playlists with no DRM signal (FR-149; Media_Acquisition_Specification P-1). The files exclude a general "paste your keys" input for DRM (NFR-LEG-01).
- **Question.** May the app offer a user-supplied AES-128 key and IV field for non-DRM HLS streams, limited as described? If yes, with what conditions?
- **Blocks.** R2 (proposed release).
- **Default if no answer.** Not scheduled (CSV: "Not scheduled — legal review required before scheduling (proposed R2)").

### C-16. Viewing captured AES-128 keys (ODM-0974)

- **Background.** One competitor shows a "click here to view captured AES-128 decryption keys" option. Showing keys lets them be reused outside the session that received them. The files ask whether this is a lawful compatibility aid or a key-export tool (CE §4). The row also rests only on the third-party repackaged 1DM+ copy, so it is held under D-079 until confirmed on the genuine app.
- **Question.** May the app display to the user the AES-128 keys it captured during an authorised session (no DRM)? Is that different from using them internally?
- **Blocks.** R2 (proposed).
- **Default if no answer.** Not scheduled (CE §4; also held under D-079).

### C-17. Throttle detection and re-extraction (A-0034)

- **Background.** When a download link expires, fetching a fresh link is ordinary and lawful. On YouTube, though, a slowed-down speed signals an unsolved "n-parameter" challenge, so re-extracting can be a way round that protection (CE §4). The challenge solver itself is excluded (B-0278).
- **Question.** May the app detect a sharp speed drop and fetch a fresh link from the same source? Must it exclude YouTube, or any site where the drop signals an unsolved challenge?
- **Blocks.** R2 (proposed).
- **Default if no answer.** Not scheduled (CSV A-0034).

## 6. Questions blocking R3

### C-18. SABR-era YouTube delivery handling (B-0386)

- **Background.** YouTube has a newer delivery method, SABR. This row follows a NewPipe workaround. The project has not read whether that workaround is ordinary protocol support or a way round a protection (CE §4).
- **Question.** If the team supplies a technical description of the SABR handling, is it protocol support that may ship, or circumvention?
- **Blocks.** R3 (proposed).
- **Default if no answer.** Not scheduled (CSV B-0386).

### C-32. Single-request playlists: skipping repeated requests (S-0014) and a page hook for signed playlists (S-0021)

- **Background.** Two features come from XDM 9 (DSK-004 dossier P-03, P-04). S-0014 skips a playlist the sniffer has already seen; XDM's own text says it is for sites that answer a repeated playlist request with HTTP 410. S-0021 injects a hook script into a page in our built-in browser so the playlist the page fetches once (often a signed, single-use URL) is captured from that one request. Cat-Catch has the same "one-time URL / manifest hooking" capability (DSK-221 T-K-02). Board ruling D-091 (2) classed both as class (c) (CE §4).
- **Question.** Is capturing a single-use, signed playlist from the page's own request, or avoiding a second request that the site would refuse, ordinary capture of what the user's session already received, or does it evade an access control that the site sets with single-use URLs?
- **Blocks.** R3 (proposed) for S-0014 and S-0021.
- **Default if no answer.** Not scheduled (CSV S-0014, S-0021; D-089).

### C-34. In-app resource search across sites (S-0012)

- **Background.** Xunlei for Android searches resources across sites inside the app with recommendations (AND-050 dossier). The row was accepted by D-088 (2) with "legal review required" (S-0012). The product already excludes built-in content search for torrents (A-0399, NFR-LEG-02).
- **Question.** May the app offer a search across third-party sites for downloadable resources, and under which limits (no index of our own, user-chosen sources only)?
- **Blocks.** R3 (proposed).
- **Default if no answer.** Not scheduled (CSV S-0012).

## 7. Questions blocking R4 (universal sources and plug-ins)

### C-19. GPL separation: closed core plus separately distributed GPL Extractor Pack (ADR-009, ADR-010)

- **Background.** The sponsor adopted licence strategy (b), subject to a lawyer's review (D-076 (a)). The main app (the "core") is closed source and uses only permissive libraries. Website-specific extraction lives in an optional, separately installed app, the "Extractor Pack", which may be GPL-3.0 (youtubedl-android). The two talk only through a public, versioned IPC interface. The core sends a URL, plus cookies per site with the user's consent. The pack returns a JSON list of variants, headers and metadata. No code is shared, and the core works fully without the pack (ADR-009 Decision items 1–4). The GNU FAQ says pipes, sockets and command-line arguments are normally used between separate programs, but exchanging complex internal data structures can make two parts one combined program (LLR §1 item 3). ADR-010 prefers a Chaquopy host (MIT). If spike S4 confirms it works, the pack contains no GPL component. The GPL fallback is youtubedl-android. An optional aria2 bridge (GPL-2.0-or-later with an OpenSSL exception) would also be a separate process (LLR §2.2).
- **Question.** (a) Is a closed core that talks to a separately installed GPL-3.0 pack through this public, versioned IPC contract a separate program or a combined work? (b) Does passing cookies and headers change the answer? (c) Does the same answer cover the optional aria2 bridge run as a separate process?
- **Blocks.** R4 (spike S12 and writing the pack). The opinion is requested in R0 so that it is ready (Development_Roadmap line 151).
- **Default if no answer.** The pack is not written as a GPL pack. If counsel rejects separation, or gives no opinion, the fallback is a fully permissive pack (yt-dlp source, Chaquopy and QuickJS-NG, with our own LGPL FFmpeg) and the same contract (LLR §5; ADR-009 Risks; Development_Roadmap RR-5). If neither runtime works, or counsel advises against site extraction, the pack is not shipped (ADR-010 Risks).

### C-20. The core's certificate check on the pack

- **Background.** Because cookies and headers may pass to the pack, the core binds only to a pack signed with our expected certificate, and the pack checks the core's certificate the same way (ADR-009 item 5). The licensing team found a tension (LLR §5.1 T-1). First, "any third party may implement the contract" is then not true in practice. Second, a user who rebuilds the pack from the published source cannot use it with the core. Third, F-Droid re-signs apps with its own key. GPLv3's "Installation Information" terms for user products were known to the team but not re-read ([K]).
- **Question.** (a) Does the certificate check weaken the "two separate programs" argument in C-19? (b) Does it conflict with GPLv3's installation-information terms? (c) Would a user-confirmed binding to any pack, with cookies passed only after explicit consent for each pack, be preferable?
- **Blocks.** R4 (S12, before the pack is written).
- **Default if no answer.** The check stays as in ADR-009 item 5.

### C-21. The core offering, downloading or installing the pack

- **Background.** Today the plan is that the user fetches the pack from a separate web page with its source. A "store-safe" build of the core does not mention the pack at all (ADR-009 item 6).
- **Question.** If the core instead offers, downloads or installs the pack for the user, does the analysis in C-19 change?
- **Blocks.** R4 (pack onboarding design).
- **Default if no answer.** The user fetches the pack from a separate page.

### C-22. The pack in F-Droid's main repository

- **Background.** F-Droid builds and re-signs most apps with its own key. The core accepts only a pack signed with our key (C-20), so an F-Droid-built pack would be refused (LLR §5.1 T-1; Release_Strategy RS-Q4).
- **Question.** Can the GPL pack be offered through F-Droid's main repository, given F-Droid's signing and the core's expected-certificate check?
- **Blocks.** R4.
- **Default if no answer.** The pack is offered from our website and our own F-Droid-format repository (DO §7).

### C-23. gallery-dl and youtubedl-android in the same pack

- **Background.** gallery-dl's licence text is GPL-2.0. Whether it says "or later" was not read. youtubedl-android is GPL-3.0. gallery-dl is an R4 candidate for the pack only (LLR §2.5).
- **Question.** If both enter the pack, is the combination compatible?
- **Blocks.** R4 (only if gallery-dl is added).
- **Default if no answer.** gallery-dl is not added.

### C-24. jed2k licence

- **Background.** jed2k (an optional ed2k library) has an ambiguous licence file. It says Apache-2.0, then prints BSD-style conditions. The team notes it is permissive either way (LLR §2.3, O8).
- **Question.** Which licence governs jed2k, and what notice does it require in a closed-source APK?
- **Blocks.** R4 (ed2k).
- **Default if no answer.** Not used until confirmed.

### C-25. Shipping site-specific extraction at all; Germany

- **Background.** The core only captures what a page itself requests. Site-specific extraction lives only in the optional pack (LRR §3 posture 2). The cited precedents differ. In the US, GitHub reinstated youtube-dl in 2020. In Hamburg, a host was held liable for youtube-dl's website in 2023 and 2024, with a further appeal undecided. In the US, Yout v. RIAA was still pending in April 2026, and the Cox ruling stresses intent (LRR §3). The pack carries no YouTube challenge solver and no PO tokens (ADR-010 refusal rule).
- **Question.** (a) Does shipping site-specific extraction, even in a separate optional pack without any challenge solver, expose the developer under §1201 or German law? (b) Should it be geo-restricted (for example by default off in Germany) or not shipped at all? (c) What marketing and support-reply rules reduce intent risk beyond LRR §3 posture 1–6?
- **Blocks.** R4 (the pack's content).
- **Default if no answer.** The core keeps generic capture only. The pack is not shipped without an opinion (ADR-010 Risks; Development_Roadmap line 232).

### C-26. YouTube downloading without challenge solving or PO tokens (B-0277)

- **Background.** The row "YouTube downloading" is not itself circumvention. But YouTube now requires a JavaScript challenge solver and proof-of-origin (PO) tokens for most clients. The project has excluded both as circumvention (B-0278, B-0279). So YouTube downloading may not work at all without them. YouTube's terms of service were not fetched (CE §4; ADR-010).
- **Question.** May the pack offer YouTube downloading where it works without any challenge solving or PO tokens, with an extractor that returns "not supported" whenever one would be needed? Are YouTube's terms of service, or the Hamburg rulings, a separate obstacle?
- **Blocks.** R4 (proposed).
- **Default if no answer.** Not scheduled (CSV B-0277). No YouTube feature is promised in release notes or marketing (ADR-010 Risks).

### C-27. Pack extractors on other sites that de-obfuscate signed or ciphered URLs

- **Background.** yt-dlp has about 1,900 site extractors. Some may decode a site's scrambled or signed video links. The files call extraction that "solves a site's protection (rolling cipher …)" high risk. Which extractors do this was NOT INVESTIGATED (CE §4; ADR-010 Decision).
- **Question.** Must the pack disable every extractor that de-obfuscates signed or ciphered media URLs? If not, by what test should the team decide which may ship?
- **Blocks.** R4 (before the pack ships).
- **Default if no answer.** Held. Not shipped before an opinion (ADR-010 Decision).

### C-28. Debrid services with the user's own account (10 rows)

- **Background.** Debrid services (Real-Debrid, AllDebrid, Premiumize, TorBox) fetch files on their own servers for a paying user. Using them to "unlock" hoster links is excluded as circumvention (A-0428, A-0431, B-0709; D-082 (2)). The remaining uses with the user's own account are classed as unclear. They are: cloud torrents, streaming links, device login, new-location login check, Premiumize transfers, cache check, TorBox torrents and Usenet, push to other clouds, supported-host detection, and AllDebrid delayed-link polling. After a French distributors' notice in 2024, Real-Debrid added filters, blocked hosters and restricted its API (LRR §5).
- **Question.** In what form, if any, may the app integrate debrid services using the user's own account, for these 10 rows: A-0429, A-0430, A-0432, A-0433, A-0434 (transfer part), A-0435, A-0436 (torrent and Usenet part), A-0437, A-0438, B-0710?
- **Blocks.** R4 (proposed).
- **Default if no answer.** No debrid feature. If an opinion allows it, R4 only: the user's own account, no affiliate links, no bundled accounts, no promotion of named services, never link unlocking (LRR §5; Development_Roadmap R4 row).

### C-29. Hoster integrations with the user's own accounts

- **Background.** The `hosters` module (file-hosting sites, logging in with the user's own premium account) "ships after legal review" (LRR §5; BP §3.2 row 21). Bypassing wait timers or captchas is excluded. Hoster pages' own terms may forbid automated use (LRR §4, UNVERIFIED).
- **Question.** In what form, if any, may the app log in to file hosters with the user's own account and download from them, without bypassing timers or captchas?
- **Blocks.** R4.
- **Default if no answer.** Not shipped (hosters and sync architecture deferred: OD-8, approved by D-078).

### C-30. Encrypted link containers: DLC, CCF, RSDF (A-0449)

- **Background.** Link-list files such as NZB, Metalink and SFDL are plain formats and lawful to read. DLC, CCF and RSDF are encrypted link lists whose decryption uses JDownloader's key or service (CE §4). Decryption through a provider is already excluded (A-0439).
- **Question.** May the app open DLC, CCF or RSDF files locally, and with which key or service?
- **Blocks.** R4 (proposed).
- **Default if no answer.** Not scheduled for the DLC, CCF and RSDF part (CSV A-0449).

### C-31. Policy for the plug-in repository and extractor plug-ins (B-0283, A-0441)

- **Background.** R4 adds a plug-in system and a signed plug-in repository. Third parties could write plug-ins that add the excluded functions: challenge solvers, PO-token providers, debrid unlockers. The product cannot inspect every plug-in a user installs. Team P proposes that the signed repository refuses such plug-ins (LRR R10; CE §4).
- **Question.** (a) Must the signed repository refuse plug-ins that add circumvention? (b) What is the developer's exposure for plug-ins a user installs from elsewhere (for example in developer mode)? (c) What terms should plug-in authors accept?
- **Blocks.** R4.
- **Default if no answer.** Team P's proposal: the signed repository refuses them (CE §4). The policy for developer mode is not decided.

---

### C-33. xdm-core 9.0.9 Apache-2.0 snapshot (no release blocked)

- **Background.** XDM's engine module `xdm-core` was Apache-2.0 up to and including 9.0.9; from the next release it is GPL-3.0-or-later with additional terms (DSK-004 dossier §19, conflict C1, read from `xdm-core/NOTICE`, the SPDX headers and the trees at v9.0.9 and v9.0.10). Board ruling D-091 (3): the GPL change ends any idea of reusing current XDM code in the closed core; whether the 9.0.9 snapshot (commit 805ded0) may still be used is for counsel. The project does not plan to use it: ADR-002 keeps our own OkHttp-based engine.
- **Question.** If the team ever wanted to study or reuse code from the Apache-2.0 snapshot at 9.0.9, may it do so although later versions of the same module are GPL-3.0-or-later with additional terms, and what would it have to keep (NOTICE, attribution, the exact snapshot)?
- **Blocks.** No release (information for ADR-002 and Engine_Embedding_Table.md).
- **Default if no answer.** Not used; no XDM code enters the product.

---

## Annex A. Open licence facts the team will read itself (no lawyer unless ambiguous)

LLR §4 lists open licence facts that the team can settle by reading licence files at dependency intake. They go to counsel only if the text is ambiguous. They are O1 (Kotlin, Compose, AndroidX, Koin, coroutines; R0 intake), O2 (Apache Commons Net; R3), O3 (smbj in the published POM; R3), O4 (ACRA R1a, SQLCipher later), O5 (CPython and Chaquopy native parts; S4 / R4) and O9 (unRAR, only if 7-Zip-JBinding is chosen). Also the uGet, jaudiotagger and SponsorBlock data items in O8.

## Annex B. Sponsor decision, not for counsel first

**R11: built-in DPI-circumvention transport (RTF-0005).** This is a local VPN or SOCKS5 tool that disguises traffic so a network operator's or state's deep-packet inspection cannot block it (ByeDPI type). It is EXCLUDED pending the sponsor's decision. The Team P lead recommends leaving it out. A user may still run their own external app behind the ordinary SOCKS5 proxy (A-0238), which the product neither bundles nor promotes (CE §3; UNRESOLVED_QUESTIONS SP-A). If the sponsor wants it, it would then need counsel.

## Annex C. What is already decided and not asked

- DRM circumvention (B-0428, B-0429) and every CE class (a) item: excluded (Research_Standards §8, §23; D-082 (2); D-084 (1)).
- Own-network reconnect (B-0608, B-0662; R-0039) is ordinary networking. Resetting a hoster's per-IP limit is excluded (D-085).
- No built-in content search, index or "popular downloads". Torrent search only as a user-installed plug-in (NFR-LEG-02).

## Correction log — Board ruling D-091 (2026-11-18) (PR, 2026-11-18)

| Change | Where |
|---|---|
| D-091 (2): S-0014 and S-0021 class (c) → question C-32 (blocks R3) | §2, §6 |
| D-091 (3): xdm-core GPL-3.0 change; the 9.0.9 Apache-2.0 snapshot → question C-33 (no release blocked; default: not used) | §2, new section before Annex A |
| Stale count fixed: the legal-review rows are 18 (15 + S-0012, S-0096, S-0098 of D-088 (2) + S-0014, S-0021 of D-091); S-0012 had no question → C-34 (blocks R3); S-0096, S-0098 → C-28 | §2 |
| Totals: 34 questions (R1a 9, R1b 4, R2 4, R3 3, R4 13, none 1). The Arabic summary's "31" is the count before this ruling | §2 |
