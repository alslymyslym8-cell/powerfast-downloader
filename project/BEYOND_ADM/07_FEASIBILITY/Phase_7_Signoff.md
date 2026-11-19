# Phase 7 Sign-off — Technical, Legal and Financial Feasibility (download module, fast track)

| Field | Content |
|---|---|
| Phase | 7 — Technical, Legal, Security and Financial Feasibility (security part DEFERRED) |
| Owner role | FS (Feasibility team) with Team P (legal, licensing, distribution) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed. Board ruling D-093 (4) (2026-11-19): BD-06 check recorded as done in §1 (CP-3). **All sign-offs below are provisional, sponsor approval pending.** Nothing here says the sponsor approved anything beyond the decisions recorded in the Decision_Log |
| Decisions treated as decided | D-076, D-077, D-078 (Decision_Log) |
| Inputs used | The five Phase 7 files in this folder (Legal_Licensing_Review, Legal_Restrictions_Report, Distribution_Options, Cost_Infrastructure_Assessment, Technical_Feasibility); Research_Standards §24, §25, §27; Deliverables_Map; `SPIKES/SUMMARY.md`; Phases 8–10 drafts (08_, 09_, 13_) |
| Limits | Entry conditions of Phase 7 (Phases 4–6 complete) are **not met** (§1). No device measurement exists. Not legal advice |

## ملخص عربي

توقيعات المرحلة السابعة كلها **مؤقتة بانتظار موافقة الراعي**: الجدوى التقنية «موافقة بشروط»، القانونية «موافقة بشروط» معلّقة على رأي المحامي، المالية «موافقة بشروط» لأن تكلفة التشغيل منخفضة بالأسعار المقروءة لكن تكلفة التطوير بالمال تحتاج سعر الأسبوع من الراعي. توقيع الأمان **مؤجَّل** بحسب نطاق المشروع. شروط الدخول لم تتحقق بالكامل (المراحل 4–6 ناقصة في هذا المسار السريع)، فتُعاد المرحلة بعد اكتمال خط الأساس. القرارات التي تبقى للراعي: تأكيد خطة القنوات، نقطة مراجعة D-077 حين تعلن Google موعد التعميم، تعليق Spike S13، تعيين محامٍ، الموافقة على تجميد أسماء الحزم وتوليد المفاتيح الآن، توفير أجهزة الاختبار، وسعر الأسبوع لتقدير التكلفة.

## 1. Entry conditions (Research_Standards §27)

| Condition | State |
|---|---|
| Phases 4–6 complete | **Not met.** A Phase 5 Red Team report exists in draft (05_RED_TEAM/Red_Team_Report.md, verdict on the baseline: "NOT READY FOR APPROVAL"); no Risk_Register; Phase 6 has only Prior_Art_Searches.md. Phase 7 runs under the D-075 fast track and will be re-run on the full baseline |
| Chief Architect's §24 essential-safety coverage check (BD-06) | **DONE (07_FEASIBILITY/BD06_Safety_Coverage_Check.md, 2026-11-19): COVERED WITH GAPS, gaps being fixed** — recorded as done by Board ruling D-093 (4) (under D-076, not a sponsor approval). All six §24 items have a requirement, a design and an active release-blocking test; fixes F-1…F-14 were applied on 2026-11-19 under D-093 (3) (status column of the check). This is condition CP-3 of `14_FINAL_BOARD_APPROVAL/Phase11_Board_Package_DRAFT.md`. *(Earlier entry, history: "Not done (NFR status line: 'has not taken place')".)* |
| Distribution and licence decisions made | Licence: made by D-076 (strategy (b), subject to a lawyer). Distribution: shaped by D-077; the channel plan in Distribution_Options §7 is a recommendation awaiting the sponsor |

## 2. Sign-offs

| Area | Sign-off | Conditions | Evidence |
|---|---|---|---|
| **Technical** | **APPROVED WITH CONDITIONS (provisional, sponsor approval pending)** | (1) S6, S7, S8 pass on at least four manufacturers before R1 design freeze of the execution hosts; (2) S1/S19 before the storage strategy is fixed for removable media; (3) S3, S11, S17 before native libraries are adopted; (4) Extractor Pack stays **PENDING** until S4, S12 and counsel; (5) debrid/hosters **NO-GO** now | Technical_Feasibility §3–§4 |
| **Legal** | **APPROVED WITH CONDITIONS (provisional, sponsor approval pending)** | (1) Written opinion on L1–L3 before any pack code; (2) bundled-data licences (ad-block lists, Arabic font) read before R1; (3) terms, DRM policy, torrent disclosure and copyright procedure reviewed before public beta; (4) NFR-LEG-01/-02 held; (5) sanctions position of the sponsor reviewed by counsel (R4) | Legal_Licensing_Review §6; Legal_Restrictions_Report §10–§11 |
| **Financial** (development and running cost only) | **APPROVED WITH CONDITIONS (provisional, sponsor approval pending)** | (1) Sponsor supplies the weekly engineer cost to turn 90–116 solo weeks / 208–264 engineer-weeks [estimate] into money; (2) re-estimate at the R1 gate; (3) device lab and vendor access from Yemen confirmed in R0 | Cost_Infrastructure_Assessment §3–§6 |
| **Security** | **DEFERRED** (Research_Standards §25) | Only the six §24 essential considerations are in scope, inside their technical domains (NFR §12) | — |
| Distribution | Recommendation, not a sign-off | Sponsor confirms the plan in Distribution_Options §7 and the D-077 decision point | Distribution_Options §4, §7 |

## 3. Go / no-go summary

