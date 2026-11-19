# -*- coding: utf-8 -*-
import os, sys, csv, collections, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import *
def n(f): return len(rcsv(M + f))
G = rcsv(M + 'Directive_Gap_Analysis.csv'); v = collections.Counter(g['verdict'] for g in G)
regs = sorted(f for f in os.listdir(M) if f.startswith('MASTER_') and f.endswith('.csv'))
xl = sorted(f for f in os.listdir(M) if f.endswith('.xlsx'))
md = sorted(f for f in os.listdir(M) if f.endswith('.md') and f != 'README.md')
B = rcsv(M + 'Implementation_Backlog_D105.csv'); bi = collections.Counter(b['implementable'].split(' (')[0] for b in B)
F = rcsv(M + 'MASTER_FORMAT_REGISTRY.csv')
L = ['# Universal Acquisition — MASTER deliverables (D-105 (c)) | مخرجات «الاستحواذ الشامل» الرئيسية\n',
 '| Field | Value |\n|---|---|\n| Decision | Decision_Log D-105 (2026-11-19), placement (c): the 17 master registries, the support matrices, the gap analysis against the 2,970-row feature database and the backlog, with honest statuses |\n| Directive | `00_GOVERNANCE/Directives/Universal_Acquisition_Master_Directive_2026-11-19.txt` (§20 deliverables) and `Universal_Acquisition_Additional_Requirements_2026-11-19.md` (AR-01…AR-10) |\n| Owner | UA research lead (D-105 (c)); code modules belong to the R1a/R1b agents and were only read |\n| Date | %s |\n| Status | DRAFT — NOT INDEPENDENTLY VERIFIED (Research_Standards §15). Merge into the feature database is **not** run here: the lead runs it after a Board ruling |\n| Rebuild | `cd tools && python3 -I build_registries.py && python3 -I build_gap.py && python3 -I build_backlog.py && python3 -I build_xlsx.py && python3 -I build_unsupported_md.py && python3 -I build_gap_md.py && python3 -I build_readme.py` |\n' % TODAY,
 '## ملخص عربي\n',
 'أنشأنا في هذا المجلد كل ما يطلبه البند (ج) من القرار D-105: السجلات الرئيسية السبعة عشر بصيغة CSV، وتحليل الفجوات، وسجل الأعمال المتراكمة، وحالات اختبار مقترحة، وصفوفاً مقترحة لقاعدة الميزات، وسبعة تقارير Excel، وعشر وثائق معمارية وتقارير حالة. **كل حالة دعم مبنية على دليل:** لا توجد أي قدرة «مدعومة بالكامل» لأن أي اختبار وظيفي على جهاز أو مختبر لم يُشغَّل بعد؛ ما اجتاز اختبارات JVM في GitHub Actions على فروع المشروع (محرك HTTP، وحدة الاكتشاف، محلّلات HLS/DASH، منطق المتصفح والتورنت) سُجّل «مدعوماً جزئياً» أو «اكتشاف فقط/تحليل فقط».\n',
 '- السجلات: %d صيغة (%d منها مذكورة في التوجيه و%d إضافة)، %d امتداداً، %d نوع MIME، %d توقيعاً، %d حاوية، %d ترميز فيديو و%d ترميز صوت، %d بروتوكولاً، %d تقنية بث، %d ملف بث، %d تمثيلاً للمقاطع، %d نوع مورد في المتصفح، %d مخطط تشفير، %d نظام DRM، %d صيغة أرشيف، %d فئة متخصصة، %d محوّلاً ومحركاً.' % (n('MASTER_FORMAT_REGISTRY.csv'), sum(f['directive_ref'].startswith('DIR') for f in F), sum(not f['directive_ref'].startswith('DIR') for f in F), n('MASTER_EXTENSION_REGISTRY.csv'), n('MASTER_MIME_TYPE_REGISTRY.csv'), n('MASTER_FILE_SIGNATURE_REGISTRY.csv'), n('MASTER_MEDIA_CONTAINER_REGISTRY.csv'), n('MASTER_VIDEO_CODEC_REGISTRY.csv'), n('MASTER_AUDIO_CODEC_REGISTRY.csv'), n('MASTER_PROTOCOL_REGISTRY.csv'), n('MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv'), n('MASTER_MANIFEST_REGISTRY.csv'), n('MASTER_MEDIA_SEGMENT_REGISTRY.csv'), n('MASTER_BROWSER_RESOURCE_REGISTRY.csv'), n('MASTER_ENCRYPTION_REGISTRY.csv'), n('MASTER_DRM_REGISTRY.csv'), n('MASTER_ARCHIVE_REGISTRY.csv'), n('MASTER_SPECIALIZED_FORMAT_REGISTRY.csv'), n('MASTER_ADAPTER_REGISTRY.csv')),
 '- تحليل الفجوات: %d متطلباً مرقّماً — مغطّى %d، جزئي %d، جديد %d.' % (len(G), v['COVERED'], v['PARTIAL'], v['NEW']),
 '- صفوف مقترحة: %d (S-0108…S-0171)؛ حالات اختبار مقترحة: %d (TC-01152…TC-01233)؛ تغييرات إصدار مقترحة: %d.' % (n('proposed_staging_rows_D105.csv'), n('proposed_test_cases_D105.csv'), n('proposed_release_changes_D105.csv')),
 '- سجل الأعمال: %d قدرة (قابلة للتنفيذ %d، جزئياً %d، غير قابلة %d مع الإجابات الست لـ §23، غير منطبق %d).' % (len(B), bi['Yes'], bi['Partly'], bi['No'], bi['Not applicable']),
 '- لم تُنتَج ثلاثة تقارير لأنها تحتاج نتائج اختبارات غير موجودة: اختبارات الاكتشاف في المتصفح، تقرير مختبر DRM، تقرير الانحدار.\n',
 '## Summary (English)\n',
 'Everything §20 asks for that can hold real, validated content today is here. **No capability is Fully Supported**: no functional test of the Test_Case_Inventory has run on a device or the rig, and no release contains these modules. Capabilities whose code passed JVM tests in GitHub Actions (HTTP engine, `:discovery`, HLS/DASH logic, browser classification, torrent logic) are Partially Supported, or Detection Only / Analysis Only for the resource as a whole. Facts from model knowledge are marked `[K]` and evidence class F and are never used for shipped identification.\n',
 '### Files and row counts\n', '| File | Rows / content |\n|---|---|']
