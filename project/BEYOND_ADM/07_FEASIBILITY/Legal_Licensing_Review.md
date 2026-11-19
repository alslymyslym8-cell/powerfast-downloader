# Legal and Licensing Review — Download Module (fast track, Wave 1)

| Field | Content |
|---|---|
| Phase | 7 — Technical, legal and financial feasibility (security part DEFERRED) |
| Owner role | Team P (Deliverables_Map: "Legal and licensing review", Team P, Phase 7) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed. Not legal advice |
| Decisions treated as decided | D-076 (licence strategy (b): closed core with permissive libraries + separately distributed GPL Extractor Pack over IPC, subject to a lawyer; WebView; Android-first pure Kotlin/JVM core; minSdk 26 / targetSdk 36); D-077 (no Google developer registration); D-078 |
| Inputs used | `research/board_B_review.md` §5 (verified licence table, licence files read 2026-11-18) = **BB**; `research/board_C_review.md` §2.3, §4, §7 = **BC**; `research/team7_platform_tech.md` §5 = **T7**; `research/team5_protocols.md` §6–7 = **T5**; `research/team6_media_capture.md` §4, §6 = **T6**; `out/build_plan.md` §2.1, §3.12, §4, §8.3 = **BP**; ADR-009, ADR-010, ADR-011, ADR-018; NFR-COMP-08; https://www.gnu.org/licenses/gpl-faq.html (fetched 2026-11-18, aggregation answer only) |
| Limits | Licences are as BB/BC read them from licence files; nothing was re-read this session except the GNU GPL FAQ. Tags: **[V]** read from a primary source by a Board or this team; **[K]** known, not re-read; **UNVERIFIED**; **NOT INVESTIGATED**. "Usable" means "no licence obstacle found for a closed binary", not legal clearance. Business-model compatibility is not assessed (payment and business models OUT OF CURRENT SCOPE) |

## ملخص عربي

راجعنا ترخيص كل مكوّن في خطة البناء. النواة المغلقة ممكنة قانونياً من ناحية التراخيص: محرك HTTP (OkHttp) و torrent (libtorrent + jlibtorrent) و Media3 و Cronet كلها متساهلة (Apache أو BSD أو MIT) ومُتحقَّق منها من ملفات الترخيص. FFmpeg ممكن فقط ببناء LGPL خاص مربوط ديناميكياً، مع قائمة التزامات كاملة وخطر براءات codecs. المكوّنات GPL (youtubedl-android وبناء FFmpeg المرفق به و NewPipe Extractor و aria2) لا تدخل النواة، وتبقى في «Extractor Pack» منفصل كما قرر الراعي (D-076). هذه الاستراتيجية تكلّف: حزمتين ومفتاحي توقيع، نشر المصدر الكامل مع كل إصدار للـ pack، رأي محامٍ مكتوب، وخطوة تثبيت إضافية للمستخدم. وجدنا نقطة يجب أن يراها المحامي: النواة تتحقق من شهادة توقيع الـ pack قبل الربط (ADR-009 البند 5)، وهذا قد يضعف حجة «برنامجان منفصلان» ويتعارض مع وعد «أي طرف ثالث يستطيع تنفيذ الواجهة». البديل الجاهز إن رفض المحامي الفصل: pack متساهل بالكامل (مصدر yt-dlp + Chaquopy + QuickJS-NG)، ونجاحه تقنياً ينتظر Spike S4. هذه الوثيقة ليست مشورة قانونية.

## 1. Bottom line

1. **A closed core is feasible on licence grounds** for every component the core needs: HTTP (OkHttp, Apache-2.0), HTTP/3 (Cronet, BSD-3-Clause), torrent (libtorrent BSD-3-Clause + jlibtorrent or libtorrent4j MIT), media (Media3 Apache-2.0), archives (libarchive-android Apache-2.0), protocols (sshj, smbj, sardine-android Apache-2.0), ad block engine (adblock-rust MPL-2.0). All [V] in BB §5 or BC §2.3.
2. **FFmpeg is usable only as our own LGPL build**, dynamically linked, with the full FFmpeg compliance checklist (BC V48) and an open codec-patent question. The FFmpeg inside youtubedl-android is a GPL-3.0 build and cannot be used in the core (BB §3 item 21).
3. **GPL components are confined to the Extractor Pack** (youtubedl-android GPL-3.0; optional aria2 bridge GPL-2.0-or-later). Whether a separate APK over a public IPC contract keeps the core outside the GPL is **for counsel** (BC V51, D1; ADR-009). The GNU FAQ says pipes, sockets and command-line arguments are normally used between separate programs, but exchanging complex internal data structures could make two parts one combined program (gpl-faq.html, fetched 2026-11-18). Our contract passes URLs, headers, cookies and a JSON variant list; where that falls is a legal judgement.
4. **One design detail needs counsel before S12**: the core verifies the pack's signing certificate before binding (ADR-009 Decision item 5). See §5, question L2.
5. **Nine licence facts remain open** (§4). None blocks R1 if the R1 scope avoids them.

