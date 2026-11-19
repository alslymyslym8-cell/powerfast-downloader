# Final Check — Phases 8, 9 and 10 after correction round 2 (download-module fast track)

| Field | Value |
|---|---|
| Phase | Final independent check of Phase 8 (Product Requirements), Phase 9 (System Architecture) and Phase 10 (Development and Testing Roadmap) after correction round 2. Fast track D-075, download module only |
| Reviewer | IR-03 (Independent Reviewer). A fresh agent. It wrote none of the reviewed files and took no part in the first review (IR-02), the re-review (IR-01), correction round 1, the alignment pass or correction round 2 |
| Date | 2026-11-18 (work 11:50–12:35 Asia/Aden) |
| Status | Reviewer's report (complete). Recommendations only: the Board decides each gate, then the sponsor (Research_Standards §27, D-007). Nothing here is a Board or sponsor decision |
| Reviewed | `08_PRODUCT_REQUIREMENTS/*` (FR file and FP CSV re-checked after the lead's fixes at 11:50); `09_SYSTEM_ARCHITECTURE/*` (markers, FR trace for FR-032/108/116); `13_ROADMAP/*` (all four files, Correction log of Development_Roadmap); `12_TESTING/Testing_QA_Plan.md` (incl. "Test design status (correction round 2)") and `Quality_Acceptance_Standards.md`; `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` (11:49); `PROJECT_CONTROL/Overnight_Open_Decisions.md`; `00_GOVERNANCE/Decision_Log.md` D-073…D-076 |
| Baseline for status | `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Re_Review.md` (IR-01): N-1…N-15 and F-1…F-21 |
| Method | Python read-only (`python3 -I`, scripts in `/tmp/ir03`, outside the project tree): parsed all 381 FR blocks and their acceptance criteria; parsed the test inventory; rebuilt criterion→case links from the case `origin_source_ids`/`notes` ("criterion k"); random samples with fixed seeds (P0: `random.Random(20261121)`, 40 of 330 row-named P0 criteria; P1: `random.Random(20261149)`, 15 of 243 active cases linked to P1 FRs); recomputed release counts from the FP CSV and FR/ADR placement from Dependency_Map §9; grep across 08–13 for excluded topics and approval wording. Every sampled case was read in full (preconditions, steps, expected result) |
| Limits | Sample-based grading by one reviewer. No web source, no device, nothing executed. Standing disclosure (§15): reviewer and authors run on the same underlying model; the project controller writes all briefs. No reviewed file was edited |


> **Count note — Board ruling D-091 (2026-11-18), final sync:** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107); draft baseline 1,267; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,138 test cases (787 active). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## ملخص عربي

راجعتُ جولة التصحيح الثانية. **حالات الاختبار تحسّنت فعلاً:** في عينة عشوائية من 40 معيار قبول P0 كانت 38 حالة «جيدة» (خطوات محددة، قياس، وحدّ نجاح رقمي) و2 «جزئية» ولا شيء «ضعيف» — مقابل 3 جيدة من 32 في المراجعة السابقة. ملف CSV سليم (1,099 صفاً، 13 عموداً، معرّفات فريدة، 0 حالة بالقالب العام). أما P1 فأضعف: من 15 حالة عيّنة 4 جيدة و8 جزئية و3 ضعيفة، والضعف كله في الحالات القديمة المشتركة «facet»؛ وادعاء «187 من 200» مبالغ فيه قليلاً (4 متطلبات P1 ليس لها إلا حالات facet عامة). **المرحلة 10:** خريطة الاعتمادات أصبحت تشمل ADR-018 و ADR-019 (19 من 19)، و FR-032 مربوط بـ ADR-019، و FR-108/FR-116 بـ ADR-018، في المرحلتين 9 و 10؛ والأرقام أعيد حسابها وتطابق CSV. حُذف العمل الأمني المستبعد من وثائق المرحلة 10، إلا بقية واحدة: «مراقبة متاجر الطرف الثالث بحثاً عن نسخ معدّلة» ما زالت في Release_Strategy §2.2 مع أن سجل التصحيح يقول إنها حُذفت. لا ادعاء بموافقة صاحب المشروع على ما لم يوافق عليه، والعلامة «provisional — overnight decision … awaiting the sponsor» موجودة 78 مرة في ملفات المرحلتين 8–9 وفي كل نص متطلب طُبّق فيه قرار ليلي. **أهم ما بقي:** الوثائق لم تُزامَن مع إعادة كتابة الاختبارات — ملخص المرحلة 8 وخطة الاختبار وفحص خروج المرحلة 10 ما زالت تقول «299 حالة مؤقتة» و«1,084 حالة»، بينما قسم حالة التصميم في آخر خطة الاختبار يقول 330/330، و Quality_Acceptance_Standards و Overnight_Open_Decisions يقولان «متحقق» بأرقام قديمة؛ و11 حالة جديدة غير مذكورة في مراجع اختبار متطلباتها. توصيتي (القرار للمجلس ثم لصاحب المشروع): المرحلة 8 «مقبولة بشروط»، المرحلة 9 «مقبولة بشروط»، المرحلة 10 «مقبولة بشروط» — وكلها مؤقتة بانتظار صاحب المشروع، ولا تسري قبل حكمه على D-075.

