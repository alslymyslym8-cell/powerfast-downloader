F='/home/claude/project/BEYOND_ADM/PROJECT_CONTROL/BATCH_REPORTS/Tier1_Verification_report.md'
t=open('/home/claude/work/r4/bak/Tier1_Verification_report.md',encoding='utf-8').read()
tab=open('/home/claude/work/r4/t1tab.txt',encoding='utf-8').read().split('Counter(')[0].strip()
p1,p2=tab.split('\n\n')
def rep(a,b):
    global t
    assert t.count(a)==1,a; t=t.replace(a,b)
rep('| Status | DRAFT — fast track D-075, not yet reviewed (corrected','| Status | DRAFT — fast track D-075, not yet reviewed. **Correction round 4 (Verifier with PR, 2026-11-18): IR4-03 and IR4-04 applied (§1.4); the headline is now 1,217 admissible CONFIRMED of 2,540 records; 1,133 records are INADMISSIBLE (D-082).** Earlier: corrected')
rep('## الملخص بالعربية\n\n','''## الملخص بالعربية

**تصحيح الجولة الرابعة (18-11-2026):** قرار المجلس D-082 يقول إن نسخة 1DM+ المعاد تغليفها (المكسورة) ليست مصدر دليل مقبولاً. لذلك صارت نتيجة كل سجلاتها الـ1,133 «INADMISSIBLE (D-082)» (غير مقبول دليلاً) بدل «CONFIRMED»؛ فهي مؤشر لما يجب فحصه على التطبيق الأصلي فقط. الرقم الصادق الآن: 1,217 سجلاً مؤكَّداً بدليل مقبول من 2,540 (كان 2,341). وأعدنا فحص 43 سجلاً أزالت مراجعة الدمج الثانية روابطها: بقي 12 مؤكَّداً، وصار 9 جزئياً و6 غير موجود من بين الـ26 التي كانت مؤكَّدة، إضافة إلى C-0209. وقرأنا مصادر ADM مباشرة لثلاثة صفوف: A-0275 مؤكَّد من نصوص ADM ‏14.0.38، وA-0012 وC-0112 «مرجَّح» فقط من مقالين قديمين. التفاصيل في §1.4.

''')
sec=f'''### 1.4 Correction round 4 (IR4-03, IR4-04), Verifier with PR, 2026-11-18

Source of the findings: `PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_Phases_1_10.md` IR4-03 and IR4-04; rulings D-079 (5) and D-082 (1). Every change is written in the record's `correction_2026_11_18` column, beginning "Correction round 4". Nothing was installed or run; the ADM strings were read from the extracted `strings_default.xml` only.

**New result value — INADMISSIBLE (D-082).** The record's only source is a source that D-082 (1) rules not admissible as evidence: the third-party repackaged ("Premium") 1DM+ 20.0 APK. Such a record is a pointer to what to check on the genuine app (DT-002 on the Play version, or a genuine APK). It is not a verification, it is neither confirmed nor refuted, and it counts toward no verified, T0 or T1 status and toward none of the CONFIRMED / LIKELY / PARTIAL / NOT FOUND / CONTRADICTED totals. The evidence class label stays "D (static APK reading; repackaged source)" (D-079 (5)).

| Step | What was done | Records |
|---|---|---|
| IR4-03 | Every record of class "D (static APK reading; repackaged source)" set to INADMISSIBLE (D-082); previous result kept in the correction column | 1,133 (was CONFIRMED 1,110, LIKELY 21, NOT FOUND 1, CONTRADICTED 1) |
| IR4-04 (a) | The 42 records flagged "Merge review 2 removed the link … needs a re-check", plus C-0209 (ADM), which the census also found unsupported, re-checked against the current `adm_merge_map.csv` / `fdm_merge_map.csv` and the cited `*_apk_delta.csv` rows (and the review-2 reasons). Result set to what the links that remain support | 43: of the 27 CONFIRMED, 12 stay CONFIRMED, 9 become PARTIAL (A-0225, B-0625, A-0392, A-0395, B-0579, C-0209, C-0499, C-0505 for ADM; B-0088 for FDM Android), 6 become NOT FOUND (C-0062, C-0142, C-0206 for ADM; ADM-0226, A-0364, B-0366 for FDM Android); of the 16 non-confirmed, 12 PARTIAL become NOT FOUND, C-0071 stays PARTIAL, 3 NOT FOUND stay |
| IR4-04 (c)/(d) | ADM records of the three P0 T0 rows with no APK ID read again, directly: A-0275 from ADM 14.0.38 string s395 (ADM-0117) → CONFIRMED, class D, Medium; A-0012 and C-0112 from team1 sources S33 (tapscape, 16 Dec 2015, ADM 5.0.9) and S24 (afd-techtalk, 2016, modified 2025) → LIKELY, class D, Low (old versions; nothing in 14.0.38) | 3 |
| Census | After the re-check, 0 records with a merge-map basis rest only on links the current maps no longer hold that are still CONFIRMED (script census of all 985 merge-map records; the 29 unsupported cross-references of IR4-04 (b) are the 28 records above with a merge-map basis plus ADM-0226 for FDM Android) | — |

Tier consequences (master overrides in `/home/claude/work/master_overrides.csv`; Phase 8 in `Feature_Prioritization.md` §17): A-0225, B-0625, A-0392, C-0209, C-0112 T0 → T1 and P0 → P1; A-0012 T0 → T2, stays P0 by rule 8; A-0275 stays T0; C-0499 stays T0 on record only (payment, out of scope). The 775 master rows whose only evidence is the 1DM+ copy now carry status "unverified (repackaged source, D-082)" and the note "tier provisional: rests only on inadmissible evidence".

**Headline after correction round 4: 1,217 admissible CONFIRMED records of 2,540; 1,407 admissible records (1,217 CONFIRMED, 37 LIKELY, 34 PARTIAL, 95 NOT FOUND, 4 CONTRADICTED, 20 NOT CHECKED); 1,133 INADMISSIBLE.** The earlier headline 2,341 CONFIRMED counted 1,110 inadmissible records and is withdrawn.

'''
rep('## 2. Results per product (after correction)\n', sec+'## 2. Results per product (after correction round 4)\n\n'+p1+'\n\nBefore correction round 4 (superseded; it counted the repackaged 1DM+ records as CONFIRMED):\n')
rep('## 2a. Direct verification versus cross-reference — honest counts\n','## 2a. Direct verification versus cross-reference — honest counts\n\nAfter correction round 4:\n\n'+p2+'\n\nBefore correction round 4 (superseded):\n')
rep('Evidence classes (unchanged): ','Evidence classes after correction round 4: 1,133 D (repackaged source, all INADMISSIBLE), 774 D (static APK), 378 A, 120 C, 63 E, 52 D (web), 20 F; confidence 401 High, 872 Medium, 1,267 Low. Before (superseded): ')
rep('- **Coverage honesty.** 2,341 records say','- **Coverage honesty (correction round 4).** Only 1,217 records are admissible CONFIRMED; 540 of them were checked directly against a source, 677 are cross-references to admissible APK readings (ADM, FDM Android). The 1,133 repackaged-source records are INADMISSIBLE. *Earlier text:* 2,341 records say')
t=t.rstrip('\n')+'''

## Correction log — correction round 4 (Verifier with PR, 2026-11-18)

| Finding | Change | Where |
|---|---|---|
| IR4-03 | New result value INADMISSIBLE (D-082) defined (§1.4); 1,133 repackaged-source records set to it; headline restated: 1,217 admissible CONFIRMED (was 2,341) | CSV `verification_result`, `correction_2026_11_18`; header, Arabic summary, §1.4, §2, §2a, §8 |
| IR4-04 | 43 stale records re-checked against the current maps (26 + C-0209 CONFIRMED: 12 stay, 9 PARTIAL, 6 NOT FOUND); A-0275, A-0012, C-0112 ADM records re-read directly (CONFIRMED, LIKELY, LIKELY) | CSV; §1.4 |
| Check | CSV parsed back with Python's csv module: 2,540 records, 16 fields each, IDs and products unchanged | CSV |
'''
open(F,'w',encoding='utf-8').write(t+'\n'); print('ok')
