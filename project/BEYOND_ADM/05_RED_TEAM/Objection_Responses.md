# Objection Responses — Phase 5, download module (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | 5 — Independent Red Team Review: written answers (Research_Standards §27, Phase 5 exit "every major objection answered in writing"; Deliverables_Map line 99) |
| Owner role | Board and owning teams (Deliverables_Map), recorded jointly: CB/CQO (Phases 3–4), PR (Phase 8), AR (Phase 9), RD (Phase 10), Team P (legal, distribution), IN-2 (prior art), CQO/Team K (tests), PM-1 (control files). This refresh: Board secretary with PM-1. Reviewer: RT-1 (re-review) and the next non-author check (§15) |
| Date | 2026-11-18 (first version, 20:15); **refreshed 2026-11-19, 02:05–02:20** (IR7-05) |
| Status | DRAFT — fast track D-075. Refreshed to the state after Phases 3–4, D-088…D-093 and IR-07; **not yet re-checked by a non-author** |
| Inputs used | `05_RED_TEAM/Red_Team_Report.md` (RT-OBJ-001…021) and `Red_Team_Missing_Features.csv` (RTF-0001…0006); `PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_2.md` (IR-07, 01:50–02:05: §1 verdicts, §2.2 objection statuses, §4 recounts, IR7-01…IR7-11); `00_GOVERNANCE/Decision_Log.md` D-073…D-093; the evidence files named in each row, opened and re-counted for this refresh by read-only `python3 -I` scripts (csv module) between 02:05 and 02:15 |
| Limits | Evidence was read, not tested; nothing was run. Counts describe the files at the time of reading. Three other teams were writing while this was refreshed: the IR7-01 team (evidence classes in `04_MASTER_FEATURE_DATABASE/` and `FEATURE_REGISTRY.csv`), the D-093 safety team (`08_`, `09_`, `12_`, test inventory) and the screen team; class counts and test counts below may move after them. Status words follow IR-07 (§1); where this file adds evidence after IR-07, the row says so. No other file was edited by this refresh; changes needed elsewhere are listed in §6. Same underlying model as the Red Team and the reviewers (§15 standing disclosure) |

## ملخص عربي

هذا الملف هو الرد المكتوب على اعتراضات الفريق الأحمر الواحد والعشرين، وقد حُدِّث في 19 نوفمبر بعد بناء المرحلتين 3 و4 وقرارات المجلس D-088 إلى D-093 والمراجعة المستقلة النهائية IR-07. كل دليل أعدنا فتحه أو عدّه بسكربت للقراءة فقط. **النتيجة الآن: 7 اعتراضات مغلقة، و13 مغلقة جزئياً، واعتراض واحد مفتوح (019، تعارض البرازيل).** أُغلق منذ النسخة السابقة: 006 (الحالة صارت مشتقة من فئة الدليل، صفر تعارض) و008 (أخطاء الطبقات صُحّحت). صار 016 مغلقاً جزئياً (أربع ميزات ناقصة أُضيفت صفوفاً). الاعتراض الحرج 001 (بوابة خط الأساس) **مغلق جزئياً**: المرحلتان 3 و4 بُنيتا، لكن شرط الخروج من المرحلة 4 غير متحقق لأن ملفات المستوى الثاني لم تُدقَّق، ولا يُغلق إلا إذا قرر الراعي تضييق الموجة الأولى إلى المستوى الأول (SD-12). الاعتراض 002 مغلق: كل الصفوف الـ 774 المعتمدة على نسخة 1DM+ المعدّلة وحدها «غير متحقق منها» ومن الفئة F، ولا يدخل أيٌّ منها خط الأساس. لم نرفض أي اعتراض؛ رفضنا فقط عبارة «لم تُراجَع أبداً» في الاعتراض 005، ونص تقرير الفريق الأحمر لم يُعدَّل بعد.

## 1. How to read this file

| Term | Meaning here |
|---|---|
| ACCEPTED and fixed | The objection is accepted and every step the owning teams can take is done; the evidence below was opened and checked. Any sponsor-only or device-only remainder is listed under "Remains" |
| ACCEPTED partly | Accepted; only part of the fix is done. A statement about the fix, not a partial rejection |
| REJECTED | Not accepted, with reason. No objection is rejected; one premise inside RT-OBJ-005 is rejected |
| Status now | CLOSED / PARTLY CLOSED / OPEN, the vocabulary of IR-04 §3.4 and IR-07 §2. The status is IR-07's (§2.2, or §2.4 totals for RT-OBJ-012, -015, -020, which IR-04 had already closed); this refresh adds the evidence checked at 02:05–02:15 |
| Re-review | **now** (fix done; confirm closure), **after fix**, **no** (Low; review check suffices) |

