# DRM Research Architecture — detection, classification and the authorized test laboratory

| Field | Value |
|---|---|
| Directive | §7.1–§7.5, §19.6, §20.3 item 34, §24 item 15 ("DRM detection is separate from authorized DRM testing") |
| Decision | D-105 (b) seven-class classification in R1b; D-105 (d) authorized DRM test laboratory R2–R4 ("Clear Key, self-generated content, vendor developer environments only; no key extraction, no circumvention"); Circumvention_Exclusions.md stays binding |
| Builds on | `Media_Acquisition_Specification.md` §8 (detect and refuse; four things kept apart), `Browser_Content_Detection_Architecture.md` SN-5, `07_FEASIBILITY/Circumvention_Exclusions.md` §3 (B-0428, B-0429 EXCLUDED) and §5 (B-0357 boundary), NFR-LEG-01, NFR-LEG-03, X-8, ADR-008, ADR-011 |
| Registries | `MASTER_DRM_REGISTRY.csv` (33 systems), `MASTER_ENCRYPTION_REGISTRY.csv` (25 schemes), `MASTER_BROWSER_RESOURCE_REGISTRY.csv` (EME row) |
| Date / status | 2026-11-19 — DRAFT, NOT INDEPENDENTLY VERIFIED. **Not legal advice.** Parts marked *implemented* have JVM tests in CI; everything else is design |

**ملخص عربي.** الوحدة جزءان منفصلان تماماً: (1) **الاكتشاف والتصنيف** داخل التطبيق: يقرأ إشارات الحماية (UUID أنظمة DRM، صناديق PSSH، ‏ContentProtection، ‏EXT-X-KEY، طلبات EME) ويضع كل مصدر في واحدة من سبع فئات، ثم يرفض تنزيل المحمي برسالة واضحة دون أي اتصال بخادم ترخيص؛ (2) **مختبر اختبار مصرّح** لا يدخل نسخة المنتج: محتوى نولّده نحن ونشفّره بمفاتيحنا (Clear Key) عبر Shaka Packager في CI، ومحاكي خادم ترخيص محلي، واختبارات تجديد وانتهاء وتوافق أجهزة؛ أما Widevine وPlayReady وFairPlay فلا تُختبر إلا عبر برامج المطوّرين الرسمية لدى المورّدين. لا استخراج مفاتيح ولا تجاوز لأي حماية تجارية.

## 1. Two separate parts

| Part | Where it runs | What it may do | What it must never do | State |
|---|---|---|---|---|
| A. Detection and classification | Product: `:discovery` ProtectionAssessor, `:browser` DrmClassification, `:streams-core` ProtectionClassifier | Read manifests, init segments and page signals; name the system from its ID; classify; refuse; explain | Call a CDM, send a licence request, accept a key for a DRM-signalled stream, strip or bypass protection | *implemented* (JVM-tested on `r1a-discovery` 92ad0de, `r1b-browser` 131d009, `r1b-streams` a92a856); not device-tested |
| B. Authorized test laboratory | CI jobs and a lab build flavour only (never the release APK) | Generate encrypted media from project-owned clips with project keys; serve Clear Key licences from a local simulator; test renewal, expiry, playback and device compatibility; validate metadata parsing against the packager's own output | Touch third-party content, keys or licence servers; ship keys; enable lab code in release builds | design (R4) |

The boundary between A and B is a build-flavour boundary: lab classes live in a `lab` source set that the release variant does not compile; a CI check fails the release build if any lab class or key file is present (proposed rule for R4).

## 2. Part A — signals, system identifiers and classification

### 2.1 Signals read (detection only)

| Where | Signal | Source of the identifier |
|---|---|---|
| DASH MPD | `ContentProtection@schemeIdUri` `urn:mpeg:dash:mp4protection:2011` (`value` cenc/cbcs) and `urn:uuid:<system-id>`; `cenc:pssh`, `cenc:default_KID` | Media3 `DashManifestParser` strings (SRC-01004); DASH-IF identifiers (SRC-01006) |
| HLS | `EXT-X-KEY` / `EXT-X-SESSION-KEY` `METHOD` = NONE, AES-128, SAMPLE-AES, SAMPLE-AES-CTR (also SAMPLE-AES-CENC in Media3); `KEYFORMAT` identity, `urn:uuid:edef8ba9-…` / `com.widevine`, `com.microsoft.playready`, `com.apple.streamingkeydelivery` [K] | Media3 `HlsPlaylistParser` (SRC-01004) |
| ISO BMFF | `pssh` (system ID + KIDs), `tenc` (default KID, pattern), `schm` scheme type (cenc, cens, cbc1, cbcs), `sinf`, `encv`/`enca` sample entries | MP4RA sample entries `encv`, `enca` (SRC-01003) |
| Smooth / HDS | `ProtectionHeader SystemID`; F4M `drmAdditionalHeader` | MAS MF-8/MF-9 |
| Browser | `navigator.requestMediaKeySystemAccess` key system (com.widevine.alpha, com.microsoft.playready, org.w3.clearkey, com.apple.fps) | Shaka Player mapping (SRC-01005); BCD SN-5 |

### 2.2 System identifiers (from `MASTER_DRM_REGISTRY.csv`)

