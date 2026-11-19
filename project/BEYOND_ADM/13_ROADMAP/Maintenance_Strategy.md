# Maintenance Strategy — Download Module (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | 10 Development and Testing Roadmap (fast track D-075, download module only) |
| Owner role | RD (Deliverables_Map.md, "Maintenance strategy") |
| Date | 2026-11-18 |
| Status | DRAFT — correction round 3 (Chief Architect with RD, 2026-11-18): D-077 (no registration) and D-078 applied; ADR-011/ADR-007 maintenance load noted (RT-OBJ-014); see Correction log — correction round 3. Before that: revised after re-review (correction round 2), RD, 2026-11-18 (findings N-2, N-8, N-9 of `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md`; changes listed in Development_Roadmap.md, Correction log). Fast track D-075, not yet reviewed. NOT INDEPENDENTLY VERIFIED (Research_Standards §15). **Entry condition not met:** Phase 9 is not accepted and D-075 was approved by sponsor ruling D-078. Nothing here is sponsor-approved |
| Inputs used | `/home/claude/out/build_plan.md` (BP) §2.4, §2.6, §3.12, §5.8, §9.1, §9.4–§9.6, §10, §12 F; `/home/claude/research/team7_platform_tech.md` §1.1, §4.1, §6.1, §6.3 ([V]/[K]/[U] tags kept); ADR-005, ADR-007, ADR-009, ADR-010, ADR-011, ADR-012, ADR-014, ADR-015; System_Architecture §9.7 (items removed because dedicated security work is excluded); `PROJECT_CONTROL/Overnight_Open_Decisions.md` OD-4 (approved by sponsor ruling D-078); `Database_Design.md` §6; `Performance_Engineering_Plan.md` §9; `Non_Functional_Requirements.md` (NFR-COMP, NFR-L10N, NFR-PRIV); `Quality_Acceptance_Standards.md` §3; Research_Standards §13, §25; Decision_Log D-063, D-076; companion files Release_Strategy.md, Development_Roadmap.md, `../12_TESTING/Testing_QA_Plan.md` |
| Not available | Phase 2 Website_Platform_Compatibility_Matrix rows (header only), so the reference-site list for extractor monitoring does not exist yet; Phase 7 feasibility (cost of the maintenance load); TECHNOLOGY_REGISTRY licence and maintenance rows for the chosen libraries (live registry holds only its header plus seed rows) |
| Limits | Cadences marked [estimate] are the build plan's estimates; no effort or cost figure is given because none is sourced. Security maintenance means following maintainers' published advisories and supported versions (D-063); dedicated security research is DEFERRED (§25) |

## ملخص عربي

الصيانة أربعة مسارات. (1) توافق المواقع والـ extractors: اختبار آلي يومي على مواقع مرجعية، وتحديث yt-dlp داخل الـ Extractor Pack خلال 72 ساعة من إصدار مستقر بعد اختبار آلي ومع إمكانية التراجع، وقواعد T1 أسبوعياً بملف يُجلب عبر TLS ويُتحقق من بصمته (hash)، دون توقيع إضافي لأن العمل الأمني المتخصص مستبعد؛ وقائمة المواقع المرجعية تنتظر مصفوفة التوافق من المرحلة 2. (2) منصة Android: رفع targetSdk سنوياً لأن Play Protect يحذّر إذا تأخر التطبيق أكثر من مستويين عن الجهاز، ومراجعة معاينات Android كل ربع سنة، وخطة الانتقال إلى target 37 (إذن الشبكة المحلية، الشفافية في الشهادات، مكتبات أصلية للقراءة فقط). (3) المكتبات: libtorrent و FFmpeg و Cronet كل ربع سنة أو فوراً عند ثغرة منشورة، و OkHttp و Media3 و Compose مع كل إصدار مستقر بعد اختبار الانحدار، وفحص التراخيص و 16 KB في كل دمج. (4) الدعم: مساعدة عربية تعمل دون إنترنت، وبريد دعم، وقناة مجتمع عربية، وحزمة تشخيص يراها المستخدم قبل إرسالها، وتقارير أعطال اختيارية بلا تتبع. لا نعطي أرقام جهد أو كلفة لأنه لا مصدر لها.

