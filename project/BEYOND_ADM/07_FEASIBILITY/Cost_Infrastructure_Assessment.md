# Cost and Infrastructure Assessment — Download Module (fast track, Wave 1)

| Field | Content |
|---|---|
| Phase | 7 — financial feasibility (development and running cost only) |
| Owner role | FS (Deliverables_Map item 22) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Scope | "Financial" means the cost to build and run the download module. Payment systems, pricing, revenue and business models are OUT OF CURRENT SCOPE (Research_Standards §25). Security infrastructure (signed manifests, pen tests, malware scanning) is DEFERRED |
| Inputs used | `out/build_plan.md` §3, §5, §6, §9 = **BP**; `13_ROADMAP/Development_Roadmap.md` §2, §5 = **DR**; `13_ROADMAP/Release_Strategy.md` = **RS**; ADR-013, ADR-014, ADR-015, ADR-018; NFR-PERF-06, NFR-COMP-05; `12_TESTING/Testing_QA_Plan.md` Q-T2; `SPIKES/SUMMARY.md`; Distribution_Options.md. Price pages fetched 2026-11-18: Cloudflare R2 pricing (developers.cloudflare.com/r2/pricing), Hetzner Cloud (hetzner.com/cloud), GitHub Releases limits (docs.github.com), Firebase Test Lab pricing (firebase.google.com/docs/test-lab/usage-quotas-pricing) |
| Limits | Every figure below is either a **price read on 2026-11-18** (tagged [price, date]) or an **[estimate]** with its assumptions. Prices of devices, hardware tokens, domain names, CI minutes, legal fees and salaries: NOT INVESTIGATED. Whether each vendor accepts a Yemen-resident customer: UNKNOWN (Legal_Restrictions_Report S-8). No figure here is a quote or a commitment |

## ملخص عربي

مدير التنزيلات يعمل كله على هاتف المستخدم، فلا يحتاج خوادم تنزيل ولا حسابات مستخدمين ولا خادم مزامنة. البنية المطلوبة صغيرة: موقع ثابت وصفحة تنزيل، استضافة ملفات الإصدار مع مرآتين، ملف manifest للتحديث وقوائم القواعد وقوائم حظر الإعلانات، خادم صغير لتقارير الأعطال الاختيارية، ومفاتيح توقيع على جهاز مقفل، ومجموعة أجهزة اختبار. بالأسعار التي قرأناها اليوم: GitHub Releases بلا حد معلن للنطاق الترددي، و Cloudflare R2 بلا رسوم خروج بيانات، وخادم Hetzner يبدأ من 5.49 يورو شهرياً قبل الضريبة. لذلك تكلفة التشغيل الشهرية تقديرياً بضعة يوروهات لعشرات آلاف المستخدمين، بشرط قبول المزوّدين لعميل مقيم في اليمن (غير معروف). التكلفة الكبرى هي التطوير: خطة البناء تقدّر 90–116 أسبوعاً لمطوّر منفرد مع وكلاء AI، أو 52–66 أسبوعاً لفريق من أربعة (أي 208–264 أسبوع-مهندس)، بهامش ±30%، وهي تقديرات غير مقاسة وقد لا تكفي النطاق الحالي. أسعار الأجهزة والمحامي والرواتب لم تُبحث؛ على الراعي تزويدنا بسعر الأسبوع لتحويل الجهد إلى مال. تنبيه: Firebase Test Lab مُهمل وسيُغلق في 30 سبتمبر 2027، فلا يصلح مزرعة أجهزة طويلة الأمد.

## 1. What the download module needs — and does not need

### 1.1 Not needed (and why)