## 2. Summary

| Objection | Sev. | Response | Status now (IR-07) | Was (20:15) | Owner of what remains | Re-review |
|---|---|---|---|---|---|---|
| RT-OBJ-001 Baseline gate fails §21 | Critical | ACCEPTED partly | **PARTLY CLOSED** | OPEN | **Sponsor (SD-12)**; Board BD-01 for the Phase 4/5 gates | after SD-12 |
| RT-OBJ-002 774 rows on repackaged 1DM+ | Critical | ACCEPTED and fixed | **CLOSED** | CLOSED | Sponsor: DT-002 | now |
| RT-OBJ-003 ~245 UI strings | High | ACCEPTED partly | PARTLY CLOSED | PARTLY | CB, PR | after fix |
| RT-OBJ-004 Duplicates in T0 | High | ACCEPTED partly | PARTLY CLOSED | PARTLY | CB (4 overlaps in wording) | after fix |
| RT-OBJ-005 Merge maps unreviewed | High | ACCEPTED and fixed (one premise REJECTED) | PARTLY CLOSED (report text not amended) | CLOSED | RT-1 (amend the objection text) | now |
| RT-OBJ-006 Status vs evidence | High | ACCEPTED and fixed | **CLOSED** | OPEN | — (IR7-01 relabel may move classes; status follows class) | now |
| RT-OBJ-007 T0 rows ADM lacks | High | ACCEPTED partly | PARTLY CLOSED | PARTLY | Sponsor DT-001 (13 exceptions) | after DT-001 |
| RT-OBJ-008 Tier errors | Medium | ACCEPTED and fixed | **CLOSED** | OPEN | — | now |
| RT-OBJ-009 D-077 not carried | Critical | ACCEPTED and fixed | **CLOSED** | CLOSED | Sponsor: SD-06 revisit date, SD-10 | now |
| RT-OBJ-010 Evasion scheduled | High | ACCEPTED partly | PARTLY CLOSED | PARTLY | Team P (per-row legal class); screens (IR7-02); PR (IR7-06); counsel (SD-03) | after fix |
| RT-OBJ-011 Tests cover bundles | High | ACCEPTED partly | PARTLY CLOSED | PARTLY | CQO / Team K | after fix |
| RT-OBJ-012 R1 too big | High | ACCEPTED and fixed | CLOSED | CLOSED | — | no |
| RT-OBJ-013 Android limits untested | High | ACCEPTED partly | PARTLY CLOSED | PARTLY | Sponsor (device spikes S6–S8); AR / UX lead | after fix |
| RT-OBJ-014 Libraries unexercised | Medium | ACCEPTED partly | PARTLY CLOSED | PARTLY | AR (OkHttp OT-1…OT-6 at R0 exit) | after fix |
| RT-OBJ-015 "New" innovations exist | High | ACCEPTED and fixed | CLOSED | CLOSED | — | no |
| RT-OBJ-016 Missing features | Medium | ACCEPTED partly | PARTLY CLOSED | OPEN | Discovery lead / RT-2 (searches); CB with PR (RTF-0006 criterion); sponsor (SD-04) | after fix |
| RT-OBJ-017 Over-bundled rows | Medium | ACCEPTED partly | PARTLY CLOSED | PARTLY | CB (A-0001, C-0090; B-0215 / B-0223 rows) | after fix |
| RT-OBJ-018 Phase order, independence | Medium | ACCEPTED partly | PARTLY CLOSED | PARTLY | Sponsor (SD-13); PM-1 | after SD-13 |
| RT-OBJ-019 Brazil conflict | Low | ACCEPTED partly | **OPEN** | PARTLY | RD release manager (RS-Q8) | no |
| RT-OBJ-020 Monetisation in T0 | Low | ACCEPTED and fixed | CLOSED | CLOSED | — | no |
| RT-OBJ-021 Copies outside the tree | Low | ACCEPTED partly | PARTLY CLOSED | PARTLY | PM-1 (canonical files) | no |