## 1. Maintenance tracks at a glance

| Track | Cadence | Trigger for an unscheduled release | Owner role | Source |
|---|---|---|---|---|
| Extractor and site compatibility | Daily automated run; yt-dlp within 72 h of a stable upstream release [estimate] | Reference-site failure; upstream fix | Media engineer | BP §5.8, §9.6; ADR-010 |
| T1 rules (sniffing, site profiles, filters, tracker lists) | Weekly or as needed [estimate] | Site change breaking capture | Media / browser engineer | BP §9.6; §3.12 |
| Android platform | Quarterly watch; targetSdk raised yearly | New Android behaviour change; Play Protect warning | Platform engineer | BP §5.8, §2.6, §9.6 |
| Native libraries (libtorrent, FFmpeg, Cronet) | Quarterly [estimate] | Published vulnerability (CVE) | Engine engineer | BP §9.6 |
| JVM/Android libraries (OkHttp, Media3, Compose) | With each stable release, after regression tests [estimate] | Published vulnerability; Android requirement | Android engineers | BP §9.6 |
| Licence and dependency review | Every merge (scan); weekly review [estimate] | GPL/AGPL detected in the core | Release engineer | BP §5.8; DR7; NFR-COMP-08 |
| Quality | Monthly soak per manufacturer; per-release gates | Field regression | QA | BP §5.8; Testing_QA_Plan §6.2 |
| Localisation | Every release | — | Arabic reviewer | BP §5.8; NFR-L10N-03 |
| Keys and infrastructure | Key recovery test every 6 months; mirror checks | Key or account incident | Release manager | BP §9.1, §9.4 |
| Legal | Monthly complaint log and wording review | Complaint or notice | Product manager with counsel | BP §5.8 |
| Support | Continuous | — | Support operator | BP §9.4 |

## 2. Extractor and site-compatibility maintenance

### 2.1 Why it is the heaviest track

Extractors break often: BP §10 risk 10 rates "extractors break weekly; the YouTube race (JS, PO token)" as high likelihood, medium impact. The product does not enter that race: JavaScript challenge solving and PO tokens are excluded as access-control circumvention (circumvention correction 2026-11-18, ADR-010), so an extractor that needs them is reported as "not supported" rather than patched. The architecture isolates this churn: site-specific extraction lives only in the separately distributed Extractor Pack APK (ADR-009); the core keeps only generic HLS/DASH/progressive sniffing (ADR-009 rule 3), so a broken extractor never breaks the core download engine.

### 2.2 What is maintained and how