| Item | Reason | Source |
|---|---|---|
| Download servers, proxies or relays | All downloading runs on the user's device | BP §3.1, §3.2 |
| User accounts, login backend | No account required | BP §1.3 principle 4; ADR-014 |
| Sync backend | Sync and hosters architecture deferred (OD-8, approved by D-078) | Overnight_Open_Decisions OD-8 |
| Vendor "cloud/offline download" service (Xunlei style) | Explicit non-goal: needs server infrastructure and recurring cost | BP §1.4 |
| Remote-control server | The aria2-compatible RPC and web UI run on the phone, LAN-bound, off by default | ADR-013; NFR-SAF-02 |
| Analytics, ads SDK | Excluded by principle | BP §1.3 |
| Signed update manifest key infrastructure, plug-in repository signing | Removed (OD-4, OD-2; approved by D-078) | RS §5 |
| Google developer registration fee (US$25) | Not incurred under D-077 | Distribution_Options §3 F4 |
| Licence/activation server | Payment-related: OUT OF CURRENT SCOPE | Research_Standards §25 |

### 1.2 Needed

| # | Component | Purpose | Size driver | Source |
|---|---|---|---|---|
| I-1 | Domain + static website | Download page with SHA-256 per APK, install help (Arabic/English) incl. advanced flow, privacy policy, terms, intent-API and pack-contract docs, copyright contact | Static pages | BP §9.4; Distribution_Options §4.3 |
| I-2 | Release file hosting + ≥ 2 mirrors at different providers/jurisdictions | Core APKs (per ABI), Extractor Pack APKs and source archives, FFmpeg LGPL source (licence duty) | APK size × downloads | BP §9.4; Legal_Licensing_Review §3 |
| I-3 | Update manifest, T1 rule files, ad-block hosts lists | Small static files fetched by the app | Requests per day | ADR-015; ADR-018; BP §9.6 |
| I-4 | Self-hosted F-Droid-format repository | Static index + APKs | Same files as I-2 | Distribution_Options §7 |
| I-5 | Crash-report endpoint (opt-in, ACRA, no IP stored) | Receives redacted reports | Reports per day (low) | ADR-014; BP §9.5 |
| I-6 | Source repository + CI | Builds for 4 ABIs incl. NDK (libtorrent, FFmpeg), licence scan, 16 KB alignment check, fault-injection server tests | Build minutes | BP §4, §7; NFR-COMP-03, -08 |
| I-7 | Signing station | Offline machine + hardware token(s), two backups in two places | One-time | Distribution_Options §6 |
| I-8 | Device lab | Manufacturer matrix: Pixel (one with 16 KB pages), Samsung One UI (two generations, foldable/tablet, DeX), Xiaomi HyperOS, Huawei without GMS, Oppo/realme ColorOS, Tecno/Infinix or Android Go | Number of devices; 72-hour soaks | NFR-COMP-05; BP §7.2 |
| I-9 | Support e-mail and copyright-complaint mailbox | Required contacts | — | Legal_Restrictions_Report §3 |
| I-10 | Lawyer | Opinions L1–L12, R1–R6 | Hours | Legal_Licensing_Review §6 |

## 2. Prices read today

| Item | Price / limit | Basis |
|---|---|---|
| GitHub Releases | Up to 1,000 assets per release; each file under 2 GiB; "no limit on the total size of a release, nor bandwidth usage" | [price, 2026-11-18] docs.github.com. Whether a binary-only public repository for a closed app is acceptable under GitHub's policies: NOT INVESTIGATED |
| Cloudflare R2 (Standard) | Storage US$0.015/GB-month; Class A ops US$4.50/million; Class B ops US$0.36/million; free monthly: 10 GB-month, 1 M Class A, 10 M Class B; **egress free** | [price, 2026-11-18] developers.cloudflare.com/r2/pricing |
| Hetzner Cloud shared vCPU, "Regular Performance" | From €5.49/month excl. VAT (vCPU/RAM/traffic not shown on the page read) | [price, 2026-11-18] hetzner.com/cloud |
| Firebase Test Lab (Blaze) | Physical devices US$5/hour; virtual US$1/hour; 30 min physical and 60 min virtual free per day. **Deprecated; full shutdown 30 Sep 2027** | [price, 2026-11-18] firebase.google.com |
| Devices, hardware security tokens, domain, CI minutes, e-mail hosting, legal fees, engineer rates | — | NOT INVESTIGATED |

