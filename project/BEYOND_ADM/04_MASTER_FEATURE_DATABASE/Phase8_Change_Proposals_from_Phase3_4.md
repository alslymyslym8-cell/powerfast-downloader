# Phase 3/4 Effects on Phase 8 — Proposed Changes for the PR Owner (applied under D-088)

| Header | Value |
|---|---|
| Phase | 3–4 → 8 |
| Owner role | CB with the CQO, for PR; applied by PR with the consolidation team |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `PROJECT_CONTROL/FEATURE_REGISTRY.csv`; `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv`; `master_overrides.csv`; Decision_Log D-088 |
| Limits | The proposals below were applied by PR on 2026-11-18 under Board ruling D-088; the Phase 8 files carry the change (Feature_Prioritization.md §18, Functional_Requirements.md correction log D-088) |

**ملخص عربي.** قائمة التغييرات التي اقترحتها المرحلتان 3 و4 على ملفات المرحلة 8، وقد طُبّقت كلها بعد قرار المجلس D-088: نزلت ثلاث ميزات من P0 إلى P1 لأن الدليل أثبت أنها ليست في ADM، وبقيت قنوات الإشعارات وقارئ الشاشة وفحص التحديثات في P0 بالقاعدة 8، وأعيد ترتيب الصفوف التي تغيّر مستواها، وتبعت حالات الدليل القائمة الرئيسية، ودخلت 13 صفاً من استثناءات T0 قائمة التجميد، ورُتّبت الصفوف الـ99 المقبولة.

**Status: APPLIED by PR under Board ruling D-088 (2026-11-18).** Each item shows the Phase 8 entry before → after (priority · release · FR).

## 1. P0 effects of the five leftover re-tiers (and C-0475)