| Item | Maintenance rule | Source |
|---|---|---|
| yt-dlp (Python source in the pack) | Follow upstream releases; run the automated reference-site suite; publish within 72 h of a stable upstream release [estimate]; fetched over TLS and checked by hash against the update manifest (NFR-SAF-02, NFR-SAF-05); versions only move forward; stored read-only (platform rule AD9); previous version kept for rollback | ADR-010 decision; ADR-009 rule 7; BP §3.12 R4 |
| Pack runtime (Python, QuickJS-NG, optional FFmpeg) | New pack APK release monthly or on a published upstream fix [estimate]; native code never updated outside an installed APK (platform rule AD9) | BP §3.12 R1; §9.6; ADR-010 |
| JS challenge runtime | None: no JavaScript challenge solver, no Deno and no JS runtime wired to yt-dlp for challenge solving is shipped or planned; an extractor that needs one returns "not supported" (Board ruling D-091 (2): the challenge-solving part of S-0016 is class (a), excluded; D-082 (2), D-089). History: until 2026-11-19 this row planned "QuickJS-NG by default; Deno only as an optional add-on if S4 shows solve time above the threshold" — removed by PM-1 (IR-08 IR8-02) | ADR-010 Decision (refusal rule); Decision_Log D-091 (2) |
| T1 declarative rules | Fetched over TLS, checked by hash, versions only move forward, stored read-only; weekly or as needed [estimate] | ADR-012 (T1 row); BP §3.12 R3 |
| T2 plug-ins (R4) | Added by the user; authors' cadence; basic isolation in `:sandbox` for stability (ADR-012). No signed plug-in repository (removed, System_Architecture §9.7 item 4; OD-2 approved by sponsor ruling D-078) | ADR-012 |
| Generic capture in the built-in browser | Android System WebView updates itself through the system (BP §2.4), so capture behaviour can change without our release: re-run the S5 page set (PS-24) on each new stable WebView, at least monthly [RD proposal, no source for a cadence] | BP §2.4; PS-24 |
| DRM refusal | The S5 DRM reference pages stay in the daily suite; any DRM page not refused is a release blocker (NFR-LEG-01) | NFR-LEG-01; Quality_Acceptance_Standards §1 |
| User message when an extractor breaks | "Update the engine and retry" path in the error explainer | BP §10 risk 10 |
| IPC contract | Versioned; the core keeps the previous contract version for at least one pack release cycle [estimate] | API_Specifications §3.5 |
| ADM/1DM intent API compatibility | Fixture calls stay in CI; new ADM versions re-read when the sponsor supplies them | NFR-COMP-07; API_Specifications §4.3 |

### 2.3 Reference-site list

The daily suite needs a reference-site list with delivery mechanism, authentication model and what each service's terms permit. That is the Website and Platform Compatibility Matrix (UA-1), which has a header only because Phase 2 was stopped (Dependency_Map ON-2). Until it exists, the list is the 10 S4 reference sites and the 30 + 10 S5 pages to be agreed with the sponsor (DEVICE_SPIKE_REQUESTS S4, S5). The matrix records what services permit; it never records ways around access controls (Research_Standards §8).

### 2.4 Legal side of site maintenance

| Rule | Source |
|---|---|
| No service names or logos in the app name or marketing | PRD §6; BP §1.4 |
| Complaint log reviewed monthly; copyright complaint address published | BP §5.8, §12 F |
| Track legal developments named in the build plan (Yout v. RIAA) | BP §5.8 |
| SponsorBlock data use waits for its licence to be settled [U in BP] | BP §5.6 |

## 3. Android platform maintenance

### 3.1 Yearly target-SDK update

| Fact or rule | Effect | Source |
|---|---|---|
| Play Protect warns when an app's targetSdk is more than two levels below the device's level | Raising targetSdk every year is mandatory in practice, even off Play | BP §2.6 |
| Minimum targetSdk needed to install: 23 on Android 14; 24 on Android 15, 16 and 17 | Our 36 is far above; the floor rises over time | team7 §1.1 [V] (bayton.org matrix, fetched 2026-11-18) |
| We ship at targetSdk 36 first; target 37 after a compatibility pass | Keeps the large-screen opt-out and avoids target-37 changes at launch | D-076 (a); BP §2.6; team7 §1.3 item 7 |
| Target 37 changes to plan for: `ACCESS_LOCAL_NETWORK` mandatory for LAN access (NAS, local servers, casting, our local RPC); Certificate Transparency on by default; dynamically loaded native libraries must be read-only; orientation and resizability locks ignored on screens ≥ 600 dp; Keystore capped at 50,000 keys per app | Affects `remote` (ADR-013), `protocol-*`, the Extractor Pack, large-screen layouts, the credential vault | team7 §1.1, §6.1 [V] (developer.android.com Android 17 behaviour changes) |
| targetSdk 36 consequences already in force: edge-to-edge opt-out removed; predictive back on by default; `elegantTextHeight` ignored (Arabic line height, S9) | Covered by S9 and NFR-RTL-06 | BP §2.6 |