**Totals now: CLOSED 7 · PARTLY CLOSED 13 · OPEN 1 (21 objections).** By response: ACCEPTED and fixed 8 (RT-OBJ-005 is fixed in substance but stays PARTLY until RT-1 amends its text) · ACCEPTED partly 13 · REJECTED 0. Change since 20:15 (6 / 11 / 4): RT-OBJ-006 and -008 OPEN → CLOSED; RT-OBJ-001 and -016 OPEN → PARTLY; RT-OBJ-005 CLOSED → PARTLY and RT-OBJ-019 PARTLY → OPEN, both following IR-07. These match IR-07 §2.2 (its 18 carried objections: 4 / 13 / 1) plus the three IR-04 had closed (012, 015, 020). Claims for RT-1 and the next reviewer to check, not self-approval (D-028).

**Phase 5 gate (IR-07 §1):** REJECTED — FURTHER WORK REQUIRED as a gate, because RT-OBJ-001 (Critical) is only partly closed and the baseline cannot be formally approved while the Phase 4 exit is NOT MET; it becomes ACCEPTED WITH CONDITIONS if the sponsor narrows Wave 1 to Tier 1 (SD-12).

## 3. Responses, one per objection

### RT-OBJ-001 — Baseline gate fails §21 conditions 1, 2, 4, 6, 10 (Critical)

- **Objection:** the baseline cannot be approved; Phases 3–4 had no deliverables and Phases 8–10 were built without them.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED** (was OPEN).
- **Evidence (checked):** `04_MASTER_FEATURE_DATABASE/` now holds `Quality_Control_Record.md`, `Category_Scheme.md`, `Evidence_Coverage_Report.md`, `Unverified_Findings.md/.csv`, `Minimum_Baseline.md/.csv`, `Duplicate_Merge_Record.md/.csv`, `Registry_Source_baseline_master.csv` (listing 02:05). `FEATURE_REGISTRY.csv` 2,845 rows, one evidence class per row (recount). Draft baseline: 1,271 rows with `in_draft_baseline` = YES, 0 class F, 0 repackaged-only rows (recount). QC record l.16: "Database QC: PASSED — met with 13 recorded exceptions (D-088 (1))". But `Minimum_Baseline.md` l.50 condition 2 "All priority applications audited: **NOT MET** … 137 Tier 2 not audited" and l.60 "Phase 4 exit (conditions 1–8 and 10): NOT MET — condition 2 fails; 3 and 8 partly met". Tier 1: 20 dossiers, each with a non-author Verifier (`Phase2_Tier1_Gate_Record.md` §1, §5). IR-07 §1: Phase 4 REJECTED as a gate, convertible by SD-12.
- **Remains:** the sponsor's answer to SD-12 (narrow Wave 1 to Tier 1, Tier 2 audits in the Wave 1 re-run) — then the Board's Phase 4 and Phase 5 gates (BD-01). The condition-2 wording in `Minimum_Baseline.md` l.60 ("Tier 1 audits incomplete") contradicts l.50 and should read "Tier 2 not audited" (§6, CB).
- **Re-review:** after SD-12.

### RT-OBJ-002 — 774 rows rest only on a repackaged 1DM+ APK (Critical)

- **Objection:** 28% of rows came only from a third-party repackaged APK, including possible repackager additions, all marked confirmed and scheduled. (The report says 775; the master now has 774 such rows because ODM-0859 left by D-091 — IR-07 §4.)
- **Response:** ACCEPTED and fixed (stricter than proposed: D-079 (5) and D-082 (1) make the source inadmissible). **Status now: CLOSED.**
- **Evidence (checked):** master `/home/claude/out/baseline_master.csv` (01:43): 774 rows with `found_in` = "1DM+ 20.0" alone, all 774 status "unverified (repackaged source, D-082)"; in `FEATURE_REGISTRY.csv` all 774 are class F; none is in the draft baseline (recount). `Feature_Prioritization.csv` (02:03): 665 rows "Held pending DT-002", 22 rows "NOT A FEATURE (APK evidence annex)" (recount). IR-07 §2.1 IR4-03: 1,133 Tier 1 records INADMISSIBLE (D-082).
- **Remains:** confirmation on the genuine app — **sponsor**, DT-002 (SD-02).
- **Re-review:** now.