| Row | F- ID | Tier now | Phase 8 before → after | Decision |
|---|---|---|---|---|
| B-0579 | F-MED-0208 | T1 | P0 · R1a (MVP core: engine, j · FR-167 → P1 · R2 (build plan Phase 2:  · FR-172 | P0 → P1 (rule 6); the ADM "Open" action stays P0 in C-0082 |
| C-0062 | F-UIX-0056 | T1 | P0 · R1a (MVP core: engine, j · FR-197 → P1 · R2 (build plan Phase 2:  · FR-215 | P0 → P1 (rule 6); tap on a finished item stays P0 in C-0123 |
| C-0142 | F-UIX-0233 | T1 | P0 · R1a (MVP core: engine, j · FR-222 | stays P0 by rule 8: targetSdk 36 posts no notification without a channel (R1a notifications) |
| C-0206 | F-UIX-0326 | T1 | P0 · R1a (MVP core: engine, j · FR-232 → P1 · R2 (build plan Phase 2:  · FR-237 | P0 → P1 (rule 6); Material You stays P0 in C-0212 |
| C-0467 | F-AOS-0016 | T4 | P0 · R1a (MVP core: engine, j · FR-294 | stays P0 by rule 8: accessibility principle (PRD §4, §18) |
| C-0475 | F-AOS-0033 | T2 | P0 · R1a (MVP core: engine, j · FR-294 | stays P0 by rule 8 (R1 self-updater); tier T1 → T2 |

## 2. Other tier changes

| Row | Old → new tier | Phase 8 before → after |
|---|---|---|
| A-0145 | T1 → T2 | P1 · R2 (build plan Phase 2:  · FR-019 → P2 · R3 (build plan Phase 3:  · FR-021 |
| A-0202 | T1 → T3 | P1 · R4 (build plan Phase 4:  · FR-351 → P2 · R4 (build plan Phase 4:  · FR-352 |
| A-0203 | T1 → T3 | P2 · R4 (build plan Phase 4:  · FR-352 → P4 · Unscheduled (P4: experim · FR-030 |
| A-0239 | T1 → T2 | P1 · R2 (build plan Phase 2:  · FR-037 → P2 · R3 (build plan Phase 3:  · FR-044 |
| A-0371 | T1 → T2 | P1 · R2 (build plan Phase 2:  · FR-058 → P2 · R3 (build plan Phase 3:  · FR-063 |
| A-0416 | T1 → T3 | P1 · R4 (build plan Phase 4:  · FR-066 → P2 · R4 (build plan Phase 4:  · FR-071 |
| A-0418 | T1 → T3 | P1 · R4 (build plan Phase 4:  · FR-066 → P2 · R4 (build plan Phase 4:  · FR-071 |
| B-0288 | T1 → T3 | P1 · R4 (build plan Phase 4:  · FR-144 → P2 · R4 (build plan Phase 4:  · FR-365 |
| B-0441 | T1 → T2 | P1 · R3 (build plan Phase 3:  · FR-160 → P2 · R3 (build plan Phase 3:  · FR-164 |
| B-0449 | T1 → T2 | P1 · R3 (build plan Phase 3:  · FR-160 → P2 · R3 (build plan Phase 3:  · FR-164 |
| B-0452 | T1 → T2 | P1 · R3 (build plan Phase 3:  · FR-160 → P2 · R3 (build plan Phase 3:  · FR-164 |
| B-0454 | T1 → T2 | P1 · R3 (build plan Phase 3:  · FR-160 → P2 · R3 (build plan Phase 3:  · FR-164 |
| R-0078 | T4 → T1 | P2 · R4 (build plan Phase 4:  · FR-308 → P1 · R4 (build plan Phase 4:  · FR-385 |
| A-0152 | T2 → T4 | P2 · R3 (build plan Phase 3:  · FR-029 |
| C-0407 | T0 → T4 | P1 · R2 (build plan Phase 2:  · FR-282 → P2 · R3 (build plan Phase 3:  · FR-290 |

Applied: rule 6/7 re-run on each row (T2/T3 → P2, T3 low → P4, T1 → P1); C-0407 re-tiered by D-088 (1).

## 3. Status changes (155 + 4 after D-088), of which 15 were P0

Applied: `Feature_Prioritization.csv` column `evidence_status` (and `tier`) now follows the master for every row (154 status and 21 tier values changed, each noted in `rationale`). Full list: `/home/claude/work/p34/status_changes.csv` and `/home/claude/work/d088/status_changes_d088.csv`.

## 4. T0 rows without admissible ADM evidence

Board ruling D-088 (1): 8 recorded only (out of scope or not a feature), 13 recorded exceptions, C-0407 re-tiered. Applied: the 13 exceptions (A-0269, A-0271, A-0272, ADM-0551, ADM-0552, C-0452, C-0453, A-0156, A-0157, B-0355, C-0013, C-0063, C-0151) are on the R1a weak-evidence freeze list (Feature_Prioritization.md §18.3).

## 5. New rows for prioritisation

Applied: the 107 accepted rows (S-0001…S-0107) were prioritised under the normal rules: P2 67, P1 20, P4 15, EXCLUDED (access-control circumvention) 3, EXCLUDED (non-goal) 2. Each prioritised row maps to one FR; every new P1 row has a test case. RTF-0006 is not a row (criterion of NFR-COMP-06 / FR-294, D-085); RTF-0005 stays EXCLUDED pending the sponsor (SP-A).

## Creation note

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Created: list of Phase 8 effects for the PR owner | IR4-01 (Final_Independent_Review_Phases_1_10.md); Research_Standards §2, §3, §4, §11, §27; D-079…D-087 |

## Correction log — Board ruling D-088 (Consolidation team with the PR owner, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | All items applied by PR under D-088; table columns now show before → after | D-088 (1)–(6); scripts /home/claude/work/d088/ (step1_accept.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-091 (PR with the consolidation team, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after Board ruling D-091: 8 dossier proposals accepted as master rows S-0100…S-0107 (S-0107 class (a), EXCLUDED); 22 found_in additions, 7 found_in removals or relabels, 9 rewordings from the corrected dossiers DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 (VR-B2, VR-C2); ODM-0859 T1 → T2; 11 statuses re-derived; dossier tables re-parsed (6-column result tables); counts re-computed on 2,845 master rows; comparison columns now show the state before D-091 | D-091 (1)–(4); scripts /home/claude/work/d091/ (step1.py, build_registry.py, derive_status.py, write_docs.py) |