for f in regs:
    L.append('| `%s` | %d |' % (f, n(f)))
for f in ['Directive_Gap_Analysis.csv', 'proposed_staging_rows_D105.csv', 'proposed_test_cases_D105.csv', 'proposed_release_changes_D105.csv', 'Implementation_Backlog_D105.csv', 'STATUS_RECONCILIATION_D105.csv', 'SOURCE_REGISTRY_staging_D105.csv']:
    L.append('| `%s` | %d |' % (f, n(f)))
xs = json.load(open(M + 'tools/_xlsx_state.json'))
for f in xl:
    L.append('| `%s` | sheets: %s |' % (f, ', '.join(xs.get(f, []))))
for f in md:
    L.append('| `%s` | document |' % f)
L.append('\n### Gap analysis totals\n')
L.append('| COVERED | PARTIAL | NEW | Total |\n|---|---|---|---|\n| %d | %d | %d | %d |\n' % (v['COVERED'], v['PARTIAL'], v['NEW'], len(G)))
L.append('### Not produced, and why (Directive §20 "no empty placeholders")\n')
L.append('| Deliverable | Needs |\n|---|---|\n| MASTER_BROWSER_DETECTION_TESTS.xlsx | WebView detection runs on local test pages in emulators (spike S5; TC-01188…TC-01199) |\n| MASTER_DRM_TEST_REPORT.xlsx | the authorized DRM lab (R4) and its runs (TC-01212…TC-01218) |\n| MASTER_REGRESSION_TEST_REPORT.xlsx | a post-integration regression run of all suites (TC-01229); today only per-branch CI exists |\n| UNIVERSAL_ACQUISITION_ARCHITECTURE.md, FORMAT_ADAPTER_DEVELOPMENT_GUIDE.md, UNKNOWN_RESOURCE_ANALYSIS_GUIDE.md (§20.3 items 28, 35, 36) | written by the `:discovery` agent in the code repository (branch `r1a-discovery`, `docs/`); to be copied into the project records by the lead — not duplicated here |\n')
L.append('### Rules followed\n')
L.append('- Statuses use the exact §22 names; `tools/evidence.py` and `tools/align.py` are the only way a status rises above Unsupported (CI run IDs and test classes cited per row).\n- `:discovery` self-reports "Fully Supported" for 38 capabilities on JVM tests; these registries cap them at Partially Supported — every difference is in `STATUS_RECONCILIATION_D105.csv` for a Board ruling.\n- Source IDs: block SRC-01001…SRC-01999 reserved for D-105 staging (`SOURCE_REGISTRY_staging_D105.csv`, 70 rows); licence files read verbatim from raw GitHub at the listed commit (class C); three web pages read through a summarising fetch are class D Low (D-090); IANA, RFC and Android pages could not be fetched by curl (proxy 403) and were not read verbatim.\n- Circumvention_Exclusions.md is binding: DRM rows are detection and refusal only; the DRM lab uses self-generated Clear Key content and vendor developer programmes only.\n- No code repository was modified; `:discovery` registries were read from commit 92ad0de into `tools/src_snapshots/discovery_92ad0de/`.\n')
open(M + 'README.md', 'w').write('\n'.join(L))
print('README written', len(L))