Widevine `edef8ba9-79d6-4ace-a3c8-27dcd51d21ed`, PlayReady `9a04f079-9840-4286-ab92-e65be0885f95` (Shaka also maps the byte-swapped `79f0049a-…`), FairPlay `94ce86fb-07ff-4f43-adb8-93d2fa968ca2`, Marlin `5e629af5-38da-4063-8977-97ffbd9902d4`, Adobe Primetime `f239e769-efa3-4850-9c16-a903c6932efb`, W3C Common PSSH `1077efec-c0b2-4d02-ace3-3c1e52e2fb4b`, Clear Key (DASH-IF) `e2719d58-a985-b3c9-781a-b030af78d30e` and 22 further DASH-IF registrations (ChinaDRM, Nagra, Verimatrix, Irdeto, …). Widevine, PlayReady, Clear Key and Common PSSH were read verbatim in Media3 `C.java` (class C); the rest come from the DASH-IF page through a summarising fetch (class D Low, D-090) and agree with `:discovery`'s `drm_systems.csv`, whose `RegistryConsistencyTest.drmSystemIdsAreTheVerifiedDashIfValues` passes. **Conflict recorded:** `3d5e6d35-9b9a-41e8-b843-dd3c6e72c42c` is "ChinaDRM" on the DASH-IF page and `com.huawei.wiseplay` in Shaka Player (Research_Standards §1 rule 7; open).

### 2.3 Seven classes (Directive §7.5, D-105 (b))

| Class | Trigger | Product behaviour |
|---|---|---|
| Unencrypted | no key tag, no protection box, METHOD=NONE | normal acquisition |
| Encrypted with authorized key access | HLS METHOD=AES-128 with KEYFORMAT identity (or none) and no DRM signal anywhere in the master/variants | B-0357 boundary: key fetched from the playlist's own key URI in the same authorised session; still referred to counsel (FR-149); *implemented in `:streams-core`* (`clearKeyAes128DecryptsWithKeyFromPlaylistKeyUri`) |
| DRM protected | any system ID of a commercial DRM, SAMPLE-AES*, EME request | refuse with an explanation (NFR-LEG-01); never offered (`protectedItemsAreNeverHandedOver`) |
| Requires license | protection present and a licence URL/key system advertised | as DRM protected; the licence URL is recorded as text, never contacted |
| Authentication required | 401/403/407, login-gated media, session cookies needed | ask the user to sign in; cookies cross processes only per origin with consent |
| Unsupported encryption | an encryption the product cannot handle legitimately (e.g. PIFF, WebM encryption, unknown METHOD) | refuse; diagnostic names the scheme |
| Unknown protection mechanism | encrypted-looking data with no recognised signal | Unknown; diagnostic report (§2.2) |

Kept apart at all times (Research_Standards §8; Directive §7.5 last rule): an encrypted connection (TLS), an authenticated resource, an encrypted file whose key the service gives the session, and DRM-protected content.

## 3. Part B — authorized test laboratory (R4)

| Directive §7.4 item | Lab design | Test case |
|---|---|---|
| Self-generated encrypted media | Project-owned clips (generated test patterns or CC0 material) packaged by Shaka Packager (BSD-3-Clause, LICENSE read — SRC for shaka-packager) in CI into CENC `cenc` and `cbcs` DASH/HLS with Clear Key; Bento4 is excluded from the closed tooling (GPL-2.0 or commercial, LICENSE read) | TC-01187 (§19.3 authorized encrypted test streams) |
| Clear Key testing | Lab build player (Media3 ExoPlayer: ClearKey API 21+, `cenc` only per EXO page, SRC-01008) plays lab streams through the simulator | TC-01214 |
| Test licence server / licence-server simulator | Local JVM server (MockWebServer, Apache-2.0) answering W3C Clear Key JSON requests (`kids` → `keys`) only for KIDs the CI job generated; refuses unknown KIDs, malformed bodies | TC-01215 |
| Test key generation for owned content | Keys generated per CI run inside the job, held in job memory or the CI secret store, never written to the repository or the APK | TC-01214 |
| Licence acquisition simulation, renewal, expiry | Simulator issues licences with short validity and renewal; lab player must stop with an expiry diagnostic when renewal is refused | TC-01216 |
| Playback and device compatibility testing | Emulators API 30/34/35 (D-100); `MediaDrm` scheme queries (`cenc`/`cbcs`) recorded per device; no Widevine key requests | TC-01217 |
| Error diagnostics, metadata validation | Parsers of Part A run on lab content and must reproduce the packager's PSSH/KID/scheme exactly | TC-01213 |
| Widevine, PlayReady, FairPlay | Only through the vendors' legitimate developer and test programmes; requires agreements the project does not have → backlog "Unscheduled", §23 answers in `UNSUPPORTED_CAPABILITIES_REPORT.md` | TC-01212 covers detection only |

Proposed rows: S-0133 (DRM laboratory), S-0134 (vendor test environments), S-0129…S-0132 (seven classes, system IDs, encryption schemes, metadata report). `MASTER_DRM_TEST_REPORT.xlsx` is not produced: no lab run exists.

## 4. What is excluded, permanently

Key-supplied CENC decryption (B-0428), CDM key extraction, licence-server spoofing and RTMPE (B-0429), user-supplied keys for DRM-signalled streams (B-0358 held, FR-149 refusal rule), any decryption of commercial DRM, recording of third-party EME/WebRTC sessions. The lab may not be used to test content the project does not own. These rows stay in the backlog with their §23 answers (Directive §23: nothing disappears because it is difficult).