### RT-OBJ-003 — About 245 rows are UI strings or permission names (High)

- **Objection:** status messages, labels and permission constants counted as features, 34 of them P0.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED.**
- **Evidence (checked):** `Feature_Prioritization.csv` (02:03): 99 "NOT A FEATURE (UI copy / message)", 22 "NOT A FEATURE (APK evidence annex)", 5 "NOT A FEATURE (claim or fact without behaviour)" — 126 rows out of the prioritised set (recount; same as IR-07 §2.2).
- **Remains:** a census against the ≈245 estimate, or a written reason for the difference (single-word control labels kept as features, `Feature_Prioritization.md` §12.4) — **CB** with **PR**.
- **Re-review:** after fix.

### RT-OBJ-004 — Duplicate features inside T0 mapped to different FRs (High)

- **Objection:** at least 9 semantic duplicate pairs in T0; no de-duplication pass.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED.**
- **Evidence (checked):** `Quality_Control_Record.md` l.50 check 16 PASS: 175 merged by merge.py, 9 aliases + 15 accepted by D-088 (2), 54 same-name groups all decided, "4 items OPEN: the 4 Phase 3 overlaps (B-0579, C-0062, C-0142, C-0206)". `Feature_Prioritization.csv`: 24 "DUPLICATE (alias of …)" rows (recount).
- **Remains:** settle the wording of the 4 overlaps (B-0579, C-0062, C-0142, C-0206; Phase 8 keeps them as distinct rows) — **CB**.
- **Re-review:** after fix.

### RT-OBJ-005 — FDM, Turbo DM and torrent merge matches never reviewed (High)

- **Objection:** ≈700 merge matches unreviewed; sample shows ~22% imperfect.
- **Response:** ACCEPTED and fixed. **Premise REJECTED in part:** the three maps were reviewed at 09:25 (defects only); the full second review is `/home/claude/research/merge_review2_summary.md` (703 rows, 49 changed, 7.0%), applied to the master at 18:27 and 18:34. **Status now: PARTLY CLOSED** (IR-07: "Text not amended").
- **Evidence (checked):** `Red_Team_Report.md` l.83 still reads "Merge matches from the FDM, Turbo DM and torrent APKs were never reviewed" (grep, 02:10).
- **Remains:** amend the objection heading and text (P17-F-03) — **RT-1** (§6).
- **Re-review:** now.

### RT-OBJ-006 — Evidence status does not match the evidence (High)

- **Objection:** "confirmed" rows whose text says unverified, and the reverse; no A–F classes.
- **Response:** ACCEPTED and fixed. **Status now: CLOSED** (was OPEN).
- **Evidence (checked):** every registry row carries one `evidence_class`; master status by class (cross-tab, recount): class F → "unverified" or "unverified (repackaged source, D-082)" only (915); class E → "likely" only (107); no class F or E row is "confirmed". `Quality_Control_Record.md` l.44 check 10 "Master status equals the status derived from evidence (RT-OBJ-006): PASS … mismatches after rebuild: 0". IR4-10: 81 confirmed rows whose text says partly unverified are flagged, 79 capped Low.
- **Remains:** none for this objection. Note: IR7-01 (D-090 relabel of class A / C rows that rest only on summarising reads) is being applied now; status must be re-derived from the new classes in the same rebuild — **CB** (covered by QC check 10).
- **Re-review:** now.

### RT-OBJ-007 — T0 contains rows ADM lacks, non-features and unbuildable claims (High)

- **Objection:** T0 rows without ADM evidence go to R1 by the P0 rule.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED.**
- **Evidence (checked):** registry T0 = 467 (recount). `Quality_Control_Record.md` l.42: 446 of 467 T0 rows with admissible ADM evidence; 13 recorded exceptions provisional until DT-001 (§5.3, e.g. A-0156, A-0157, A-0269); `Minimum_Baseline.md` l.70: of 22 exceptions, 8 recorded only, C-0407 re-tiered (now T4 in the master), 13 provisional (D-088 (1)). A-0018, A-0019, C-0368, C-0510 stay T0 in the master but are "NOT A FEATURE (claim or fact without behaviour)" in `Feature_Prioritization.csv` (rows checked). Weak-evidence freeze list gates R1a (Development_Roadmap §4.2 F-c).
- **Remains:** the 13 exceptions closed by the ADM device inventory DT-001 — **sponsor** (SD-02).
- **Re-review:** after DT-001.

