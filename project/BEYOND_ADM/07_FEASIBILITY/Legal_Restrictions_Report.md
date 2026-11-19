# Legal Restrictions Report — Download Module (fast track, Wave 1)

| Field | Content |
|---|---|
| Phase | 7 — legal part of the former "Security and Legal Restrictions Report"; the security part is **DEFERRED** (Research_Standards §25) |
| Owner role | Team P (Deliverables_Map row 10: Legal Restrictions Report) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed. **Not legal advice.** Every item marked [counsel] needs a lawyer before release |
| Inputs used | `research/team7_platform_tech.md` §4, §7 = **T7**; `research/team6_media_capture.md` §6 = **T6**; `research/team5_protocols.md` §4.2, §6 = **T5**; `research/board_C_review.md` V34–V38, V53–V61, V69, M13–M14 = **BC**; `research/requirements_report.md` §5 = **RR**; `out/build_plan.md` §1.4, §8 = **BP**; NFR-LEG-01/-02; Research_Standards §8; https://ofac.treasury.gov/sanctions-programs-and-country-information/yemen-related-sanctions (fetched 2026-11-18) |
| Limits | No case was re-read this session except the OFAC page; case facts come from the cited reports and Board checks. YouTube's terms of service were never fetched (T6 §6 item 4). Yemeni domestic law, EU law beyond the cited cases, and the sponsor's personal sanctions status: NOT INVESTIGATED. Payment and business models: OUT OF CURRENT SCOPE |

## ملخص عربي

الخطر القانوني يتركز في نقطتين: تجاوز حماية تقنية (DRM أو «التشفير المتغيّر» في YouTube) والتسويق الموجَّه لخدمات بعينها. التطبيق يكشف DRM ويرفضه دائماً، ولا يحتوي أي مسار لفك التشفير. سوابق youtube-dl متباينة: GitHub أعاده في الولايات المتحدة عام 2020، بينما حمّلت محاكم هامبورغ مستضيف موقعه المسؤولية (2023 ثم 2024)، وقضية Yout ضد RIAA ما زالت معلّقة حتى أبريل 2026 على الأقل. لذلك يبقى الاستخراج الخاص بالمواقع خارج النواة. خدمات debrid تعرضت لضغط قانوني فرنسي وقد تنقطع فجأة، فلا تدخل قبل رأي محامٍ. التورنت: عنوان IP مرئي للأقران والرفع جزء من البروتوكول، ويجب إفصاح ذلك للمستخدم. العقوبات: البرنامج الأمريكي الخاص باليمن قائم على حجب أشخاص محددين بالاسم (EO 13611)، وليس حظراً شاملاً بحسب قراءة المجلس C؛ لكن كل مزوّد خدمة يطبّق فحصه الخاص، وحالة الراعي الشخصية غير معروفة لنا. قرار عدم التسجيل لدى Google (D-077) يقلل ربط هوية المطوّر بالتطبيق في سجل Google، لكن الموقع والنطاق وGitHub تبقى نقاط تعريف. ليست مشورة قانونية.

تصحيح 18-11-2026: كل ميزة تتجاوز ضوابط الوصول (ترويسة X-Forwarded-For مزيفة، تقليد بصمة TLS للمتصفح، انتحال هوية عميل التورنت، حل تحديات JavaScript ورموز PO في YouTube، حل الكابتشا آلياً أو عبر خدمات مدفوعة، فتح روابط المستضيفات عبر خدمات debrid، فك تشفير حاويات الروابط، تنزيل نسخ بلا علامة مائية) صُنِّفت «مقيّدة أو غير ممكنة» واستُبعدت (EXCLUDED)، وبقي نقل تجاوز الفحص العميق للحزم (DPI) مستبعداً بانتظار قرار الراعي. وما زال فك تشفير HLS بمفتاح AES-128 مكشوف ودون أي إشارة DRM مسموحاً مع حدود واضحة، ويُعرض على المحامي. السجل الكامل في 07_FEASIBILITY/Circumvention_Exclusions.md.

## 1. Where the legal risk sits