## 1. Status of the re-review findings

Status vocabulary as in IR-01: CLOSED (defect removed, no residue found), PARTLY CLOSED (corrected in part or with a material residue), OPEN.

### 1.1 New findings of the re-review (N-1…N-15)

| # | Sev. (IR-01) | Status now | Evidence |
|---|---|---|---|
| N-1 Test cases restate criteria | HIGH | **PARTLY CLOSED** (substance closed for P0) | CSV parses: 1,099 rows, all 13 columns, 1,099 unique IDs, 805 PLANNED / 294 RETIRED. 0 active cases start with the generic template; 0 notes say "Steps are generic"; 0 groups of active cases with identical steps. All 330 row-named P0 criteria link to ≥ 1 active case (314 to a round-2 design, 13 to an older specific case, 3 to an older scoped facet case that does test them: FR-085.2, FR-269.1, FR-280.1). Random sample of 40 P0 criteria: **38 GOOD, 2 PARTIAL, 0 POOR** (§2.1). Residues: P1 sample 4 GOOD / 8 PARTIAL / 3 POOR (§2.2); "187 / 200 P1 FRs with a real design" counts 4 FRs (FR-041, FR-087, FR-168, FR-283) whose only cases are older generic "Scope:" facet cases (my count: 183 specific + 13 OUTLINE + 4 facet-only); 11 new cases TC-01089…TC-01099 are not cited in their FR's "Test reference" (FR-001, -003, -006, -032, -048, -073 ×2, -082, -167, -177, -232); the coverage wording across Phases 8–10 contradicts the rewrite (NF-1) |
| N-2 Excluded security work in Phase 10 | HIGH | **PARTLY CLOSED** | Signed manifest, offline/pinned keys, signed plug-in repository, signed pack/rule manifests, fuzzing: gone from all five Phase 10 files except as "removed / not built / DEFERRED" statements (grep, §4). TC-00575 no longer cited for NFR-SAF-04 (now TC-01083). **Residue:** Release_Strategy §2.2 channel row 4 "Monitoring of third-party catalogues for tampered copies — Continuous" (and §2.1 "Monitor, do not rely on"), although the Correction log item 8 lists "monitoring of third-party catalogues" as removed from Release_Strategy (NF-2) |
| N-3 ADR-018/019 missing from the map | HIGH | **CLOSED** | Dependency_Map §9: 381 distinct FR rows (Python), ADR-018 on 5 FRs (FR-103, -108, -116, -128, -132), ADR-019 on 193; every ADR-001…ADR-019 appears in §9. FR-032 row: ADR-001…005 + ADR-019, S16 silent-SOCKS defect → SR-7, RT-1, TC-00608, NFR-PRIV-08; ON-3 dropped. FR-108 / FR-116 rows: ADR-008, ADR-018, ADR-019, with the OD-6 marker. Phase 9 agrees: System_Architecture §13.1 lists FR-032 → ADR-019, FR-108 and FR-116 → ADR-018; FR-108 criterion cites "ADR-018 option A" |
| N-4 Phase 10 not re-synced to Phase 8 | MEDIUM | **CLOSED** (for Phase 8 figures) | Recomputed from FP CSV: R1 498 = 491 P0 + 7 P3, 92 FRs; R2 1,399; R3 488 = 427 P2 + 61 P1; R4 184; R5 29; R5+ 68; Unscheduled 90 — all equal Development_Roadmap §2. "17 of 17", "347 of 347", ON-13 gone (grep). New staleness from the same round's test rewrite is NF-1, not N-4 |
| N-5 Mechanical inheritance | MEDIUM | **PARTLY CLOSED** | FR-373 now: ADR-001, ADR-005, S6/S8/S9/S18 (no updater edges); FR-318: S2 device part, X2, RT-11. Innovation and category edges are not hand-reviewed (stated in Dependency_Map §9.1 rule 9 and exit condition (2)). Spot check of 7 random rows found weak edges: FR-275 Website permissions (C6) has no ADR-008 although site permissions are WebView behaviour; FR-322 Sneakernet (removable storage) has ADR-004 only, no ADR-006; FR-333 captive-network guard has no `net`/ADR-019 edge (NF-4) |
| N-6 P2–P4 exit gaps shown as met | MEDIUM | **PARTLY CLOSED** | FP §7 now "Not met in substance" (and lists P2–P4). But Quality_Acceptance_Standards §5 (l.85) "Every feature has tests" still reads "Met for P0 and P1; partly met overall" with the 1,084-case figures; no question to the sponsor on deferring P2–P4 criteria/tests appears in `Overnight_Open_Decisions.md`. 81 P2/P3/P4 FRs still have no case (31 P3, 28 P2, 22 P4) — disclosed |
| N-7 Spike scope not put to the sponsor (F-12) | MEDIUM | **OPEN** | `SPIKES/SUMMARY.md` (10:40) and `DEVICE_SPIKE_REQUESTS.md` (10:29) unchanged; S1/S3 still ask for "a test build"; no Decision_Log entry. D-076 still records the scope of (c) as "PM-1's reading, for sponsor review" |
| N-8 Phase 10 headers lack entry condition | MEDIUM | **CLOSED** | "Entry condition not met" present in all five Phase 10 files (grep: 1 each) |
| N-9 Overnight decisions written as settled | MEDIUM | **CLOSED** | 78 OD-specific markers "provisional — overnight decision OD-n awaiting the sponsor" in Phase 8–9 (+ UI/QAS) files (75 in 08–09, 3 in 11–12), 19 in 13. Every requirement that carries an OD choice has the marker: NFR-DATA-03 (OD-1, "replaced exact byte accounting"), NFR-COMP-06 (OD-4), NFR-SAF-01 (OD-7), FR-070/357/358 (OD-8), FR-115 (OD-3), FR-108/116 (OD-6), FR-117/278/356 (OD-7), X-7. The sponsor has still not ruled (condition, not a defect) |
| N-10 Unmeasured timelines | LOW | **CLOSED** | Development_Roadmap §5 and exit check label 90–116 / 52–66 weeks as unmeasured build-plan estimates; E1 uses current scope; no calendar date |
| N-11 Correction evidence not stored | LOW | **OPEN** | `PROJECT_CONTROL/EVIDENCE_STORE/` holds only `Evidence_Manifest.csv` (09:16) |
| N-12 Stale FR range in Phase 9 headers | LOW | **CLOSED** | SA "Inputs used" now says FR-001…FR-347 was the round-1 file and §13.1 was re-run on FR-001…FR-381; Arabic summary says FR-381 |
| N-13 CSV field inconsistencies | LOW | **PARTLY CLOSED** | A-0407: priority "EXCLUDED (non-goal)", scope_status "EXCLUDED", release "Not scheduled", no FR (CSV). B-0215 (Safe Browsing part DEFERRED) and B-0223 (filter part R2) are still single IN SCOPE rows whose split lives only in `rationale` |
| N-14 Arabic summary overstated D-012 | LOW | **CLOSED** | Release_Strategy Arabic summary: «افتراض عمل أولي سجّله D-012، وليس قراراً نهائياً»; `MANAGE_EXTERNAL_STORAGE` exception nuance added |
| N-15 Environment by category | LOW | **CLOSED** | Round-2 cases use E1–E9 by what is measured (E4 158, E2 110, E3 ~150, E9 usability); TC-00705 is now "E3 Rig lab" |