## 2. Licence of every component in the plan

Columns: **Licence** as found; **Basis** (who read what); **Where used** (core, pack, optional, alternative); **Closed-core verdict**. Components are those in BP §4 and ADR-002, -007, -008, -009, -010, -011, -012, -014, -018, -019.

### 2.1 Core runtime and platform libraries

| Component | Licence | Basis | Where used | Closed-core verdict |
|---|---|---|---|---|
| Kotlin, kotlinx.coroutines | Apache-2.0 | [K] (BP §4 marks UNVERIFIED) | Core | Usable; confirm from LICENSE at dependency intake |
| Jetpack Compose, Material 3, AndroidX (Room, DataStore, WorkManager, Lifecycle) | Apache-2.0 | [K] (BP §4 UNVERIFIED) | Core | Usable; confirm at intake |
| SQLite | Public domain | [K] | Core | Usable |
| Koin | Apache-2.0 | [K] | Core (`app`) | Usable; confirm |
| Android System WebView | Part of the OS; not shipped | BP §2.4; D-076 | Core (`browser`) | No distribution by us; no licence duty |
| GeckoView | MPL-2.0 | UNVERIFIED (BC V50: page names no licence) | Not planned (D-076 chose WebView) | Not needed now |

### 2.2 Networking and transfer

| Component | Licence | Basis | Where used | Closed-core verdict |
|---|---|---|---|---|
| OkHttp 5.x (5.5.1 latest seen) | Apache-2.0 | [V] BB §5, BC V39 | Core (`protocol-http`, ADR-002) | Usable |
| Cronet | BSD-3-Clause (The Chromium Authors) | [V] BC V40 | Optional `protocol-h3` | Usable; attribution |
| `cronet-transport-for-okhttp` | Apache-2.0 | [V] T7 §3.1 | Not planned (bridge drops OkHttp features) | Usable if ever used |
| Apache Commons Net (FTP/FTPS) | Apache-2.0 | UNVERIFIED (BP §4: per Team 5, not re-read) | Core (R3) | Confirm before R3 |
| sshj (SFTP/SCP) | Apache-2.0 | [V] BB §2.2 #14 | Core (R3) | Usable; versions ≤ 0.37.0 affected by Terrapin (T5) |
| smbj | Apache-2.0 | [V] from a licence header only (BB §5) | Core (R3) | Usable; confirm in published POM |
| jcifs-ng | LGPL-2.1 | [V] BB §5 | Alternative to smbj | LGPL duties if chosen |
| sardine-android (WebDAV) | Apache-2.0 | [V] BB §5 | Core (R3) | Usable |
| curl / libcurl | curl licence (MIT-style) | [V] BB §5 | Alternative transport | Usable |
| aria2 | GPL-2.0-or-later + OpenSSL exception | [V] BB §2.1 #4, §5 | Optional T3 bridge only (BP §3.12) | **Not linkable**; separate-process use needs counsel |
| AppAuth-Android (OAuth) | Apache-2.0 | [V] BB §5 | Core (R4 cloud) | Usable |

### 2.3 Torrent and other P2P

| Component | Licence | Basis | Where used | Closed-core verdict |
|---|---|---|---|---|
| libtorrent (arvidn) | BSD-3-Clause; bundled parts under Boost licence and others | [V] BB §5, BC V42 | Core (`torrent`, ADR-007) | Usable; list bundled components' notices |
| jlibtorrent (FrostWire) | MIT; natives built for API 26+; states 16 KB compatibility | [V] BB §5 | Core, first choice (BP §4) | Usable |
| libtorrent4j | MIT | [V] BB §5 | Core, alternative | Usable |
| Boost (inside libtorrent) | BSL-1.0 | [K] T7 §5.2 | Core (transitive) | Usable; include notice |
| OpenSSL (inside native builds) | Apache-2.0 (3.x) | [K] T7 §5.2 | Core (transitive) | Usable; include notice |
| jed2k (ed2k) | **Ambiguous**: file says Apache-2.0, then prints BSD-style conditions | [V] BB §5 | Optional (R4) | Permissive either way; counsel to confirm (L9) |
| tor-android | BSD-3-Clause wrapper; file lists Tor's and others' licences | [V] BB §5 | Optional (R4) | Usable; read component licences |
| i2pd-android | BSD-3-Clause | [V] BB §5 | Optional (R4) | Usable |
| TDLib | BSL-1.0 | [V] BB §5 | Optional (R4) | Usable; Telegram API terms apply separately |
| LibreTorrent, qBittorrent, Transmission, Deluge, BiglyBT | GPL family | [V] BB §5 | Reference only | Do not copy code |