| Feature area | Exposure | Basis |
|---|---|---|
| Generic HTTP/FTP download of a URL the user supplies | Lower, non-zero | T7 §7.2 |
| Torrent as a protocol, no built-in search | Lower, non-zero; user exposure through uploading | T5 §6 |
| Capture of unprotected streams a page requests (HLS/DASH sniffing) | Lower, non-zero | T7 §7.2 |
| Site-specific extraction that solves a site's protection (rolling cipher, JS challenge, PO token) | **High**, especially in Germany. JS challenge solving and PO tokens are now **restricted or infeasible** (EXCLUDED, §12); other extractors that de-obfuscate protected URLs are held for counsel (R1) | T6 §6 item 2; T7 §7.1 |
| DRM circumvention | **Prohibited** | T6 §6 item 1 |
| Marketing naming specific services; inducement language | **High** (intent standard) | T7 §7.3 items 3–4 |
| Built-in content search, indexes, "popular downloads", pre-configured piracy-site search | **High** (contributory liability) | T5 §6; NFR-LEG-02 |
| Debrid and hoster integrations | Medium to high; continuity risk. Hoster-link unlocking through debrid is **restricted or infeasible** (EXCLUDED, §12); other debrid use waits for counsel | T5 §6 |
| Other access-control circumvention (fabricated X-Forwarded-For, TLS-fingerprint imitation, peer-ID spoofing, captcha solving, watermark-free variants, DPI-circumvention transport) | **Excluded** as restricted or infeasible (§12); DPI transport pending a sponsor decision | client_requirements §3, §7; Research_Standards §8, §23 |

## 2. DRM: detect and refuse

**Law (as reported).** Under 17 U.S.C. §1201, circumventing a measure that controls access to a copyrighted work is prohibited, and so is making or distributing tools primarily designed for that purpose or for defeating copy controls (T6 §6 item 1, source S60, High). EU equivalents (InfoSoc Directive Art. 6): UNVERIFIED this session.

**Product rules (already in requirements).**

| Rule | Where it is required |
|---|---|
| Detect Widevine, PlayReady and FairPlay protected content and refuse with a plain explanation | NFR-LEG-01; BP §8.2 "DRM policy" |
| No CDM keys, no key extraction, no licence-server emulation, no "paste your keys" input (N_m3u8DL-RE-style `--key`) | NFR-LEG-01; T6 §6 item 1 |
| Keep separate in every record: encrypted connection, authenticated resource, encrypted file, DRM-protected content | Research_Standards §8 |
| Never present an attempt to fetch an unprotected variant as a way around protection; IDM's optional panel does try an unprotected protocol before warning (BB §4 row 52) — we do not copy that behaviour without counsel | [counsel] |
| Acceptance: 100% of the S5 DRM reference pages refused | NFR-LEG-01; BP §6 S5 |

AES-128 HLS encryption with a key served to the player by the page is a delivery mechanism, not DRM in the sense above (T6 §7 "AES-128 trivial"); whether a given site's key delivery counts as an access control is a per-site legal question [counsel].

## 3. Copyright and non-DRM protections: youtube-dl and related precedents

| Date | Event | Source (as cited) | What it tells us |
|---|---|---|---|
| Oct–Nov 2020 | GitHub removed youtube-dl after an RIAA notice under DMCA §1201; reinstated it after EFF argued the "signature" mechanism is not an effective access control and the test references were fair use (and were removed). GitHub added expert review and a dispute step for §1201 claims | EFF, 17 Nov 2020 (BC V59 CONFIRMED; exact 16 Nov date not in that article) | US platform outcome favourable, but the notice itself shows the tool-maker is the target |
| 2023; reported 27 Nov 2024 | Hamburg Regional Court, then the Higher Regional Court of Hamburg, held host Uberspace liable for hosting youtube-dl's website, treating the tool as circumventing YouTube's protection. Plaintiffs Sony, Warner, Universal; site offline in 2023 under threat of a €250,000 fine; a further appeal undecided | TorrentFreak 2024-11-27 (BC V60 CONFIRMED) | In Germany even a host was liable; infrastructure providers are pressure points |
| End 2022 → 2026 | Yout v. RIAA: district court dismissed Yout's suit seeking a declaration of legality; Second Circuit appeal (22-2760) argued Feb 2024, still pending in April 2026; parties filed letters on the Supreme Court's Cox v. Sony ruling (contributory liability turns on intent, shown by inducement or a service tailored to infringement) | Digital Music News 2026-04-13; TorrentFreak 2026-04-03 (BC V61 CONFIRMED). Status after April 2026: UNKNOWN | Stream-ripping legality in the US is unsettled; intent evidence (marketing, support replies) matters |
| Mar 2022 | YouTube Vanced shut down after a Google cease-and-desist | Android Authority (T7 §7.1 [V]) | Platform owners act against third-party clients |
| Jan 2024 | Tachiyomi stopped development after legal threats over extensions reaching pirated manga | T6 §6 item 5 (S61) | A plug-in system shifts risk but does not remove it |
| 2026 | Media-downloader apps are generally absent from Google Play because Play bars facilitating unauthorised downloading of streaming content | Android Headlines 2026-05 (T7 §7.1, secondary source) | Distribution consequence (Distribution_Options) |