**N count: 8 CLOSED (N-3, N-4, N-8, N-9, N-10, N-12, N-14, N-15); 5 PARTLY CLOSED (N-1, N-2, N-5, N-6, N-13); 2 OPEN (N-7, N-11).**

### 1.2 First-review findings (F-1…F-21)

IR-01 left 15 CLOSED, 3 PARTLY CLOSED, 3 OPEN. Changes since then:

| # | IR-01 status | Status now | Evidence |
|---|---|---|---|
| F-1, F-4…F-7, F-9…F-11, F-13…F-19 | CLOSED | **CLOSED** (no regression found) | FP CSV still 2,847 unique `our_id`; priority counts unchanged (P0 492, P1 1,525, P2 543, P3 106, P4 90, 91 not prioritised); every FR TC- reference (629) exists and none is RETIRED; FR-083/110/194/242 now cite TC-01085…TC-01088 instead of the four retired cases |
| F-2 Criteria for every feature | PARTLY CLOSED | **PARTLY CLOSED** | Unchanged: P2–P4 FRs keep provisional category-level criteria (e.g. FR-044) |
| F-3 Tests for every feature | PARTLY CLOSED | **PARTLY CLOSED** (much improved) | See N-1; 81 P2–P4 FRs without a case |
| F-8 Excluded security residue | PARTLY CLOSED | **PARTLY CLOSED** | See N-2 (one residue) |
| F-12 Spike scope | OPEN | **OPEN** | See N-7 |
| F-20 S16 mirror runs record | OPEN | **OPEN** | `SPIKES/X6_multi_mirror/mirror_runs.csv` 10:32, unchanged |
| F-21 BD-06 §24 coverage check | OPEN | **OPEN** (disclosed) | NFR header: "The Chief Architect's §24 coverage check (BD-06) has not taken place" |