Yearly procedure (RD proposal built from the sources above):

| Step | Action | Check |
|---|---|---|
| Y1 | Read the new Android version's behaviour changes when the preview appears (quarterly watch, BP §5.8) | List of changes affecting each module, filed in the decision log |
| Y2 | Re-test the host matrix (ADR-005): FGS limits, UIDT, alarms, boot rules | Testing_QA_Plan §4 on the new version |
| Y3 | Raise targetSdk on a branch; run the full suite on the device matrix including the 16 KB-page device | All release gates (Quality_Acceptance_Standards §3) |
| Y4 | Re-check restricted settings and Play Protect behaviour for sideloaded installs | No newly restricted permission in the manifest (NFR-PRIV-06) |
| Y5 | Ship as a major release through the normal channels with staged rollout (Release_Strategy §6) | Gates |

### 3.2 Other platform items

| Item | Rule | Source |
|---|---|---|
| Developer-verification dates | Watched quarterly. **No registration (D-077).** A published global enforcement date, or a change in the first-country list (Brazil conflict, Release_Strategy RS-Q8), triggers the sponsor's revisit of D-077 (Release_Strategy V8). Signing keys stay backed up and recovery-tested so that registration remains possible (D77-8); clone sightings that use our package name are logged (RS-R7). Help pages for the advanced flow and ADB are re-checked against Google's page each quarter | BP §5.8; Release_Strategy §4; D-077 |
| 16 KB page size | Alignment check of every native library on every merge | NFR-COMP-03; DR10 |
| Background-execution changes (UIDT, `specialUse`, all-files access) | Host layer is replaceable; three storage back-ends; follow previews | BP §10 risk 7; ADR-005, ADR-006 |
| Android 17 memory limiter | Re-measure PS-21 on each Android release | ADR-016; S17 |
| minSdk 26 | Re-opened only if sponsor data shows a meaningful share on Android 7 | BP §2.6 |
| Database migrations | Every schema change ships a tested migration; migrations tested from every released schema with tasks mid-download; never during a running task | Database_Design §6 |

## 4. Library updates

| Library group | Cadence [estimate] | Gate before release | Source |
|---|---|---|---|
| libtorrent and its Java wrapper (jlibtorrent or libtorrent4j) | Quarterly, or at once on a published vulnerability | 16 KB alignment; torrent suite; S3 checks on API 26 and the 16 KB device | BP §9.6; ADR-007 |
| FFmpeg (own LGPL-only build) | Quarterly, or on a published vulnerability | Configure line published; no `--enable-gpl`; 16 KB alignment; media merge fixtures | BP §9.6; ADR-011 |
| Cronet (optional HTTP/3 lane) | Quarterly, or on a published vulnerability | Proxy-leak test RT-1 for that transport | BP §9.6; PEP §6 |
| OkHttp, Media3, Compose | With each stable release after regression tests | Full regression; RT-1 and RT-2 for OkHttp; performance no-regression rule (PEP §9) | BP §9.6 |
| Room / SQLite | With releases | Migration tests (Database_Design §6); journal tests | ADR-004 |
| Android System WebView | Updated by the system, not by us | Re-run S5 page set (§2.2) | BP §2.4 |
| All dependencies | Every merge | Licence scan, SBOM and notices regenerated; any GPL/AGPL in the core fails the build; licence and maintenance facts recorded in TECHNOLOGY_REGISTRY with source IDs | DR7; NFR-COMP-08; Research_Standards §13 |
| Maintenance status | Each library update | Record the maintainer's published supported versions and advisories (not a security audit) | D-063 |

Risk to watch: a native library that stops being maintained or does not support 16 KB pages (BP §10 risk 18: libtorrent4j, FFmpeg forks); mitigation is owning the build scripts and the CI alignment check (BP §10 risk 18).

## 5. Support

