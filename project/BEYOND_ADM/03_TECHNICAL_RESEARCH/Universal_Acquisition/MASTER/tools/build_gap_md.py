# -*- coding: utf-8 -*-
import os, sys, collections, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import *
G = rcsv(M + 'Directive_Gap_Analysis.csv'); Pp = rcsv(M + 'proposed_staging_rows_D105.csv'); T = rcsv(M + 'proposed_test_cases_D105.csv'); C = rcsv(M + 'proposed_release_changes_D105.csv')
v = collections.Counter(g['verdict'] for g in G)
L = ['# Directive Gap Analysis — Universal Acquisition Master Directive and Additional Requirements (D-105 (c))\n',
     '| Field | Value |\n|---|---|\n| Inputs | `00_GOVERNANCE/Directives/Universal_Acquisition_Master_Directive_2026-11-19.txt` and `Universal_Acquisition_Additional_Requirements_2026-11-19.md` (read verbatim); `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (2,970 rows); `Functional_Requirements.md` (FR index parsed with `tools/frparse.py`); `Test_Case_Inventory_staging.csv` (1,151 cases); `Non_Functional_Requirements.md`; the MASTER registries |\n| Method | `tools/directive_items.py` numbers every bullet, numbered item, list entry and rule sentence of the Directive (`§<section>-NN`, rules `§<section>-Rn`) and the ten additional requirements (`AR-01`…`AR-10`, closing rule `AR-11`); `tools/gap_map.py` maps each item to feature rows, NFRs or deliverables; list items (§3, §4, §5, §7) are mapped through the registries; `tools/build_gap.py` assigns the verdict |\n| Date | %s |\n| Status | DRAFT — NOT INDEPENDENTLY VERIFIED; mapping by curated patterns, a reviewer should sample-check rows |\n' % TODAY,
     '**ملخص عربي.** رُقِّم كل متطلب في التوجيه الرئيسي والمتطلبات العشرة الإضافية (%d بنداً) وقُورن بقاعدة الميزات (2,970 صفاً) والمتطلبات الوظيفية والاختبارات. النتيجة: مغطّى %d، مغطّى جزئياً %d، جديد %d. البنود الجديدة لها %d صفاً مقترحاً (S-0108…S-0171) و%d حالة اختبار مقترحة (TC-01152…TC-01233)، ولم يُشغَّل خط الدمج (يقوم به القائد).\n' % (len(G), v['COVERED'], v['PARTIAL'], v['NEW'], len(Pp), len(T)),
     '## 1. Verdict rules\n',
     '| Verdict | Rule |\n|---|---|\n| COVERED | Product capability: at least one active feature row specifically for it, with an FR and an active test case, and no D-105 change needed. Rule/process: an NFR, X-rule or governance file states it. Research deliverable: the named file exists |\n| PARTIAL | Only generic rows cover it (e.g. R-0083 layered detection for one format), or the row lacks an FR/test, is held, unscheduled or in legal review, or D-105 needs it earlier or wider (a proposal is attached) |\n| NEW | No row, rule or deliverable covers it; a proposed row (and, for §19, a proposed test case) is attached |\n',
     '## 2. Totals\n', '| Verdict | Items |\n|---|---|\n' + '\n'.join('| %s | %d |' % (k, v[k]) for k in ('COVERED', 'PARTIAL', 'NEW')) + '\n| **Total** | **%d** |\n' % len(G)]
bt = collections.Counter((g['requirement_type'], g['verdict']) for g in G)
L.append('| Requirement type | COVERED | PARTIAL | NEW |\n|---|---|---|---|')
for t in ('FEAT', 'LIST', 'RULE', 'RES', 'PROC', 'TEST', 'CTX'):
    L.append('| %s | %d | %d | %d |' % (t, bt[(t, 'COVERED')], bt[(t, 'PARTIAL')], bt[(t, 'NEW')]))