**F count: 15 CLOSED, 3 PARTLY CLOSED (F-2, F-3, F-8), 3 OPEN (F-12, F-20, F-21).**

## 2. Test designs

### 2.1 P0 sample — 40 of 330 row-named criteria (seed 20261121)

Grades: GOOD = steps exercise what the criterion requires and the pass condition is measurable; PARTIAL = tests part of it or the pass condition is vague; POOR = does not test it, or no test design.

| # | Criterion | Case(s) | Grade | Note |
|---|---|---|---|---|
| S1 | FR-246.4 FAT32 limit refused before start | TC-00981 | GOOD | 4.5 GB on FAT32; 0 body bytes, no partial file |
| S2 | FR-082.2 open-with chooser for http/https | TC-00725 | GOOD | |
| S3 | FR-110.3 Clear cookies, history, cache | TC-01086 | GOOD | Counts > 0 before, 0 after; server sees no old cookie (replaces POOR TC-00209) |
| S4 | FR-192.2 HTTP + torrent in one list; filter | TC-00880 | GOOD | |
| S5 | FR-293.1 ADM intent API parity | TC-01042 | GOOD | Side-by-side diff with ADM; 0 rig requests before confirmation |
| S6 | FR-033.2 UA presets | TC-00665 | GOOD | Byte-for-byte UA at rig; running task keeps UA |
| S7 | FR-179.4 Re-check before build (B-0653) | TC-00869 | GOOD | Evidence-closure case, fits the criterion |
| S8 | FR-032.1 Proxy leak test | TC-00055, TC-00608 | GOOD | Every transport; 0 direct connections; wrong password, proxy down |
| S9 | FR-001.3 Minimum segment size | TC-00618 | GOOD | Boundary fixtures 1.99/2.0/2.01 MiB |
| S10 | FR-082.5 Link handler toggle | TC-00728 | GOOD | |
| S11 | FR-073.2 Start vs Add | TC-00715 | GOOD | |
| S12 | FR-193.5 File missing | TC-00887 | GOOD | |
| S13 | FR-192.3 Single list + drawer toggle | TC-00881 | GOOD | |
| S14 | FR-074.1 Manual reorder changes start order | TC-00137 | **PARTIAL** | Older case: scripted queue with priorities and kill/reboot; never performs drag, move up/down or to top/bottom |
| S15 | FR-073.4 Per-host limit | TC-00716 | GOOD | Per-host sampling each second |
| S16 | FR-281.1 25 error/status messages | TC-01028 | GOOD | 25/25 triggers, both languages, reason code |
| S17 | FR-194.1 Drawer filters on 10,000 items | TC-01087 | GOOD | Set difference 0/0 (replaces POOR TC-00313) |
| S18 | FR-199.4 Delete list only / with file | TC-00902 | GOOD | |
| S19 | FR-191.2 Hash rows + compare with clipboard | TC-00878 | GOOD | Includes upper-case hash |
| S20 | FR-292.1 'Complete action using' | TC-01039 | GOOD | |
| S21 | FR-048.4 Force check | TC-00686 | GOOD | Zeroed piece re-downloaded |
| S22 | FR-105.1 Bookmarks and folders | TC-00772 | GOOD | |
| S23 | FR-200.7 Remember settings/folder | TC-00910 | GOOD | |
| S24 | FR-032.3 Per-download proxy | TC-00662 | GOOD | |
| S25 | FR-222.6 Confirmation dialogs | TC-00945 | GOOD | |
| S26 | FR-032.4 Proxy list, switch, password storage | TC-00663 | GOOD | |
| S27 | FR-178.3 Per-link connection type | TC-00864 | GOOD | Per-UID counters, 0 bytes on disallowed network |
| S28 | FR-053.3 Announce within 2 s | TC-00703 | GOOD | |
| S29 | FR-046.1 Torrent completes, piece-hash and SHA-256 | TC-00074 | **PARTIAL** | Older case: piece-hash and re-check, no SHA-256 against a reference; step 2 is "exercise the FR's features" |
| S30 | FR-103.3 Ad-block "outdated" banner | TC-00765 | GOOD | |
| S31 | FR-084.3 Export txt + re-import | TC-00742 | GOOD | |
| S32 | FR-196.2 Start/Change/Add all | TC-00890 | GOOD | |
| S33 | FR-001.2 Segment counts; HTTP/2 multiplex record | TC-00002, TC-01089 | GOOD | TC-01089 fixes IR-01's PARTIAL (HTTP/2 branch) |
| S34 | FR-246.1 Per-task cataloguing checkbox | TC-00978 | GOOD | Minimal but decisive |
| S35 | FR-373.1 Android TV leanback, D-pad, phone→TV | TC-01082 | GOOD | |
| S36 | FR-217.3 Notification statistics | TC-00925 | GOOD | |
| S37 | FR-003.4 Re-check ADM defaults | TC-00626 | GOOD | |
| S38 | FR-085.4 Launcher shortcut and QS tile | TC-00745 | GOOD | |
| S39 | FR-083.7 Duplicate link (see FR-005) | TC-00735 | GOOD | Both routes; applies FR-005 criterion 2 (no longer circular) |
| S40 | FR-294.2 TalkBack tasks; 200 % font | TC-01046 | GOOD | Usability (E9) with 5/5 task success and 0 clipped strings |