| Channel or tool | Rule | Source |
|---|---|---|
| In-app help | Arabic and English, works offline; bundled or downloaded is sponsor question Q2 | BP §9.4; NFR-L10N-04; PRD Q2 |
| Support email and Arabic community channel | Staffed by the local support operator from R2 (BP §11.1 lists the role from Phase 2) | BP §9.4, §11.1 |
| Diagnostic bundle | The user sees and can edit the bundle before sending; URLs, names, paths, cookies and headers redacted | BP §9.4; ADR-014 |
| Crash reports | Off by default or asked at first crash; to an endpoint we control; no device IDs; IP not stored; offline export as a file; hosting jurisdiction is an open decision (BC M22) | ADR-014; BP §9.5; NFR-PRIV-03 |
| Error explainer and readiness check | Every error has Arabic and English text and one action; kill forensics explain system stops at next launch | NFR-REL-05; FR-319 (N-008) |
| Field defects | Every field defect class becomes a permanent regression test; the server-misbehaviour corpus grows from real cases | BP §5.8; Testing_QA_Plan §10 |
| Tone rule | No incitement language in any reply | BP §9.4 |
| Download-integrity questions | Point users to the published SHA-256 of each APK (NFR-SAF-05) | Release_Strategy §5, §8 |
| Response-time targets | **None set**: no source supports a number; to be set by the sponsor | — |

## 6. Keys, accounts and infrastructure

| Item | Cadence | Source |
|---|---|---|
| Signing-key recovery test (recover and sign a test build) | Every 6 months | BP §9.1 |
| Mirrors (≥ 2 providers, different jurisdictions) | Checked monthly [RD proposal] | BP §9.4; BP §10 risk 21 |
| Repository backups outside the primary host | Continuous | BP §10 risk 21 |
| Succession procedure for keys and accounts | Reviewed yearly [RD proposal] | BP §9.1; BP §10 risk 22 |

## 7. Maintenance risks

| # | Risk | Mitigation | Source |
|---|---|---|---|
| MR-1 | Extractor breakage outpaces a solo maintainer | Daily automation; rollback; pack isolation; "update and retry" message | BP §10 risk 10, 22 |
| MR-2 | Google tightens background or storage rules | Replaceable host layer; quarterly watch | BP §10 risk 7 |
| MR-3 | Native library abandoned or not 16 KB-ready | Own build scripts; CI alignment check | BP §10 risk 18 |
| MR-4 | GPL code enters the core through a dependency or copied code (including from AI agents) | CI licence gate; SBOM; agent instructions; human review | BP §10 risk 13 |
| MR-5 | Account or domain closure | Mirrors; backups | BP §10 risk 21 |
| MR-6 | Maintenance load unknown | No estimate exists; measure in R1 and re-plan (Development_Roadmap §5.3) | — |

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- Extractor maintenance paragraph: no maintenance of challenge solvers or PO tokens. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.

## Correction log — correction round 3 (Chief Architect with RD, 2026-11-18)

| Item | Change | Where |
|---|---|---|
| C-1, RT-OBJ-009 | "registration kept valid" replaced: no registration (D-077); quarterly watch of enforcement dates triggers the D-077 revisit; keys kept; advanced-flow/ADB help re-checked quarterly | §3.2 platform table |
| D-078 | "pending the sponsor" on the plug-in repository removal replaced; header entry condition updated | §2.2, header |
| RT-OBJ-014 | No change needed here: the own LGPL FFmpeg build and the libtorrent wrapper are already maintenance tracks; ADR-011 and ADR-007 now carry "library unavailable" fallback rows | ADR-007, ADR-011 |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Row "JS challenge runtime": the planned QuickJS-NG / optional Deno challenge-solving runtime removed; row now states that none ships (D-091 (2)); old wording kept as a history note in the row. Final_Independent_Review_3.md IR8-02 | § maintenance table, row "JS challenge runtime" |