L.append('\nTypes: FEAT product capability; LIST an entry of a §3 format/codec list; RULE constraint; RES research or registry deliverable; PROC process; TEST §19 test requirement; CTX context sentence.\n')
L.append('## 3. By Directive section\n')
L.append('| Section | Title | Items | COVERED | PARTIAL | NEW |\n|---|---|---|---|---|---|')
secs = collections.OrderedDict()
for g in G:
    secs.setdefault(g['section'], [g['section_title'], collections.Counter()])[1][g['verdict']] += 1
for s, (t, c) in secs.items():
    L.append('| %s | %s | %d | %d | %d | %d |' % (s, t[:50], sum(c.values()), c['COVERED'], c['PARTIAL'], c['NEW']))
L.append('\n§21 registry fields: every MASTER registry carries the §21 fields that apply (ID, name, category, subcategory, extensions, MIME types, signatures, specification, detection method, dependencies, Android compatibility, authentication, encryption, six capability statuses, test status and evidence, limitations, references, priority, last verification date) plus release, feature_db_ids, fr_ids, test_case_ids, android_notes, licence_of_candidate_library, evidence_class and source_ids. Irrelevant fields are left out per registry (§21 last rule) and the token N/A marks a status that does not apply. §12.1 lists 18 registries while §20.1 lists 17 files: download engines (item 17) and processing engines (item 18) are rows of `MASTER_ADAPTER_REGISTRY.csv` with `engine_type` = Download engine / Processing engine.\n')
L.append('## 4. Additional requirements AR-01…AR-11\n')
L.append('| ID | Verdict | Rows / deliverables | Proposal |\n|---|---|---|---|')
for g in G:
    if g['section'] == 'AR':
        L.append('| %s | %s | %s | %s |' % (g['req_id'], g['verdict'], (g['feature_db_ids'] or g['rules_or_deliverables'])[:90], g['proposal_id']))
L.append('\n## 5. Proposed new feature rows (staging format, not merged)\n')
L.append('`proposed_staging_rows_D105.csv` — %d rows, IDs S-0108…S-0171, feature IDs continuing each domain counter (from Feature_Prioritization.csv, FEATURE_REGISTRY.csv and accepted_staging_rows.csv). Tier T4 (sponsor-requirement gap), evidence class F (requirement, not competitor evidence), status "proposed". The lead runs the merge after a Board ruling.\n' % len(Pp))
L.append('| ID | Feature ID | Feature | Priority | Release | Gap items |\n|---|---|---|---|---|---|')
gp = collections.Counter(g['proposal_id'] for g in G if g['proposal_id'])
for p in Pp:
    L.append('| %s | %s | %s | %s | %s | %d |' % (p['id'], p['feature_id'], p['feature_en'][:110], p['priority'], p['release'].split(' (')[0], gp[p['id']]))
L.append('\n## 6. Proposed release changes of existing rows\n')
L.append('`proposed_release_changes_D105.csv` — %d rows where D-105 places a capability earlier than its current release.\n' % len(C))
L.append('| Row | Feature | Current | Proposed | Reason |\n|---|---|---|---|---|')
for c in C:
    L.append('| %s | %s | %s | %s | %s |' % (c['our_id'], c['feature_en'][:60], c['current_release_phase'].split(' (')[0], c['proposed_release'], c['reason'][:90]))
L.append('\n## 7. Proposed test cases\n')
L.append('`proposed_test_cases_D105.csv` — %d cases TC-01152…TC-01233 covering §19.1 (11), §19.2 (10), §19.3 (15), §19.4 (12), §19.5 (12), §19.6 (7), §19.7 (10 + regression gate) and AR-04, AR-09, AR-10, §16 SSRF; format of Test_Case_Inventory_staging.csv; status PLANNED; notes name the existing cases each one complements.\n' % len(T))
L.append('## 8. NEW items whose capability already has code on a branch\n')
n = [g for g in G if g['verdict'] == 'NEW' and g['code_state_on_branches']]
L.append('%d items are NEW against the feature database but have JVM-tested code on a branch (column `code_state_on_branches`); accepting the proposed rows closes the database gap, the TCs close the test gap.\n' % len(n))
open(M + 'Directive_Gap_Analysis.md', 'w').write('\n'.join(L))
print(len(L))
