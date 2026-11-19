import re, json, collections
p = 'FR_new.md'
t = open(p, encoding='utf-8').read()
fc = json.load(open('fr_changes.json'))
log = json.load(open('changes.json'))
tcl = json.load(open('tc_changes.json'))
cov = fc['coverage']
# markers (D-078)
t, n1 = re.subn(r'\(provisional — overnight decision (OD-\d) awaiting the sponsor; it replaced ([^)]*)\)', r'(overnight decision \1, approved by the sponsor in D-078; it replaced \2)', t)
t, n2 = re.subn(r'provisional — overnight decision awaiting the sponsor\)', 'OD-4, approved by the sponsor in D-078)', t)
# header status
t = t.replace('| Status | DRAFT — circumvention correction 2026-11-18', '| Status | DRAFT — correction round 3 (2026-11-18, PR): re-synced with the 2,738-row master of 18:34; D-077, D-078 (overnight decisions final), D-079 (1DM+ holds), Red Team objections, review conflicts C-1…C-18 and Phase 6 changes GIP C-1…C-17 applied as listed in "Correction log — correction round 3" at the end; NOT INDEPENDENTLY VERIFIED. Earlier: circumvention correction 2026-11-18', 1)
t = t.replace("| Inputs used | `Feature_Prioritization.csv` (re-synced in correction round 1);", "| Inputs used | Correction round 3: `/home/claude/out/baseline_master.csv` (2,738 rows, 18:34, SHA-256 210d5082…aa31be3); `00_GOVERNANCE/Decision_Log.md` D-077…D-079; `05_RED_TEAM/Red_Team_Report.md`; `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md` (C-1…C-18), `Phase_8_10_Final_Check.md`; `06_INNOVATION/Global_Innovation_Proposal.md` §5, §7, §9 and `Prior_Art_Searches.md` §4, §6.4; `03_TECHNICAL_RESEARCH/Download_Engines/Download_Engine_Specification.md` §5; `07_FEASIBILITY/Distribution_Options.md`, `Android_Feasibility_Report.md` §9. Earlier rounds: `Feature_Prioritization.csv` (re-synced in correction round 1);", 1)
# test reference header line: prepend current figures
t = re.sub(r'(\| Test references \| `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` )',
           r'\1— **correction round 3 (counted with Python, 2026-11-18): 1,116 cases TC-00001…TC-01116: 766 active (PLANNED), 49 HELD (every row they test is held under D-079), 301 RETIRED with a reason (7 retired this round, none deleted); 17 new cases TC-01100…TC-01116. FRs citing at least one active case: P0 87 of 87, P1 156 of 200 (44 more cite only HELD cases), P2 8 of 33, P3 8 of 39, P4 0 of 22; 303 of 381 active FRs cite cases. The per-criterion figures below are from the final-check sync and are not re-graded this round.** Final-check sync: ', t, count=1)
# §1 bullet
t = re.sub(r'\(2,742 of 2,742 prioritised rows mapped after the circumvention correction of 2026-11-18; 2,756 before\)', '(2,615 of 2,615 prioritised rows mapped after correction round 3, checked with Python; 2,742 after the circumvention correction; 2,756 before). Rows that are not features (UI copy, APK evidence annex, claims), duplicates, retired IDs and folded innovations have no FR; held rows (D-079) keep their FR and are marked in it', t, count=1)
# §3 coverage table
def fmt(n): return f'{n:,}'
tot_fr = sum(v[0] for v in cov.values()); tot_rows = sum(v[1] for v in cov.values())
newtab = ('| Priority | FRs | Rows covered | Treatment |\n|---|---|---|---|\n'
  f'| P0 | {cov["P0"][0]} | {fmt(cov["P0"][1])} | Individual subcategory FRs; row-named criteria; R1 split into R1a and R1b (FR-384 new); 1 held row (ODM-1347) and Android TV (R4) |\n'
  f'| P1 | {cov["P1"][0]} | {fmt(cov["P1"][1])} | Individual subcategory FRs; behaviour-specific criteria; 676 rows held under D-079; N-003, N-006, N-008 now P1 (GIP C-1) |\n'
  f'| P2 | {cov["P2"][0]} | {fmt(cov["P2"][1])} | Grouped per category (and release); provisional criteria until scheduled |\n'
  f'| P3 | {cov["P3"][0]} | {fmt(cov["P3"][1])} | Individual innovation FRs (FR-382, FR-383 new) + groups by angle with per-idea criteria (GIP C-8) |\n'
  f'| P4 | {cov["P4"][0]} | {fmt(cov["P4"][1])} | Grouped per category / angle |\n'
  f'| **Total** | **{tot_fr}** (+3 emptied: FR-277, FR-297, FR-304) | **{fmt(tot_rows)}** | |')
t = re.sub(r'\| Priority \| FRs \| Rows covered \| Treatment \|\n\|---\|---\|---\|---\|\n(?:\|.*\|\n)+?\| \*\*Total\*\* \| \*\*381\*\* \| \*\*2,742\*\* \| \|', newtab, t, count=1)
t = t.replace('Rows not prioritised (out of scope, deferred, blocked, excluded: 105,', 'Correction round 3: 99 UI-copy rows, 22 APK-annex rows, 5 non-feature claims, 9 duplicate aliases, 5 retired IDs and 3 folded innovations also have no FR (Feature_Prioritization.md §12). Rows not prioritised (out of scope, deferred, blocked, excluded: 105 before this round,', 1)
# Arabic summary paragraph
ar = ('\n\nتصحيح الجولة الثالثة (18-11-2026): أعدنا مزامنة المتطلبات مع خط الأساس الجديد (2,738 صفاً). نصوص الرسائل وأسماء الأذونات لم تعد متطلبات مستقلة بل نصوصاً ملحقة بمتطلبها الأصلي، '
      'والصفوف المكررة دُمجت، والصفوف التي مصدرها الوحيد نسخة 1DM+ المعاد تغليفها بقيت في متطلباتها لكنها معلّقة حتى التأكد منها على التطبيق الأصلي (D-079). '
      'قُسم الإصدار الأول إلى R1a (المحرك والاستئناف والالتقاط والطابور والإشعارات والتخزين) و R1b (التورنت والمتصفح والوسائط والنوافذ العائمة). '
      'أضفنا معايير لقرار عدم التسجيل لدى Google ‏(D-077): المُحدِّث لا يفشل بصمت إذا رفض النظام التحديث، وصفحة مساعدة للتثبيت. '
      'صارت قرارات الليل نهائية بقرار صاحب المشروع D-078. عدد المتطلبات الفعالة 381 (أضيفت ثلاثة وأُفرغت ثلاثة).')
t = re.sub(r'(## ملخص عربي\n\n[^\n]*\n\n[^\n]*)', lambda m: m.group(1) + ar, t, count=1)
open(p, 'w', encoding='utf-8').write(t)
print('markers', n1, n2)