### RT-OBJ-008 — Tier errors in the other direction (Medium)

- **Objection:** R-0078, A-0152, A-0017 (and A-0123) carry wrong tiers or stale ADM IDs.
- **Response:** ACCEPTED and fixed. **Status now: CLOSED** (was OPEN).
- **Evidence (checked):** master (01:43): R-0078 T1 (was T4); A-0017 `adm_evidence` empty (stale ADM-0196;ADM-0197 cleared); A-0123 "confirmed" (was "unverified"; registry class D); A-0152 T4 (IR-07 §2.2 accepts T4).
- **Remains:** none.
- **Re-review:** now.

### RT-OBJ-009 — D-077 (no Google registration) not carried into release, roadmap, architecture (Critical)

- **Objection:** plans assumed registration; the R1 beta was unreachable.
- **Response:** ACCEPTED and fixed. **Status now: CLOSED.**
- **Evidence (checked):** `Test_Case_Inventory_staging.csv` TC-00567: "Distribution as a signed direct APK without Google developer registration (D-077) … refused for an unverified app is handled per ADR-015 item 9 and FR-294" (row read 02:10). IR-07 §5.5 grep: Release_Strategy RS-D3 "Do not register"; NFR-COMP-09, FR-294, Roadmap RR-4; "nothing requires Google registration".
- **Remains (sponsor only):** D-077 revisit date (SD-06); limited-distribution account question (SD-10).
- **Re-review:** now.

### RT-OBJ-010 — Access-control evasion scheduled as features (High)

- **Objection:** X-Forwarded-For faking, TLS imitation, PO tokens, peer-ID spoofing, debrid unlocking, captcha solvers in scope.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED.**
- **Evidence (checked):** `Feature_Prioritization.csv`: 22 "EXCLUDED (access-control circumvention)" + 2 "EXCLUDED (DRM circumvention)" = 24, none with a release (recount). `Circumvention_Exclusions.md` §2: class (a) 25 items (24 baseline rows incl. S-0097, S-0099, S-0107, + RTF-0005), class (c) 23 (D-091). A-0434 / A-0436 are now umbrella headers (D-088 (2)). IR-07 §5.4: "nothing classed (a) is scheduled".
- **Remains:** per-row legal class for every row, not only listed ones — **Team P** with **CB**; IR7-02 (Deno / JavaScript-challenge path still drawn on SettingsMedia for S-0016) — screen team; IR7-06 (D-091 (2) boundary into FR-033 and X-8) — **PR**; IR7-09 (D-089 marker on B-0283, A-0441) — PR; counsel's opinion on class (c) — **sponsor** (SD-03).
- **Re-review:** after fix.

### RT-OBJ-011 — Requirements and tests cover bundles; P2–P3 untested (High)

- **Objection:** grouped FRs and multi-row tests; P2 and P3 almost untested.
- **Response:** ACCEPTED partly; P2–P4 timing follows D-083 (2), as the Red Team proposed. **Status now: PARTLY CLOSED.**
- **Evidence (checked):** test inventory (02:05, moving under D-093): 1,151 cases — 798 PLANNED, 49 HELD, 304 RETIRED (recount). IR-07 §4: FR mapping 0 errors both ways after the D-093 edits; P0/P1 row-level criteria; D-083 (2) defers P2–P4.
- **Remains:** four P1 FRs on facet cases (TC-00071, -00163, -00273, -00472; N-1 / NF-3); P2–P4 criteria and tests when each row is scheduled; nothing executed until build — **CQO / Team K**.
- **Re-review:** after fix.

### RT-OBJ-012 — R1 is not an MVP; estimates unmeasured (High)

- **Objection:** R1 of 498 rows, device-lab exits out of reach, no velocity basis.
- **Response:** ACCEPTED and fixed. **Status now: CLOSED.**
- **Evidence (checked):** `Feature_Prioritization.csv` releases: R1a 343, R1b 100 (recount, 02:03); Development_Roadmap R0 exits 9 (device set declared) and 10 (velocity measured, R1a re-estimated) — carried into the Phase 11 package §8.
- **Remains:** the velocity measurement itself happens in R0.
- **Re-review:** no.