### 2.4 Media, browser capture and post-processing

| Component | Licence | Basis | Where used | Closed-core verdict |
|---|---|---|---|---|
| Media3 (ExoPlayer, Transformer, Muxer) | Apache-2.0 | [V] BB §2.3 #25 (BC V49 could not fetch) | Core (`media`, ADR-011) | Usable |
| FFmpeg upstream | LGPL-2.1-or-later by default; GPL when GPL parts are enabled | [V] BB §5; BC V48 (ffmpeg.org/legal.html) | Optional core module (`:media` process) as **own LGPL build** | Usable only with the LGPL checklist (§3.2) |
| FFmpeg inside youtubedl-android | GPL-3.0 build (x264, x265, GPL and version-3 options) | [V] BB §3 item 21, §5 | Pack only, if Option B of ADR-010 is used | **Not usable in core** |
| ffmpeg-kit (retired) | LGPL-3.0; GPL-3.0 for `-gpl` packages | [V] BB §5 | Not adopted | Do not adopt |
| FFmpegKitNext | UNVERIFIED | BP §4 | Not adopted | Licence unknown |
| adblock-rust | MPL-2.0 | [V] BB §5 | Core (`browser`, R2, ADR-018) | Usable; file-level copyleft: publish modified MPL files |
| AdblockAndroid | LGPL-2.1 | [V] BB §5 | Alternative | LGPL duties |
| Default hosts lists and filter lists (ad block, R1) | **NOT INVESTIGATED** | — | Core data (ADR-018 item 1) | Licence of each bundled list must be read before R1 (L6) |
| libarchive-android | Apache-2.0 | [V] BB §5 | Core (`pipeline`) | Usable |
| 7-Zip-JBinding-4Android | LGPL-2.1; unRAR terms UNVERIFIED | [V] BB §5 | Alternative | LGPL duties; unRAR licence forbids building a RAR compressor [K] |
| QuickJS-NG | MIT | [V] BB §5 | Core `:sandbox` (ADR-012) and pack | Usable |
| ZXing (QR) | Apache-2.0 | [V] BB §5 | Core | Usable |
| PGPainless | Apache-2.0 | [V] BB §5 | Core | Usable |
| LocalSend protocol | Apache-2.0 | [V] BB §5 | Core (R5) | Usable |
| MEGA SDK | BSD-2-Clause (needs Android 9) | [V] BB §5 | Optional (R4) | Usable |
| Dropbox Java SDK; rclone/librclone | MIT | [V] BB §5 | Optional (R4) | Usable |
| pCloud Java SDK | Apache-2.0 | [V] BB §5 | Optional (R4) | Usable |
| SQLCipher community | BSD-style | UNVERIFIED (BP §4) | Optional (vault) | Confirm |
| ACRA (crash reports, ADR-014) | Apache-2.0 | UNVERIFIED (T7 §6.1 [K]) | Core, opt-in | Confirm |
| Arabic UI font (S9 decides which) | **NOT INVESTIGATED** | — | Core asset | Read the font licence before shipping (L7) |

### 2.5 Extractor Pack (separate APK, ADR-009, ADR-010)

| Component | Licence | Basis | Role | Note |
|---|---|---|---|---|
| yt-dlp (source and wheel) | Unlicense | [V] BB §5, BC V46 | Extraction | PyInstaller binaries are GPLv3+ combined works; do not use them |
| yt-dlp-ejs | Unlicense, bundling MIT/ISC parts (per yt-dlp README) | [V] BB §5 | YouTube JS challenge | **Not shipped** (challenge solver = access-control circumvention, B-0278 EXCLUDED 2026-11-18); licence recorded for the record only |
| Chaquopy | MIT | [V] BB §5 | ADR-010 Option A (target) Python host | Makes a fully permissive pack possible |
| youtubedl-android | GPL-3.0 | [V] BB §5 | ADR-010 Option B (fallback) Python host | Makes the pack GPL-3.0 |
| CPython 3.11+ runtime | PSF licence | [K] — not read in any input | Needed by either host | Confirm at intake |
| Deno | MIT | [V] BB §5 | Optional pack add-on | Usable |
| NewPipe Extractor | GPL-3.0-or-later | [V] BB §5, BC V47 | Not planned | Five services only |
| gallery-dl | GPL-2.0 text | [V] BB §5 | Not planned (R4 candidate in pack only) | GPL-2.0 vs GPL-3.0 combination question if both enter the pack (L10) |