**Product posture (BP §8.1, kept):**

1. General download manager. No third-party service names or logos in the app name, store listing, screenshots, ads or support replies.
2. The core captures generically what a page itself requests. Site-specific extraction lives only in the optional Extractor Pack (ADR-009). Whether it ships at all, and with geo-aware defaults for Germany, is open [counsel] (Legal_Licensing_Review L5).
3. No hosting, indexing or searching of content; torrent search only as a user-installed plug-in (NFR-LEG-02).
4. A copyright contact address and a documented, prompt complaint process. DMCA safe harbours protect hosts of user content; they are not a shield for a tool-maker against §1201 claims (T7 §7.3 item 5, [K]) [counsel].
5. No inducement language anywhere, including support replies and community posts (Cox intent standard).
6. Infrastructure resilience: release mirrors at different providers and jurisdictions; no single distribution account (BP §8.1 item 6).

**Copyright of the downloaded content.** Downloading may be lawful for own content, public-domain or Creative Commons works, licensed content, or private-copy exceptions in some countries; redistribution generally is not. The terms of use state that the user is responsible (T6 §6 item 3; BP §8.2).

## 4. Site terms of service

| Item | Fact | Consequence |
|---|---|---|
| Video platforms | Most platforms forbid downloading outside their own features; YouTube's ToS text was not fetched (UNVERIFIED, T6 §6 item 4) | Extraction in the pack only; never in store builds |
| Account and IP blocks | yt-dlp's PO-token guide warns of blocks; its FAQ describes 429/402 IP blocking (T6 §6 item 4) | Logged-in extraction warns the user that their account may be blocked |
| Google Play | Forbids using a service or API in a way that violates its terms (RR §5, Play policy answer 9888379) | Relevant only if Play is ever used (excluded by D-077) |
| Hoster pages (wait timers, captchas, download pages) | Bypassing them may breach site terms (T5 §6, UNVERIFIED) | No captcha-solving services (A-0458, A-0455 EXCLUDED; Feature_Prioritization now agrees); no timer bypass; IP reconnect to reset per-IP limits held for counsel |
| Cloud APIs (Drive, OneDrive, Dropbox, pCloud) | Each needs a registered OAuth app; broad scopes may need vendor review; Drive requires warning users before `acknowledgeAbuse` (T5 §6, S71) | R4 work; F-Droid builds cannot carry registered API keys (RR §5) |
| Telegram (TDLib) | Third-party clients need their own `api_id` and must follow Telegram's API terms (T5 §6) | Optional source, R4 |
| VirusTotal public API | 4 requests/min, 500/day, not for commercial products (T6 §6 item 8; BB §2.3 #16) | Not used (BP §8.2) |
| OpenSubtitles | 5/day anonymous, 20/day free account (BB §2.3 #17) | Rate limits apply |
| SponsorBlock data | Licence not confirmed (BB §2.3) | Not used until read |

## 5. Debrid and hoster exposure

| Fact | Source |
|---|---|
| After a formal notice from French film distributors (FNEF), Real-Debrid introduced hash/keyword filters, blocked some hosters, restricted its API, removed instant availability, and announced action against "counterfeit" third-party apps | T5 §6 (S80: TorrentFreak, Nov 2024) |
| Real-Debrid, AllDebrid, Premiumize and TorBox publish documented REST APIs with device-code or PIN flows | T5 §4.2; BB §2.2 #18–20 |
| AllDebrid blocks a login from a new location until confirmed by e-mail; at most 30 active magnets | BB §4 row 42 |

**Position.** Debrid integration can break without notice and may draw rights-holder attention to the app (T5 §1 item 5). Sync and hosters architecture is deferred (OD-8, approved by D-078). The `hosters` module "ships after legal review" (BP §3.2 row 21). Recommendation: no debrid or hoster account features before R4, and in R4 only after counsel; the user supplies their own account; no affiliate links, no bundled accounts, no promotion of specific services.

## 6. Torrent disclosure

| Fact | Source |
|---|---|
| The user's IP address is visible to the swarm; uploading is inherent to the protocol, so users are exposed to copyright notices | T5 §6 (UNVERIFIED general knowledge); BP §8.2 "Torrent disclosure" |
| Shipping pre-configured piracy-site search raises contributory risk far above shipping a neutral client; qBittorrent ships search as user-installed plug-ins | T5 §6 |
| Google Play once rejected BiglyBT over the word "BitTorrent" in its listing | T5 §6 (Wikipedia source, Medium) |
| ed2k/Kad has a long enforcement history (2006 Razorback2 seizure; 2006 MetaMachine settlement; 2007 server injunctions) and anti-piracy fake servers | T5 §6 (S49, Wikipedia) |
| WebTorrent widens the attack surface; libtorrent's notes advise caution | T5 §6; BP §4 (off by default) |

**Required disclosure (first torrent added, and in settings):** your IP address is visible to other peers; your app uploads while downloading and seeding; uploaded bytes count against your data plan; the app offers proxy/VPN binding and upload limits, but these do not make sharing of unlicensed material lawful. Arabic and English. Upload counted in the byte ledger (BP §8.2).

## 7. Sanctions facts for a Yemen-based developer

Only verified facts are listed. Their application to the sponsor's person, residence area and counterparties is a question for counsel [counsel].

| # | Fact | Source | Status |
|---|---|---|---|
| S-1 | The US Yemen-related sanctions programme rests on EO 13611 ("Blocking Property of Persons Threatening the Peace, Security, or Stability of Yemen", 2012), IEEPA, the National Emergencies Act and 31 CFR Part 552. The OFAC page does not itself use the words "comprehensive" or "list-based"; its legal basis is blocking of designated persons. The most recent Yemen-programme actions listed on that page are dated 2021 | OFAC Yemen page, fetched 2026-11-18 | [V] |
| S-2 | Board C read the same programme as targeted (list-based), not comprehensive | BC V36 | [V] (Board reading) |
| S-3 | January 2025 US sanctions on a Yemeni bank and the March 2025 FTO redesignation of the Houthis led foreign banks to reject Yemen-linked payments ("de-risking"); banking is split between Aden and Sana'a authorities; hawala and exchange houses carry much of the flow | MERIP, Sep 2026 (T7 §7.1 [V]) | [V] secondary source. Counter-terrorism designations sit under other OFAC programmes, not the Yemen page in S-1 |
| S-4 | Google: developers in comprehensively sanctioned countries cannot complete developer verification; the check does not run on devices in those countries; no country list is given | Developer-verification FAQ (BC V34) | [V]. Moot while D-077 stands; relevant if registration is revisited |
| S-5 | Yemen is listed as supported for Google Play developer and merchant registration | Play Console help 9306917 (BC V35) | [V] |
| S-6 | GitHub's trade-control page names Crimea, Donetsk, Luhansk and North Korea; Yemen is not named; sanctioned individuals are restricted wherever located | GitHub docs (BC V69) | [V] |
| S-7 | Several commercial providers exclude Yemen (Paddle, Lemon Squeezy, Stripe) — recorded here only as evidence that vendors apply their own country screening, not as a payment topic | BC V53–V55 | [V] |
| S-8 | Whether the sponsor or any counterparty is a designated person; whether residence in Sana'a or Aden changes vendor treatment; whether hosting, domain, CI and e-mail vendors accept a Yemen-resident customer | — | **UNKNOWN** |
| S-9 | Export classification of encryption-containing software hosted on US services | BC M14 (board member recollection) | **UNVERIFIED** |

**Practical consequence (inference, not legal advice):** every service the project relies on (code hosting, release hosting, domain registrar, crash-report server, CI, e-mail) applies its own screening and may close an account under de-risking even where no sanction applies. The mitigation is redundancy (two release mirrors at different providers, repository backups), already in BP §8.1 item 6 and §9.4.

## 8. Identity exposure and D-077

| Point | Effect |
|---|---|
| D-077 (no Google developer registration) | The developer's legal identity is not tied to the package in Google's verification registry. T7 §4.2 noted that verification would make the developer "personally identifiable to complainants"; that exposure is avoided for now |
| What still identifies the developer | Website and domain registration, GitHub account, e-mail, signing-certificate fields (the certificate's subject fields are chosen at key generation [K]) |
| Trade-off | Distribution consequences of D-077 are in Distribution_Options §4 |

## 9. Privacy law

Privacy-by-default posture (no account, no ads, no analytics, opt-in crash reports with redaction, no IP stored) is in ADR-014 and BP §8.2. GDPR obligations if EU users are targeted at scale (EU representative, data-processing terms) are [counsel] (BP §8.2). Yemeni data-protection law: NOT INVESTIGATED.

## 10. Restrictions mapped to product rules

| Restriction | Product rule | Requirement / owner |
|---|---|---|
| §1201 and equivalents | Detect and refuse DRM; no decryption paths | NFR-LEG-01 |
| Access controls (client_requirements §3, §7; Research_Standards §8, §23) | No circumvention of access controls, authorisation or DRM in the core or any pack; boundary for kept compatibility items in FR §4 X-8 | NFR-LEG-03; `07_FEASIBILITY/Circumvention_Exclusions.md` |
| Contributory liability | No content search or index; torrent search only as user plug-in | NFR-LEG-02 |
| Intent standard (Cox) | Neutral naming and marketing; support-reply rule | BP §8.1 items 1, 5 |
| Hamburg precedent | Site extraction outside the core; decision on shipping it at all | ADR-009; [counsel] |
| Site terms | Pack only; warnings on logged-in extraction; no timer/captcha bypass | ADR-009; FR owners R4 |
| Debrid pressure | No debrid before R4; counsel first | OD-8; BP §3.2 row 21 |
| Torrent exposure | First-use disclosure; upload in byte ledger | BP §8.2 |
| Sanctions and de-risking | Redundant providers; counsel on personal status | BP §8.1 item 6, §9.4 |

## 11. Questions for counsel (legal-restriction subset)

R1. Does shipping site-specific extraction (even in a separate pack) expose the developer under §1201 or German law, given the Hamburg rulings? Should it be geo-restricted or not shipped?
R2. Wording of the terms of use, DRM policy, torrent disclosure and copyright-complaint procedure (Arabic and English).
R3. Debrid and hoster integration: acceptable form, if any.
R4. The sponsor's personal sanctions position and the effect of residence area (Sana'a vs Aden) on vendor relationships.
R5. Jurisdiction from which the app is published; whether a foreign entity is advisable (identity, hosting, export).
R6. Encryption export classification (S-9).

## 12. Access-control circumvention: classification (circumvention correction 2026-11-18)

The sponsor's requirements say "Respect copyright, DRM, authorization, service terms, and legal restrictions. Do not circumvent access controls" (client_requirements §3) and "Respect DRM and access restrictions" (§7). Research_Standards §23 classes any capability that depends on defeating DRM or access controls as "restricted or infeasible", never a feature, and §8 forbids researching circumvention as product functionality. Earlier drafts held several such items as features or "pending counsel" (RT-OBJ-010; independent review F-05). Team P with the Chief Architect classed every item found in the project files:

| Class | Treatment | Count |
|---|---|---|
| (a) Circumvention | EXCLUDED, priority removed, no FR, refusal rule in the FR; counsel can reopen only by a written opinion | 16 baseline rows + RTF-0005 (DPI transport, pending a sponsor decision) |
| (b) Legitimate compatibility | Kept, with a stated boundary (FR §4 X-8) | 45 rows |
| (c) Unclear | Kept on record, **not scheduled until counsel's written opinion** | 21 rows + 2 document-level items (non-YouTube extractors that de-obfuscate protected URLs; third-party plug-ins that would add circumvention to the plug-in system) |

Counsel questions added: **R7.** Clear-key AES-128 HLS decryption (B-0357) and a user-supplied key (B-0358): lawful scope and conditions. **R8.** Debrid use with the user's own account other than link unlocking (10 rows). **R9.** IP reconnect to reset hoster per-IP limits (5 rows). **R10.** YouTube downloading without challenge solving or PO tokens (B-0277), SABR handling (B-0386), throttle re-extraction (A-0034), DLC/CCF/RSDF containers (A-0449), viewing captured keys (ODM-0974), Extractor Pack extractors that de-obfuscate signed or ciphered URLs on other sites, and whether the signed plug-in repository and the extractor plug-in system (B-0283, A-0441) must refuse third-party plug-ins that add challenge solving, PO tokens or debrid unlocking (Team P proposes: yes). **R11.** For the sponsor (not counsel first): a built-in DPI-circumvention transport (RTF-0005) — the Team P lead recommends leaving it out.

Item-by-item register: `07_FEASIBILITY/Circumvention_Exclusions.md`.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- Arabic summary note, §1 rows, §4 hoster row, §10 rule row and new §12 (classification and counsel questions R7–R11) added; register `07_FEASIBILITY/Circumvention_Exclusions.md`. Resolves the Phase 7 / Phase 8 contradiction on captcha-solving services (F-05).