**P0 result: 38 GOOD, 2 PARTIAL, 0 POOR** (IR-01's sample: 3 GOOD, 1 PARTIAL, 28 POOR). Both PARTIAL items are older cases that round 2 did not touch. Common weakness (not grade-changing): many preconditions repeat a long rig boilerplate paragraph; several thresholds point to PS rows that are still "fixed after Sx" (disclosed).

### 2.2 P1 sample — 15 of 243 active cases linked to P1 FRs (seed 20261149)

| # | Case → FR | Kind | Grade | Note |
|---|---|---|---|---|
| Q1 | TC-00457 → FR-273 Certificates | older facet | **POOR** | Tests permissions and privacy storage; never touches per-task/per-site "ignore SSL errors", its warning or log |
| Q2 | TC-00710 → FR-062 torrent options | round 2 | PARTIAL | PeX and part-file deletion measurable; DHT tuning, seed/share mode "as labelled" |
| Q3 | TC-01053 → FR-298 System DownloadManager | round 2 | PARTIAL | Metered only; roaming and destination limits not exercised |
| Q4 | TC-01079 → FR-366 Save page offline | round 2 | GOOD | |
| Q5 | TC-00794 → FR-112 Bookmarks/history actions | round 2 | GOOD | +6 tabs, 4 bookmarks, 3 background tabs |
| Q6 | TC-00820 → FR-138 Reader view | round 2 | PARTIAL | "Pass: as labelled" for five functions |
| Q7 | TC-01076 → FR-362 Metadata, chapters, lyrics | round 2 | GOOD | Read-back with ffprobe/mutagen against the edits |
| Q8 | TC-00810 → FR-128 Hosts ad block | round 2 | PARTIAL | Import/export diff and delete-all measurable; rest "as labelled" |
| Q9 | TC-00793 → FR-111 Tabs | round 2 | PARTIAL | Limit and kill measurable; nine actions "as labelled" |
| Q10 | TC-00446 → FR-265 Backup | older facet | PARTIAL | Full export/import and secret scan; no selective restore, schedule or password case |
| Q11 | TC-00120 → FR-060 Torrent settings | older facet | **POOR** | Criterion asks one scripted case per setting; steps say "exercise the FR's features (…and 7 more)"; no setting's effect is checked |
| Q12 | TC-00130 → FR-069 Cross-device | older facet | **POOR** | Generic provider/sandbox steps; no export-import-continue with offsets and SHA-256 |
| Q13 | TC-00832 → FR-149 HLS AES-128 etc. | round 2 | GOOD | |
| Q14 | TC-00376 → FR-224 Notification content | older facet | PARTIAL | Fields/actions tested; network-wait and retry-wait reasons not |
| Q15 | TC-00603 → FR-009 Resume | older (spike defect) | PARTIAL | A good FR-003/FR-010 case; for FR-009 it covers only "never loops" |

**P1 result: 4 GOOD, 8 PARTIAL, 3 POOR.** Round-2 P1 designs: 4 GOOD, 5 PARTIAL (the PARTIALs are "pass: as labelled" checklists, close to the 13 self-declared OUTLINE cases). Older shared facet cases: 0 GOOD, 3 PARTIAL, 3 POOR. The "Still open" list in Testing_QA_Plan names the 62 facet cases as loose fits; my sample confirms they are the weak part of P1 coverage.

### 2.3 Inventory checks

| Check | Result |
|---|---|
| CSV parses (Python `csv`) | Yes: 1,099 rows, 13 fields in every row |
| IDs unique | Yes: 1,099 distinct `test_case_id` |
| Template cases left | 0 (steps starting "1. Prepare the fixture or device state named…"; notes "Steps are generic") |
| Identical steps among active cases | 0 groups. Identical `expected_result`: 37 groups / 192 cases, all older facet or U4 ADM-parity cases (by design for U4; for the others it shows the facet origin) |
| Four POOR matches of IR-01 | TC-00152, -00209, -00313, -00400 RETIRED with replacement named; FR file now cites TC-01085…TC-01088 |
| FR test references | 629 references, all exist, none RETIRED; 11 new cases (TC-01089…TC-01099) not yet cited by their FRs |
| P0 coverage (Python) | 330 / 330 criteria linked; 314 to a round-2 design, 13 older specific, 3 older facet (adequate) |
| P1 coverage (Python) | 200 / 200 linked; 153 with a round-2 design, 30 with an older specific case, 13 OUTLINE only, 4 facet only (FR-041, FR-087, FR-168, FR-283). Claimed "187 / 200" ≈ 183 by this count |

## 3. Phase 10 §27 exit and ADR governance

| Condition | Finding | Verdict |
|---|---|---|
| Dependency map complete — coverage | 381/381 FRs (Python), ADR-001…ADR-019 all placed, 77 NFRs (as stated), §11 figures reproduce: 362 FRs with an ADR, 276 with a spike, ADR-019 on 193, ADR-018 on 5. "112 FRs on open nodes or pending decisions": my column count of non-empty notes is 114 (includes OD notes such as FR-108), consistent | Met |
| Dependency map complete — correctness | Split FRs reviewed by hand (FR-349/352/360/367/373 corrected, FR-318 fixed). Innovation and category edges still mechanical (NF-4 examples). Disclosed by RD as exit condition (2) | Partly met (disclosed) |
| No unsupported timelines | Only durations are the build plan's, labelled unmeasured, ±30 %, no calendar date; cadences tagged [estimate] or "RD proposal, no source" | Met |
| ADR-019 governs FR-032 | Yes, in Phase 9 (SA §13.1 row: `net` proxy stack, ADR-019) and Phase 10 (Dependency_Map row, with S16 defect 7 → RT-1/TC-00608). FR-032 criterion 1 cites S16 and TC-00608 | Yes |
| ADR-018 governs FR-108 / FR-116 | Yes: SA §13.1 rows → ADR-018; FR-108 criterion cites "ADR-018 option A"; Dependency_Map rows → ADR-018 with OD-6 marker; Dependency_Map §5 FR-116 note "ADR-018 Decision items 1–2" | Yes |
| Development_Roadmap self-check | Says "NOT MET as a whole" and recommends at most "APPROVED WITH CONDITIONS (provisional, sponsor approval pending)"; its test row is now stale (NF-1) | Honest; needs re-sync |

My reading: the two §27 Phase 10 exit conditions are met as written — the map is complete as a map, with every unresolved dependency named as an open node — and the remaining correctness gap is disclosed and can be a condition.

## 4. Excluded security and payment work (08–13)

Grep in all `.md` files of 08_PRODUCT_REQUIREMENTS, 09_SYSTEM_ARCHITECTURE, 10_SECURITY, 11_UI_UX, 12_TESTING, 13_ROADMAP for: signed manifest, pinned key / pinning, fuzz, penetration, licence key, sale, entitlement, Safe Browsing (and in the FP CSV for IN SCOPE rows). 50 hits in 13 files.

| Result | Detail |
|---|---|
| Hits that state removal, deferral or "not a gate" | All hits in PRD (§7 R1/R2 exit notes), FP §5/§9/§10, NFR §12 and NFR-SAF-04/COMP-06, SA §4/§9.7/§13/§14, ADR-008, ADR-015, Database_Design, Testing_QA_Plan L10/§2/NFR-SAF-04 row, QAS §3, Release_Strategy §5/§6, Development_Roadmap §4/§6 and Correction log |
| Hits that schedule excluded work | **None** for signed manifests, pinned keys, fuzzing, penetration testing, licence keys, sales or entitlement |
| Markers where an overnight choice is applied | Present: PRD l.61, FP l.276, NFR-COMP-06, SA §9.7 / §13.4 / §14, ADR-008, ADR-015 (6), Database_Design, Release_Strategy §5/§6, FR-115. 78 OD-specific markers in Phases 8–9 (+UI/QAS) |
| Residue | Release_Strategy §2.2 row 4 "Monitoring of third-party catalogues for tampered copies — Continuous" (anti-tampering, Correction log item 8 says removed) — NF-2 |
| Borderline rows (baseline user features, not our security work) | FP CSV IN SCOPE: A-0265 "Certificate pinning" (P2, R3, FR-044), R-0032 "Host-to-address pinning" (P2, R3), A-0167 "SSH host-key pinning" (P1, R3, FR-028), and "Premium" hoster-account rows (A-0443, A-0434, B-0702, B-0707; user's third-party accounts, not app payment). Not reintroductions, but A-0265 has no scope note — NF-6 |
| B-0215 (Safe Browsing toggle) | FR-115 builds no toggle, with OD-3 marker; CSV row still one IN SCOPE row (N-13 residue) |

## 5. Sponsor approval claims

Decision_Log: D-073 (09:16) approved Phase 0, authorised Phase 1, approved the recommended Author's calls, made business-model comparison out of scope. D-076 (09:33) "Do what you and your team recommend", applied as (a) client decisions, (b) the D-075 fast track, (c) JVM-only throwaway spikes — scope of (c) "PM-1's reading, for sponsor review". D-075 itself remains "Author's call … for sponsor review".

| Check | Result |
|---|---|
| English approval wording in 08–13 ("sponsor approved", "approved by the sponsor", "sponsor decided/ruled/confirmed/accepted") | 0 hits claiming approval. "Approved" appears only as "approved permission list", "Phase 11 approval" (future), "not sponsor-approved" |
| Arabic (وافق / موافقة / قرر / اعتمد) | Only "موافقة المرحلة 11" (future), user consent in ADR-015, and Release_Strategy's corrected D-012 sentence ("افتراض عمل … وليس قراراً نهائياً") |
| Overnight decisions | All carry "provisional — overnight decision … awaiting the sponsor"; OOD §3 asks the sponsor to confirm the 11 removals |
| D-076 citations | Cited for no-coding-before-Phase-11 and the spike exception; none calls it approval of a gate |

No claim of sponsor approval he did not give was found.

## 6. New findings (this check)

Severity as in IR-01: HIGH = must be corrected before the gate can pass; MEDIUM = correct or have the Board accept explicitly with a reason; LOW = correct when convenient.

**NF-1 (MEDIUM). The test-design rewrite is not reflected anywhere outside the "Test design status" section; the documents now contradict each other.**
- Still saying "299 P0 placeholders / 166 P1" or "not met in substance": FP §7 l.304 and §10 l.359; FR header l.11, §3 l.48, l.5050/5057; Testing_QA_Plan header l.12 (1,084 cases, 794 active), §8 l.209–211, §9.1 l.220, §9.2 W7 l.245; Development_Roadmap exit check l.256 and Correction log l.277.
- Saying "met" or "330 of 330" with stale counts (1,084 / 794 / 467): Quality_Acceptance_Standards l.85; `Overnight_Open_Decisions.md` l.89.
- The "Test design status" section itself says 1,099 / 805 / 294, P0 330/330, P1 187/200.
- So the Board cannot tell from the Phase 8 exit table or the Phase 10 exit check what the true state is. The fix is one consistent statement from the CSV: P0 330 designed, of which 2 of 40 sampled are partial; P1 183 specific + 13 outline + 4 facet-only; P2–P4 81 FRs without cases. The 11 uncited new cases (TC-01089…TC-01099) also need adding to the FR test references.

**NF-2 (MEDIUM). One excluded anti-tampering item remains in Phase 10, and the Correction log says it was removed.** Release_Strategy §2.2 row 4 "Monitoring of third-party catalogues for tampered copies, Continuous" (source BP §9.2), plus §2.1 "Monitor, do not rely on". Development_Roadmap Correction log item 8 lists "monitoring of third-party catalogues" as removed from Release_Strategy §5, §8. *Correction:* remove the row or move it to the sponsor's confirmation list (OOD §3).

**NF-3 (MEDIUM). P1 coverage is weaker than "187 / 200 real designs" suggests.** Sample: 4 GOOD / 8 PARTIAL / 3 POOR. All POOR cases are older shared "Scope:" facet cases (TC-00457 for FR-273, TC-00120 for FR-060, TC-00130 for FR-069), and 4 P1 FRs (FR-041, FR-087, FR-168, FR-283) rely on such cases only. Many round-2 P1 designs pass on "as labelled". This does not block Phase 8 if P1 test completion is made a condition before R2a/R2b test entry, which Testing_QA_Plan §8 already requires.

**NF-4 (LOW). Category-level and innovation edges in the dependency map are still mechanical.** Examples: FR-275 Website permissions has no ADR-008; FR-322 Sneakernet has no ADR-006 (removable storage); FR-333 captive-network guard has no `net`/ADR-019 edge. This is already disclosed and proposed as a condition (Development_Roadmap exit condition (2)).

**NF-5 (LOW). Two older PARTIAL P0 matches were not upgraded.** FR-074.1 ↔ TC-00137 (no reorder operations performed) and FR-046.1 ↔ TC-00074 (no SHA-256 against a reference). Round 2 rewrote only template cases and the 4 POOR + 11 PARTIAL overlap matches; older cases matched to other criteria were not regraded.

**NF-6 (LOW). User-level "Certificate pinning" (A-0265, P2, R3, FR-044) is in scope without a note.** It is a competitor feature (a user pins a host's certificate), not product supply-chain security. Still, with "pinning" excluded elsewhere, a one-line rationale or a place in the sponsor's list would prevent misreading.

## 7. Recommended verdicts (recommendation only; the Board and then the sponsor decide)

Each verdict below is provisional, needs sponsor approval, and has no effect until the sponsor rules on D-075. The entry conditions (Phases 2, 5, 6, 7 not delivered) remain unmet and are disclosed in every header.

| Phase | Recommendation | Reasons | Conditions |
|---|---|---|---|
| **Phase 8** | **APPROVED WITH CONDITIONS (provisional, sponsor approval pending)** | IR-01's only rejection ground was test substance (N-1). P0 test designs are now real (sample 38/40 GOOD, 0 POOR). ID/priority, criteria for P0/P1, the §24 section, OD markers and the A-0407 fix all hold | (1) Re-sync every coverage statement to the CSV (NF-1), including QAS and OOD, and cite TC-01089…TC-01099 in their FRs. (2) Sponsor explicitly accepts deferring P2–P4 row-level criteria and tests until scheduling (N-6, F-2, F-3). (3) Sponsor rules on OD-1…OD-8 and the §9.7 removals. (4) P1 facet-only and OUTLINE cases designed before R2 test entry (NF-3). (5) F-21 (BD-06) done at the Phase 7 gate |
| **Phase 9** | **APPROVED WITH CONDITIONS (provisional, sponsor approval pending)** | No regression; ADR-018/019 govern FR-108/116 and FR-032 consistently in SA §13.1 and the FR texts; markers in place; N-12 closed | Sponsor confirms the §9.7 removals and OD-1…OD-8; F-12/N-7 (spike scope and "test build" requests) put to the sponsor; F-20 record fixed |
| **Phase 10** | **APPROVED WITH CONDITIONS (provisional, sponsor approval pending)** | Both §27 exit conditions are met as written: complete map with ADR-018/019 and named open nodes, and no unsupported timeline. Counts reproduce exactly. Excluded security work is removed except one item (NF-2) | (1) Remove or refer the tamper-monitoring row (NF-2). (2) Update the exit check and Testing_QA_Plan header/§8/§9 to the rewritten inventory (NF-1). (3) Hand review of innovation and category edges before the R1 scope freeze (NF-4, N-5). (4) The 13 open nodes and pending ODs carried into the Phase 11 package. (5) Durations re-estimated from a measured rate at the R1 gate |

If the Board will not attach conditions to a gate whose documents contradict each other on test status (NF-1), the alternative for Phases 8 and 10 is "REJECTED — FURTHER WORK REQUIRED" for a short re-sync only. The substance does not need rework.

## 8. Five most important open items

1. **NF-1:** Coverage statements across Phases 8–10, QAS and OOD contradict the rewritten inventory (299 placeholders vs 330/330; 1,084 vs 1,099 cases); 11 new cases are not cited in their FRs.
2. **Sponsor rulings outstanding:** D-075, OD-1…OD-8 (including OD-1's relaxation of exact byte accounting) and the 11 §9.7 removals. Every gate above depends on them.
3. **N-6 / F-2 / F-3:** 81 P2–P4 FRs have no test case and only provisional criteria. The sponsor has not been asked to accept that deferral.
4. **NF-2:** The tamper-monitoring item is still in Release_Strategy §2.2, contrary to the Correction log.
5. **N-7 / F-12:** The spike-scope question (D-076 (c), "test build" device requests) has still not been put to the sponsor. N-11, F-20 and F-21 also remain open.

## 9. Agent evaluation

Not given here (Research_Standards §26: the evaluator is the owner named in `Agent_Assignments.md`).