## 3. Running-cost estimate

### 3.1 Assumptions

| # | Assumption | Basis |
|---|---|---|
| A1 | Two illustrative scales: 10,000 and 100,000 active installs | [estimate] — no user forecast exists (BC M20) |
| A2 | Core APK about 25 MB per ABI | Build-plan proposal, NFR-PERF-06 (target fixed after first full build) |
| A3 | One stable update per month | BP §9.2: stable every 4–6 weeks [estimate] |
| A4 | Extractor Pack size P is UNKNOWN until S4; a share s of users installs it | ADR-010; S4 not run |
| A5 | Each install checks the update manifest and rule files once a day (≈ 30 small requests/month) | [estimate]; ADR-015 |
| A6 | Release files served from GitHub Releases, with R2 as the second mirror; crash endpoint on one small VPS | Distribution_Options §7; ADR-014 |
| A7 | Keep the last 12 releases online on R2 | [estimate] |

### 3.2 Result

| Line | 10,000 installs | 100,000 installs | How computed |
|---|---|---|---|
| App-update traffic | ≈ 250 GB/month | ≈ 2.5 TB/month | installs × 25 MB × 1 update [arithmetic on A1–A3] |
| Pack traffic | 10,000 × s × P | 100,000 × s × P | UNKNOWN until S4 gives P |
| Cost of that traffic on GitHub Releases | US$0 | US$0 | No bandwidth limit stated (§2) |
| Cost of that traffic on R2 (mirror) | US$0 egress | US$0 egress | Egress free (§2) |
| R2 requests | ≈ 0.3 M Class B → within free tier | ≈ 3 M Class B → within free tier | installs × 30 [A5] |
| R2 storage | 12 releases × (4 ABIs × 25 MB + pack + sources) ≈ a few GB → within 10 GB free if P is small; otherwise US$0.015/GB-month above 10 GB | same | [arithmetic on A7; P unknown] |
| Crash endpoint VPS | €5.49/month excl. VAT | €5.49/month excl. VAT (capacity at this scale UNKNOWN) | §2 |
| Domain, e-mail | NOT INVESTIGATED | NOT INVESTIGATED | — |
| **Verified running cost** | **≈ €5.49/month excl. VAT + items not investigated** | **same, if the VPS suffices** | [estimate] |

**Reading.** At verified prices, running cost is dominated by unpriced small items (domain, e-mail) and is low at both scales. The real running-cost risk is not price but **vendor access**: each provider screens customers, and Yemen-linked accounts face de-risking (Legal_Restrictions_Report §7). Mitigation: two providers for release hosting, repository backups, no single account (BP §8.1 item 6).

### 3.3 Recurring non-infrastructure costs

| Item | Cadence | Cost |
|---|---|---|
| Lawyer reviews (complaints, new features, yearly policy check) | As needed; monthly legal track (BP §5.8) | NOT INVESTIGATED |
| Signing-key recovery test | Every 6 months | Staff time only |
| Yearly targetSdk raise (Play Protect warns beyond two levels) | Yearly | Engineering time (BC V70) |
| Extractor maintenance (yt-dlp within 72 h of upstream; daily automated tests) | Continuous | Engineering time inside the phase estimates (BP §9.6; DR A6) |
| Monthly soak per manufacturer | Monthly | Device lab time |

## 4. One-time and setup costs

| Item | Count / basis | Cost |
|---|---|---|
| Test devices (I-8) | At least 7 device classes for NFR-COMP-05, plus a DeX-capable Samsung and a 16 KB-page Pixel (Pixel 8+ per T7 §8.1) | NOT INVESTIGATED |
| Device farm alternative | Firebase Test Lab at US$5/hour physical until its shutdown on 30 Sep 2027; brand coverage (Huawei, Tecno) NOT INVESTIGATED; a farm reachable from the sponsor's location is an open question (Testing_QA_Plan Q-T2) | §2; usable only for R0–R1 at best |
| Hardware tokens for two signing keys (+ backups) | 2 keys × (1 + 2 backups) | NOT INVESTIGATED |
| Offline signing machine | 1 | NOT INVESTIGATED |
| Lawyer, first opinion (L1–L3, L5, L11, R1–R6) | One engagement before S12 and R1 public beta | NOT INVESTIGATED |