### RT-OBJ-013 — Android limits known but untested on core scenarios (High)

- **Objection:** night downloads, background clipboard, overlay on sideloaded apps, force-stop.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED.**
- **Evidence (checked):** `/home/claude/project/SPIKES/DEVICE_SPIKE_REQUESTS.md` (last changed 18 Nov 20:45) — device spikes still requests, none run; `SPIKES/SUMMARY.md` l.3 "None were measured on an Android phone". Development_Roadmap: S6, S7 are R1a freeze condition F-b; R1a entry needs user-visible fallbacks (l.177).
- **Remains:** device spikes S6–S8 — **sponsor** (device, SD-02 / SD-11); overlay restriction against platform text — **AR / UX lead**; the spike-request file still says "Run a test build" without the D-083 (3) note (IR4-09) — RD.
- **Re-review:** after fix.

### RT-OBJ-014 — Architecture rests on unexercised libraries (Medium)

- **Objection:** OkHttp 5, libtorrent4j, Chaquopy / yt-dlp, own FFmpeg build untested.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED.**
- **Evidence (checked):** `SPIKES/SUMMARY.md` l.3: "OkHttp could not be fetched (Maven Central refused by the proxy)"; fallback rows in ADR-002, -007, -010, -011 (IR-04); OkHttp tests OT-1…OT-6 are R0 exit 1 (Phase 11 package §8).
- **Remains:** OkHttp OT-1…OT-6 — **AR**, at R0.
- **Re-review:** after fix.

### RT-OBJ-015 — Seven "not found in any app" innovations already exist (High)

- **Objection:** N-046, N-048, N-050, N-106, N-107, N-111, N-113 have prior art.
- **Response:** ACCEPTED and fixed. **Status now: CLOSED.**
- **Evidence (checked):** `06_INNOVATION/Prior_Art_Searches.md` correction round section 6 cites RT-OBJ-015 (l.17); `Feature_Prioritization.csv`: 3 rows "FOLDED INTO BASELINE (no longer an innovation)" (recount).
- **Remains:** none.
- **Re-review:** no.

### RT-OBJ-016 — Missing features: few but real; some areas never probed (Medium)