**Observation.** Under ADR-010 the target pack host is Chaquopy (MIT). If S4 confirms Chaquopy works, the pack contains **no GPL component at all**, and the GPL separation question (L1–L3) becomes moot for extraction. It matters only if the fallback (youtubedl-android) is used or if GPL tools (gallery-dl, aria2) are added to the pack.

## 3. Obligations

Licence obligations below are from the licence families as the Boards read them; where a duty comes from general knowledge of the licence text it is tagged [K].

### 3.1 Every closed-core release

| Licence family | Duty | Basis |
|---|---|---|
| Apache-2.0 | Ship licence text and any NOTICE file content; mark modified files | [K] licence text |
| MIT, BSD-2/3, curl, BSL-1.0 | Keep copyright notice and licence text in the distribution | [K] licence text |
| MPL-2.0 (adblock-rust) | Publish source of any modified MPL file; keep notices | [V] BB §5 ("file-level copyleft") |
| LGPL (FFmpeg own build; jcifs-ng or 7-Zip-JBinding if chosen) | See §3.2 | [V] BC V48 |
| All | OSS notices screen and SBOM generated in CI; build fails on any GPL/AGPL dependency in a closed module (NFR-COMP-08; BP §8.3 item 8) | BP §4, §8.3 |
| Reserved names | Do not use the names Seal or YTDLnis; do not copy their code into the core | [V] BB §2.3 #24 |

### 3.2 FFmpeg LGPL checklist (BC V48, from ffmpeg.org/legal.html)

1. Build without `--enable-gpl` and without `--enable-nonfree`; no libx264, no x265.
2. Link dynamically (shared libraries), so the user can replace the library.
3. Distribute the exact FFmpeg source used, and the configure line.
4. Credit FFmpeg in the About box and in the licence terms.
5. The EULA must not forbid reverse engineering.
6. Codec patents: the FFmpeg page warns of patent claims against commercial products. Mitigation in the plan: hardware codecs via Media3 first, remux without re-encoding (BP §8.3 item 6). Legal status: counsel (L4).

### 3.3 Extractor Pack releases (if the pack is GPL-3.0)

1. Publish the complete corresponding source of every pack release, on the same page as the APK (BP §8.3 item 4).
2. Ship the GPL-3.0 text and an in-app source pointer inside the pack.
3. No core code inside the pack and no pack code inside the core (ADR-009 item 2; DR8).
4. GPLv3 "Installation Information" for User Products [K — licence text could not be fetched this session]: whether the pack, signed by us and accepted by the core only with our certificate, meets this requirement is question L2.

## 4. Open licence facts

| # | Item | Status | Needed before |
|---|---|---|---|
| O1 | Kotlin, Compose, AndroidX, Koin, coroutines licences | [K], not read | R0 dependency intake |
| O2 | Apache Commons Net licence | UNVERIFIED | R3 |
| O3 | smbj licence in the published POM | Header only | R3 |
| O4 | ACRA, SQLCipher licences | UNVERIFIED | R1 (ACRA), later (SQLCipher) |
| O5 | CPython licence and the licences of Chaquopy's bundled native parts | NOT INVESTIGATED | S4 / R4 |
| O6 | Bundled ad-block hosts and filter lists | NOT INVESTIGATED | R1 (ADR-018 R1 ships a default list) |
| O7 | Arabic font chosen in S9 | NOT INVESTIGATED | R1 |
| O8 | jed2k (Apache-2.0 vs BSD-style text); uGet, jaudiotagger, SponsorBlock data | Ambiguous / not verified (BB §5) | R4 |
| O9 | unRAR licence terms | UNVERIFIED | Only if 7-Zip-JBinding is chosen |

## 5. The chosen strategy (b) and what it costs

D-076 (a) adopted strategy (b): closed core with permissive libraries, plus an optional, separately distributed GPL Extractor Pack over IPC, subject to a lawyer's review.