## 5. Development effort

### 5.1 From the build plan (unchanged)

All figures are the build plan's own estimates (±30%), carried into Development_Roadmap §5.2; this assessment adds only arithmetic.

| Release | Solo + AI agents, weeks [estimate] | Team of four, weeks [estimate] | Team of four, engineer-weeks [arithmetic: weeks × 4] |
|---|---|---|---|
| R0 Foundations (decisions, spikes, CI) | 6–8 | 4–5 | 16–20 |
| R1 MVP — ADM parity core | 18–22 | 10–12 | 40–48 |
| R2a + R2b Android parity | 16–20 | 9–11 | 36–44 |
| R3 Desktop parity | 20–26 | 12–15 | 48–60 |
| R4 Universal sources, plug-ins, Extractor Pack | 18–24 | 10–14 | 40–56 |
| R5 Signature innovations | 12–16 | 7–9 | 28–36 |
| **Total** | **90–116** | **52–66** | **208–264** |

Assumptions (DR §5.1): scenario (i) one full-time expert Android engineer with daily AI coding agents and part-time designer, Arabic reviewer and lawyer; scenario (ii) engine/network engineer, two Android engineers, one QA/release engineer, all using AI agents, with product, design and legal part-time outside the four. Part-time roles are not quantified anywhere.

### 5.2 Spikes

The build plan lists 19 spikes (S1–S13, S15–S20), each bounded to 2–5 working days [estimate] (BP §6) → 38–95 working days in total [arithmetic]. With S13 suspended under D-077: 18 spikes, 36–90 working days. The JVM-only parts already run (S2 partial, S16 partial, X2–X6; SPIKES/SUMMARY.md) cost no money beyond time spent; the remaining device parts need the device lab (I-8).

### 5.3 Converting effort to money

Money cost = engineer-weeks × weekly cost per engineer + part-time roles + §4 one-time items. **Weekly engineer cost is the sponsor's figure**; it was not researched (salaries NOT INVESTIGATED). Example of the method only: at a weekly cost of W, the team scenario costs 208W–264W before part-time roles.

### 5.4 Why the effort may be higher

| # | Reason | Source |
|---|---|---|
| E1 | Estimates were sized on the build plan's scope, not on Phase 8's 498 R1 rows and 1,399 R2 rows; fit is UNKNOWN | DR §5.3 E1 |
| E2 | ADM device inventory may add rows | DR §5.3 E2 |
| E3 | Device spikes not run; a failure (S1, S6, device part of S2) changes the design | DR §5.3 E3 |
| E4 | Lawyer and sponsor turnaround added week for week | DR §5.3 E4 |
| E5 | Re-verification of 759 ODM rows against the genuine 1DM app | DR §5.3 E5 |
| E6 | D-077 adds small work: install-help pages, updater failure explanation, quarterly verification watch | Distribution_Options §4.3 |
| E7 | Strategy (b) adds a second package, release pipeline and source publication; no separate estimate exists | Legal_Licensing_Review §5 |

## 6. Financial feasibility verdict

| Question | Answer |
|---|---|
| Is the running cost of the download module affordable at verified prices? | Yes, provisionally: verified items total about €5.49/month excl. VAT at both illustrative scales, plus unpriced small items |
| Is the development cost known? | No. Effort is 90–116 solo weeks or 208–264 engineer-weeks for a team of four [estimate, ±30%], and may not fit the current scope; money depends on the sponsor's rate |
| What could block financially? | Vendor access from Yemen (UNKNOWN); device-lab access (Firebase Test Lab ends 30 Sep 2027; local availability of Huawei/Tecno devices UNKNOWN); legal fees (UNKNOWN) |
| Sign-off | APPROVED WITH CONDITIONS (provisional, sponsor approval pending) — conditions in Phase_7_Signoff.md |