- **Objection:** six evidenced gaps (RTF-0001…0006) and a NOT INVESTIGATED list.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED** (was OPEN).
- **Evidence (checked):** master rows now carry RTF-0001 → S-0077, RTF-0002 → S-0078, RTF-0003 → S-0079, RTF-0004 → S-0080 (grep of master notes / origin); all four P2, R3 in `Feature_Prioritization.csv`. RTF-0005 excluded pending the sponsor (`Red_Team_Missing_Features.csv` notes; package SD-04). RTF-0006 not yet attached as an acceptance criterion of NFR-COMP-06 / FR-294 (only `Feature_Prioritization.md` l.637 records the D-083 / D-085 narrowing).
- **Remains:** run the NOT INVESTIGATED searches (Jalali / Hijri calendars, ECH, sync sources, Hypercore / Hyphanet / Tribler, Termux / Shizuku, dual-SIM accounting, thunder://) in the Wave 1 re-run — **discovery lead / RT-2** (Risk_Register RR-RT-22); RTF-0006 as a criterion — **PR**; RTF-0005 — **sponsor** (SD-04).
- **Re-review:** after fix.

### RT-OBJ-017 — Over-bundled rows hide separate features (Medium)

- **Objection:** A-0174, R-0021, A-0405, A-0184, B-0675, A-0001, C-0090 bundle several features.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED.**
- **Evidence (checked):** `Feature_Prioritization.csv` (02:03): A-0174, A-0405, A-0184, B-0675, A-0434, A-0436 are "UMBRELLA HEADER (split, RT-OBJ-017)" with children S-0081…S-0099 (D-088 (2)); R-0021 is "DUPLICATE (alias of A-0174)". A-0001 and C-0090 remain single P0 rows ("T0 (in ADM): absolute minimum, P0 by rule"). B-0215 / B-0223 are split only in rationale (OD-3, OD-6), not as rows.
- **Remains:** decide A-0001 and C-0090 (split, or record why not); B-0215 / B-0223 as rows (N-13) — **CB**.
- **Re-review:** after fix.

### RT-OBJ-018 — Phase order inverted; independence thin (Medium)

- **Objection:** Phases 8–10 approved before 1–7; all reviews by the same model.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED.**
- **Evidence (checked):** Phases 3–4 now exist (RT-OBJ-001) but were built after Phase 8 (IR-07 §2.2); fresh independent reviews IR-04, IR-05, IR-06, IR-07; the outside-reviewer question is now put to the sponsor as SD-13 in `14_FINAL_BOARD_APPROVAL/Phase11_Board_Package_DRAFT.md` §7 and `Sponsor_Decision_Sheet.md`; it is still not in `UNRESOLVED_QUESTIONS.md` (grep, 02:12).
- **Remains:** sponsor's answer to SD-13 — **sponsor**; Phase 8 re-derivation after baseline approval (`Feature_Prioritization.md` §12.8) — PR; add SD-13 to UNRESOLVED_QUESTIONS — **PM-1**.
- **Re-review:** after SD-13.

### RT-OBJ-019 — Developer-verification countries conflict (Brazil) (Low)

- **Objection:** our files name four first countries, Google's page (as fetched) three.
- **Response:** ACCEPTED partly. **Status now: OPEN** (IR-07; this file had counted the conflict note as a partial fix).
- **Evidence (checked):** `13_ROADMAP/Release_Strategy.md` l.83 (fetched summary names Indonesia, Singapore and Thailand; team7 names Brazil too) and l.183 RS-Q8 "Is Brazil among the first enforcement countries?" — no re-read recorded.
- **Remains:** read both Google pages in full and settle — **RD release manager**, before the first public release.
- **Re-review:** no.

### RT-OBJ-020 — Monetisation rows counted in T0 (Low)

- **Objection:** payment rows inflate the T0 count.
- **Response:** ACCEPTED and fixed. **Status now: CLOSED.**
- **Evidence (checked):** `Feature_Prioritization.csv`: 45 rows "OUT OF CURRENT SCOPE" (recount), outside every release count.
- **Remains:** none.
- **Re-review:** no.

### RT-OBJ-021 — Copies of deliverables outside the project tree (Low)

- **Objection:** test inventory and baseline exist in several places.
- **Response:** ACCEPTED partly. **Status now: PARTLY CLOSED.**
- **Evidence (checked):** the master is now in the tree: `04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv` with `Registry_Source_Manifest.csv` (IR-07 §4: identical SHA-256). Canonical `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory.csv` and `Protocol_Transfer_Matrix.csv` are header-only (0 data rows, unchanged since 18 Nov 09:16) beside their `_staging` files (1,151 and 78 rows) (recount).
- **Remains:** promote or formally declare the staging files canonical; canonical-path rule in `Deliverables_Map.md` — **PM-1**.
- **Re-review:** no.

## 4. Missing features (Red_Team_Missing_Features.csv)

| ID | Feature | Disposition now | Evidence (checked 02:10) | Next step and owner |
|---|---|---|---|---|
| RTF-0001 | Skip hash check when adding a torrent | STAGED: master row S-0077, P2 R3 | master notes; `Feature_Prioritization.csv` | None until R3 scheduling (criteria and tests then, D-083 (2)) |
| RTF-0002 | Torrent content layout on add | STAGED: S-0078, P2 R3 | same | same |
| RTF-0003 | Stop condition on add | STAGED: S-0079, P2 R3 | same | same |
| RTF-0004 | Captive-portal network state | STAGED: S-0080, P2 R3 | same; behaviour already in `System_Architecture.md` §8.2 | PR: confirm the link to FR-333 |
| RTF-0005 | DPI-circumvention transport (ByeDPI-type) | EXCLUDED pending the sponsor (class (a), D-082 (2)) | `Red_Team_Missing_Features.csv` notes; `Circumvention_Exclusions.md` §2 | Sponsor: SD-04 (Board recommends OUT) |
| RTF-0006 | Update signed with the same key as the installed copy | NARROWED (D-083 (1), D-085); not a new row | CSV row 7; `Feature_Prioritization.md` l.637 | PR: add as an acceptance criterion of NFR-COMP-06 / FR-294 |

## 5. Objections not closed, with owner

All objections not CLOSED (14). Only RT-OBJ-019 is OPEN.

| Objection | Status | What is open | Owner |
|---|---|---|---|
| RT-OBJ-001 (Critical) | PARTLY | Phase 4 exit NOT MET on §21 condition 2 (Tier 2); closes only with SD-12 | Sponsor (SD-12); Board BD-01 |
| RT-OBJ-003 | PARTLY | Census against the ≈245 estimate | CB, PR |
| RT-OBJ-004 | PARTLY | 4 overlaps (B-0579, C-0062, C-0142, C-0206) in wording | CB |
| RT-OBJ-005 | PARTLY | Red Team report text "never reviewed" | RT-1 |
| RT-OBJ-007 | PARTLY | 13 T0 exceptions until DT-001 | Sponsor (DT-001) |
| RT-OBJ-010 | PARTLY | Per-row legal class; IR7-02; IR7-06; IR7-09; counsel | Team P, CB, PR, screen team; sponsor (SD-03) |
| RT-OBJ-011 | PARTLY | 4 P1 facet cases; P2–P4 when scheduled | CQO / Team K |
| RT-OBJ-013 | PARTLY | Device spikes S6–S8; overlay text | Sponsor; AR / UX lead |
| RT-OBJ-014 | PARTLY | OkHttp OT-1…OT-6 | AR |
| RT-OBJ-016 | PARTLY | NOT INVESTIGATED searches; RTF-0006 criterion; RTF-0005 ruling | Discovery lead / RT-2; PR; sponsor (SD-04) |
| RT-OBJ-017 | PARTLY | A-0001, C-0090; B-0215 / B-0223 rows | CB |
| RT-OBJ-018 | PARTLY | SD-13 answer; Phase 8 re-derivation after baseline approval | Sponsor; PR; PM-1 |
| RT-OBJ-019 | **OPEN** | Re-read Google pages; settle Brazil | RD release manager |
| RT-OBJ-021 | PARTLY | Canonical test inventory and protocol matrix | PM-1 |

Sponsor-only residues of CLOSED objections (not counted as open): DT-002 (RT-OBJ-002); SD-06 and SD-10 (RT-OBJ-009).

## 6. Proposed changes to other files (not edited here)

| File | Change | Objection |
|---|---|---|
| `05_RED_TEAM/Red_Team_Report.md` (RT-1) | Amend RT-OBJ-005 heading and text ("never reviewed"); note 775 → 774 (D-091) | 005, 002 |
| `04_MASTER_FEATURE_DATABASE/Minimum_Baseline.md` (CB) | l.60: "condition 2 fails (Tier 1 audits incomplete)" → "condition 2 fails (Tier 2 not audited; Tier 1 complete)" (IR-07 IR7-03); QC §4 "775" → 774 | 001, 002 |
| `PROJECT_CONTROL/UNRESOLVED_QUESTIONS.md` (PM-1) | Add the outside-reviewer question (SD-13) | 018 |
| `/home/claude/project/SPIKES/DEVICE_SPIKE_REQUESTS.md` (RD) | Add the D-083 (3) note: the sponsor is never asked to install an unreviewed build before R0 | 013 |
| `08_PRODUCT_REQUIREMENTS/Non_Functional_Requirements.md` / `Functional_Requirements.md` (PR) | RTF-0006 as an acceptance criterion of NFR-COMP-06 / FR-294 | 016 |
| `PROJECT_CONTROL/BATCH_REPORTS/` | A re-check of this refresh by a reviewer other than its authors (§15) | all |

## Correction log

| Date | By | Change | Reason |
|---|---|---|---|
| 2026-11-19 | Board secretary with PM-1 | Whole file refreshed to the state after Phases 3–4, D-088…D-093 and IR-07: every objection's status, evidence (re-opened and re-counted 02:05–02:15) and remains rewritten; statuses now CLOSED 7 / PARTLY 13 / OPEN 1 (was 6 / 11 / 4); 775 → 774; RTF table updated (RTF-0001…0004 staged as S-0077…S-0080); old 20:15 count note removed (its figures are superseded) | IR-07 finding IR7-05 (`Final_Independent_Review_2.md` §2.2, §3) |
| 2026-11-19 | PM-1 | RT-OBJ-001 evidence: draft baseline 1,267 → 1,271 (IR7-01); RT-OBJ-006 evidence: class F count (918) → (915) (IR7-01). Old values were current as of 2026-11-18 | Final_Independent_Review_3.md §3 rows 4–5 (IR8-04) |