| Category | Verdict (provisional) |
|---|---|
| Segmented HTTP engine, resume, journal | GO (device confirmation pending) |
| Background execution | GO (conditional on S6–S8) |
| Storage | GO (conditional on S1, S19) |
| Networking (HTTP/1.1 segments, proxy, multi-network) | GO (conditional); HTTP/3 PENDING |
| Torrent (libtorrent) | GO (conditional on S3, S17) |
| Media/stream capture in core, DRM refusal | GO (conditional on S5, S11) |
| Browser capture (WebView) | GO (conditional on S5) |
| Remote control on the phone | GO (conditional on S7) |
| Cloud drives | GO later (R4) |
| Site-specific extraction (Extractor Pack) | PENDING (S4, S12, counsel) |
| Debrid/hosters | NO-GO now |
| Vendor cloud/offline download | NO-GO (non-goal) |
| Distribution and self-update | GO today; conditional after Google's global verification phase (D-077) |
| Overall | **GO WITH CONDITIONS (provisional, sponsor approval pending)** |

## 4. What remains the sponsor's

| # | Decision or action | Why | Proposed timing |
|---|---|---|---|
| SP7-1 | Confirm the channel plan (website + GitHub first; own F-Droid-format repo; Huawei AppGallery storesafe later; no Play or participating stores under D-077) | Research_Standards §12: strategy fixed no earlier than Phase 7 | Now |
| SP7-2 | Set a decision point to revisit D-077 when Google announces the global date (at least 60 days before it [estimate]) | Distribution_Options C-1…C-5 | On announcement |
| SP7-3 | Suspend Spike S13 or narrow it to an eligibility check without registering | D-077 removes its purpose | Now |
| SP7-4 | Freeze both package names and generate and back up both signing keys now (SP-2, SP-3) | Keeps registration possible later; limits package-name capture | R0 week 1 |
| SP7-5 | Confirm that a free, no-ID limited-distribution account for testers is within D-077 | Distribution_Options §4.3 item 5 | Before testers are in an enforcement region |
| SP7-6 | Engage a lawyer for L1–L12 and R1–R6 | Legal sign-off conditions | Before S12; before public beta |
| SP7-7 | Provide the device lab or approve purchases; answer where Huawei/Tecno devices can be obtained | Firebase Test Lab shuts down 30 Sep 2027; Q-T2 | R0 |
| SP7-8 | Provide the weekly engineer cost (and team scenario) | Financial sign-off condition 1 | R0 |
| SP7-9 | Provide Android version and phone-model data for the target users | minSdk 26 check (BC M20) | R0 |
| SP7-10 | Decide whether site-specific extraction ships at all, after counsel | Legal_Restrictions_Report R1 | Before R4 |

## 5. Changes proposed to Phases 8–10 (files not edited by this team)

| # | File | Proposed change | Reason |
|---|---|---|---|
| P-1 | `13_ROADMAP/Release_Strategy.md` RS-D3, §2.2 row 1, §4.2, §5 "Separate keys", RS-R1 | Replace "register for developer verification" with the D-077 position; keep name freeze and key generation; add limited distribution for testers and the D-077 decision point | D-077 (17:46) post-dates the file |
| P-2 | `13_ROADMAP/Release_Strategy.md` §2.1 | Add Huawei AppGallery clause 3.9 (no code/updates from other sources; AppGallery update components) and Amazon's "downloaders" prohibition; mark participating stores excluded under D-077 | Distribution_Options §2 |
| P-3 | `13_ROADMAP/Dependency_Map.md` S13, SP-4, CP-4; `Development_Roadmap.md` R0 exit item 4, RR-4, correction-log row 2 ("needed for registration") | Suspend or narrow S13; R0 exit drops "registration attempted" | D-077 |
| P-4 | `09_SYSTEM_ARCHITECTURE/ADR/ADR-015` | Add consequence: after the global phase, installs fail while the advanced flow is off; the updater detects and explains | Distribution_Options C-2 |
| P-5 | `09_SYSTEM_ARCHITECTURE/ADR/ADR-009` | Consequences: "freeze and register" → "freeze"; item 5 (certificate check on bind) flagged for counsel (L2) with user-confirmed binding as the alternative; Context: reword "every serious Android media downloader wraps it through youtubedl-android" per Board B correction 23 | D-077; Legal_Licensing_Review §5.1 |
| P-6 | `12_TESTING/Testing_QA_Plan.md` Q-T2 | Note Firebase Test Lab deprecation and shutdown on 30 Sep 2027 | Cost_Infrastructure_Assessment §2 |
| P-7 | `09_SYSTEM_ARCHITECTURE/ADR/ADR-018` | Add: licence of each bundled default hosts list to be recorded before R1 | Legal_Licensing_Review O6 |

## 6. Incomplete

- Android_Feasibility_Report.md is another team's file (UA-10/Team I) and was not reviewed here.
- Risk_Register.md does not exist; Phase 7 risks are in Technical_Feasibility §5 (FS-R1…FS-R14) for the register owner to absorb.
- No device spike has run; every conditional verdict depends on them.
- Store policies of Xiaomi, OPPO, vivo, HONOR, Transsion and the APK catalogues, Huawei's IP section, and all unpriced cost items remain NOT INVESTIGATED.

## Correction log — Board ruling D-093 (2026-11-19) (Chief Architect with the PR owner and the QA lead)

| Change | Where |
|---|---|
| D-093 (4): the BD-06 §24 coverage check is recorded as done — "DONE (07_FEASIBILITY/BD06_Safety_Coverage_Check.md, 2026-11-19): COVERED WITH GAPS, gaps being fixed" (condition CP-3). No sign-off in §2 changed; all stay provisional, sponsor approval pending | §1, header |