| Cost item | What it means | Source |
|---|---|---|
| Two packages | Two package names to freeze, two APKs to build, test and release | ADR-009 Consequences; BP §9.1 |
| Two signing keys | Core key and pack key, each with custody and backup (Distribution_Options §6) | BP §9.1 |
| Source publication | Full pack source with every pack release, for as long as the pack is offered | BP §8.3 item 4 |
| Public, versioned IPC contract | Documented, maintained across versions; version negotiation (API_Specifications §3) | ADR-009 items 1, 8 |
| Lawyer | Written opinion on separation before the pack is written (S12) | BP §6 S12; ADR-009 |
| User friction | Extra install step; pack offered from a separate page | ADR-009 item 6 |
| Latency | IPC round trip in "paste link → formats" | ADR-009 Consequences |
| Distribution limits | Under D-077 the pack, like the core, cannot use Google Play or participating stores (Distribution_Options §3); F-Droid main repo for the pack is open (RS-Q4) | Distribution_Options |
| Fallback ready | If counsel rejects separation: permissive pack (yt-dlp source + Chaquopy + QuickJS-NG + own LGPL FFmpeg), contract unchanged | ADR-009 Risks; ADR-010 |
| Engineering effort | No separate estimate exists; the pack is inside R4 (18–24 weeks solo + AI, 10–14 weeks team of four, ±30%, for all of R4) | Development_Roadmap §5.2 |

What strategy (b) buys: the core stays proprietary (keeps commercial options open while the business model is out of scope); site-specific extraction is kept out of the core (legal-exposure reasoning, Legal_Restrictions_Report §3); the base APK can stay small (BC X16).

### 5.1 Tension found in the current design

| # | Tension | Why it matters | Proposed handling |
|---|---|---|---|
| T-1 | ADR-009 item 5: the core binds only to a pack carrying our expected certificate, and the pack checks the caller's certificate | (a) "Any third party may implement the contract" (ADR-009 item 1) is then false in practice for cookie-bearing calls. (b) A pack rebuilt by a user from the published source cannot serve the core. Counsel must say whether this weakens the "two separate programs" argument or raises a GPLv3 installation-information issue [K]. (c) F-Droid re-signs most apps with its own key (T7 §4.1), so an F-Droid-built pack would be refused (RS-Q4) | Put to counsel as L2 before S12. Engineering alternative to evaluate if counsel objects: user-confirmed binding to any pack, with cookies passed only after explicit per-pack consent |
| T-2 | ADR-009 Context repeats "every serious Android media downloader wraps it through youtubedl-android" | BB §3 item 23 flagged this as conflicting with YTDLnis 1.9 shipping its own packages | Reword in ADR-009 (proposed change, Phase_7_Signoff §5) |

## 6. Questions for the lawyer (in priority order)

| # | Question | Blocks |
|---|---|---|
| L1 | Is a closed core that talks to a separately installed GPL-3.0 pack through a public, versioned IPC contract (URL in; JSON list of variants, headers and metadata out; cookies passed per site with consent) a separate program, or a combined work? Does passing cookies and headers change the answer? | S12; writing the pack (R4) |
| L2 | Does the core's certificate check on the pack (ADR-009 item 5) weaken L1's answer or conflict with GPLv3's installation-information terms? Is user-confirmed binding to any pack preferable? | S12 |
| L3 | If the core offers, downloads or installs the pack for the user (rather than the user fetching it from a separate page), does the analysis change? (BC D1 option (c) raises the same point.) | Pack onboarding design |
| L4 | FFmpeg own LGPL build: is the §3.2 checklist sufficient; what codec-patent exposure exists for H.264/HEVC/AAC decoding and remux-only use, and in which countries? | Optional media module (R1–R2) |
| L5 | Should site-specific extraction ship at all, and with geo-aware defaults (Germany)? (Legal_Restrictions_Report §3) | R4 |
| L6 | Licences of the default ad-block hosts/filter lists to be bundled | R1 |
| L7 | Licence of the Arabic font chosen in S9 | R1 |
| L8 | Encryption export: classification of a closed binary containing TLS, hosted on US services (GitHub). Board member recollection, UNVERIFIED: public open-source encryption has a notification-based exemption; closed binaries are treated differently (BC M14) | R1 public release |
| L9 | jed2k licence text (Apache-2.0 or BSD-style) | R4 ed2k |
| L10 | If gallery-dl (GPL-2.0) and youtubedl-android (GPL-3.0) both enter the pack, is the combination compatible? (gallery-dl's "or later" status not read, BB §5) | R4 |
| L11 | Terms of use, DRM policy and privacy-policy text review; EULA wording compatible with LGPL (no reverse-engineering ban) | R1 |
| L12 | Product name: trademark clearance | NOT INVESTIGATED; before public beta |

## 7. Registry note

Research_Standards §13 asks for licence rows in `PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv` with source IDs. This review did not write registry rows (live registries are not edited by phase teams); §2 is the input for a `_staging` file when the registry owner requests it.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- yt-dlp-ejs row marked not shipped; register `07_FEASIBILITY/Circumvention_Exclusions.md`.
