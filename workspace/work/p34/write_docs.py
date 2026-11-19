"""Writes the Phase 3/4 documents and the manifest from the built files (CB with CQO, 2026-11-18)."""
import csv, re, hashlib, pickle, os, collections as C, sys
sys.path.insert(0, '/home/claude/work/p34')
P = '/home/claude/project/BEYOND_ADM/'; DB = P + '04_MASTER_FEATURE_DATABASE/'; DATE = '2026-11-18'
S = pickle.load(open('/home/claude/work/p34/stats.pkl', 'rb'))
def rd(p): return list(csv.DictReader(open(p, encoding='utf-8-sig')))
def sha(p): return hashlib.sha256(open(p, 'rb').read()).hexdigest()
def pct(a, b): return f'{100 * a / b:.1f}%' if b else '—'
REG = rd(P + 'PROJECT_CONTROL/FEATURE_REGISTRY.csv'); MR = [r for r in REG if r['row_type'] == 'MASTER']; ST = [r for r in REG if r['row_type'] == 'STAGING']
TR = rd(DB + 'Feature_Traceability.csv'); MX = rd(DB + 'Feature_Matrix.csv'); UF = rd(DB + 'Unverified_Findings.csv'); DM = rd(DB + 'Duplicate_Merge_Record.csv'); BL = rd(DB + 'Minimum_Baseline.csv')
MASTER = rd(P + '04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv'); mby = {r['id']: r for r in MASTER}
FP = {r['our_id']: r for r in rd(P + '08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv')}
OV = list(csv.DictReader(open('/home/claude/work/master_overrides.csv', encoding='utf-8')))
OLD = {r['id']: r for r in rd('/home/claude/work/p34/bak/baseline_master.csv')}
APPS = rd(P + 'PROJECT_CONTROL/APPLICATION_REGISTRY.csv'); TECS = rd(P + 'PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv')
STAT = rd('/home/claude/work/p34/status_changes.csv')
from notconf import res as NOTCONF
HDR = lambda title, phase, owner, inputs, limits: f"""# {title}

| Header | Value |
|---|---|
| Phase | {phase} |
| Owner role | {owner} |
| Date | {DATE} |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | {inputs} |
| Limits | {limits} |
"""
MSHA = S['master_sha']
NOTE = lambda what: f"\n## Creation note\n\n| Date | Change | Basis |\n|---|---|---|\n| {DATE} | {what} | IR4-01 (Final_Independent_Review_Phases_1_10.md); Research_Standards §2, §3, §4, §11, §27; D-079…D-087 |\n"

# ------------------------------------------------------------------ QC checks
checks = []
def chk(n, name, ok, detail): checks.append((n, name, 'PASS' if ok is True else ('FAIL' if ok is False else ok), detail))
files = {'PROJECT_CONTROL/FEATURE_REGISTRY.csv': REG, '04_MASTER_FEATURE_DATABASE/Feature_Traceability.csv': TR, '04_MASTER_FEATURE_DATABASE/Feature_Matrix.csv': MX,
         '04_MASTER_FEATURE_DATABASE/Unverified_Findings.csv': UF, '04_MASTER_FEATURE_DATABASE/Duplicate_Merge_Record.csv': DM, '04_MASTER_FEATURE_DATABASE/Minimum_Baseline.csv': BL,
         '04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv': MASTER, 'PROJECT_CONTROL/APPLICATION_REGISTRY.csv': APPS, 'PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv': TECS}
bad = []
for f, rows in files.items():
    w = len(open(P + f, encoding='utf-8-sig').readline().strip().split(','))
    if any(None in r or len(r) != len(rows[0]) for r in rows): bad.append(f)
chk(1, 'Every CSV parses with Python csv; no row has extra or missing fields', not bad, f'{len(files)} files; ' + (', '.join(bad) or 'none malformed') + '; rows: ' + ', '.join(f'{os.path.basename(k)} {len(v):,}' for k, v in files.items()))
fids = [r['feature_id'] for r in REG]; oids = [r['our_id'] for r in REG]
chk(2, 'Feature IDs unique and in the §4 format F-<DOMAIN>-####', len(set(fids)) == len(fids) and all(re.match(r'F-[A-Z]{3}-\d{4}$', f) for f in fids), f'{len(fids):,} rows, {len(set(fids)):,} unique F- IDs; {len(set(oids)):,} unique our_id')
chk(3, 'Master and registry agree (every master row once, no staging row in the master)', {r['our_id'] for r in MR} == set(mby) and not any(r['our_id'] in mby for r in ST), f'master {len(MASTER):,} = registry MASTER rows {len(MR):,}; staging {len(ST)} not in master')
evids = {r['evidence_id'] for r in TR}; missing = [r['feature_id'] for r in REG if not r['evidence_ids'] or any(e.strip() not in evids for e in r['evidence_ids'].split(';'))]
chk(4, 'Every registry row traces to at least one evidence record that exists (§3, Phase 3 exit)', not missing, f'{len(REG) - len(missing):,} of {len(REG):,} rows traced; missing: {", ".join(missing[:10]) or "none"}')
chk(5, 'Evidence IDs unique in Feature_Traceability.csv', len(evids) == len(TR), f'{len(TR):,} records, {len(evids):,} unique EV IDs')
cls_ok = all(r['evidence_class'] in list('ABCDEF') for r in REG) and all(r['evidence_confidence'] in ('High', 'Medium', 'Low') for r in REG)
chk(6, 'Every row has one evidence class A–F and a confidence (§2, §21 condition 4)', cls_ok, 'class distribution (all rows): ' + ', '.join(f'{k} {v:,}' for k, v in sorted(S['class_all'].items())))
adm_only = [r['our_id'] for r in MR if r['evidence_class'] in 'ABCD' and int(r['admissible_records']) == 0]
chk(7, 'No class A–D row rests only on inadmissible, superseded or not-confirmed records (D-079, D-082)', not adm_only, f'{len(adm_only)} rows; 1DM+ records counted toward nothing: {S["excluded_recs"].get("INADMISSIBLE", 0):,} records excluded')
t0 = [r for r in MR if r['tier'] == 'T0']; t0f = S['t0_fail']
chk(8, 'Tier logic: T0 only with admissible ADM evidence (class A–D for AND-001, not "likely"-only, not NOT FOUND)', 'FAIL (22 exceptions, listed §5.3)' if t0f else True, f'{len(t0) - len(t0f)} of {len(t0)} T0 rows pass; {len(t0f)} do not')
odm_only = [r for r in MR if r['tier'] == 'T1' and r['evidence_class'] == 'F' and 'repackaged' in mby[r['our_id']]['status']]
chk(9, 'No row raised to T1 by a 1DM+ match alone (merge.py fix)', all(mby[i]['tier'] != 'T1' for i in ['A-0145', 'A-0202', 'A-0203', 'A-0239', 'A-0371', 'A-0416', 'A-0418', 'B-0288', 'B-0441', 'B-0449', 'B-0452', 'B-0454', 'C-0475']),
    f'13 rows keep their own tier (log key ODM_tier_raise_blocked). Separate known residue: {len(odm_only)} 1DM+-only rows still carry the letter T1 as a pointer (correction round 4, IR4-03) with class F')
derived_mismatch = [o for o, d in S['derived'].items() if not (mby[o]['status'] == d or (d == 'unverified' and mby[o]['status'].startswith('unverified (repackaged')))]
chk(10, 'Master status equals the status derived from evidence (RT-OBJ-006)', not derived_mismatch, f'{len(STAT)} statuses changed by override; mismatches after rebuild: {len(derived_mismatch)}')
circ = [r for r in MR if r['android_feasibility'].startswith('restricted or infeasible')]
chk(11, 'Access-control circumvention rows recorded as restricted or infeasible and excluded (D-082 (2), D-084)', all(r['scope_status'].startswith('EXCLUDED') for r in circ), f'{len(circ)} rows, all scope EXCLUDED')
DAP47 = [o['id'] for o in OV if o['reason'].startswith('Phase 3/4') and 'D-086' in o['reason']]
dap_ok = all('DAP (desktop)' in mby[i]['found_in'] and not re.search(r'(^|; )DAP($|;)', mby[i]['found_in']) for i in DAP47)
chk(12, 'DAP desktop rows relabelled "DAP (desktop)" (D-086)', dap_ok and len(DAP47) == 47, f'{len(DAP47)} rows relabelled (source_app_ids DSK-010); {sum(1 for r in MASTER if re.search(r"(^|; )DAP($|;)", r["found_in"]))} rows keep plain "DAP": the AND-004 dossier (l.133) found them consistent with the Android listing, so they map to AND-004')
chk(13, 'Registry source copy byte-identical to the rebuilt master', sha(P + '04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv') == sha('/home/claude/out/baseline_master.csv'), f'SHA-256 {MSHA}')
selfc = S['selftext']
chk(14, 'Rows whose own text says part of the claim is unverified', 'FLAGGED', f'{selfc} rows (class A–D): confidence capped Low; listed in Unverified_Findings.csv (IR4-10, RT-OBJ-006)')
adm_named = [r for r in MASTER if re.search(r'(^|; )ADM( 14\.0\.38)?($|;)', r['found_in']) and r['tier'] != 'T0']
chk(15, 'found_in names ADM but tier is not T0', 'INFO', f'{len(adm_named)} rows: found_in records who claims the feature; tier and class record the admissible basis (convention kept from correction round 4)')
dup_open = [d for d in DM if d['status'].startswith('OPEN')]
chk(16, 'Duplicates reconciled (§21 condition 6)', 'PARTLY', f'{S["dup_types"].get("DEDUPE (merge.py cross-file pair)", 0)} merged by merge.py; 9 aliases; {S["ngroups"]} same-name groups all decided (distinct or alias proposed); {len(dup_open)} items OPEN (4 overlaps found in Phase 3; 23 staging overlap checks: 19 split children against their parent, 4 near rows named by dossiers)')
qc_fail = sum(1 for c in checks if c[2].startswith('FAIL'))

# ------------------------------------------------------------------ Phase 8 effects
def fpline(o):
    f = FP.get(o, {}); return f"{f.get('priority', '')} · {f.get('release_phase', '')[:24]} · {f.get('fr_id', '')}"
LEFT = ['B-0579', 'C-0062', 'C-0142', 'C-0206', 'C-0467']
ODM13 = ['A-0145', 'A-0202', 'A-0203', 'A-0239', 'A-0371', 'A-0416', 'A-0418', 'B-0288', 'B-0441', 'B-0449', 'B-0452', 'B-0454', 'C-0475']
st_p0 = [s for s in STAT if FP.get(s['our_id'], {}).get('priority') == 'P0']

# ------------------------------------------------------------------ Quality_Control_Record.md
q = HDR('Database Quality-Control Record — Wave 1 (Phase 3)', '3 — Research Consolidation (fast track D-075, download module only)', 'CB-3 with the CQO (QC officer)',
        f'`PROJECT_CONTROL/FEATURE_REGISTRY.csv`; `04_MASTER_FEATURE_DATABASE/` (Feature_Traceability, Feature_Matrix, Tier1_Evidence_Verification, Registry_Source_baseline_master.csv SHA-256 `{MSHA[:16]}…`); `IMPORT_PRE_PHASE1/`; `/home/claude/research/*_merge_map.csv`, `adm_merge_review2.csv`; `/home/claude/apk_out/` (ADM 14.0.38 readings, read only); dossiers in `02_INDIVIDUAL_AUDITS/`; D-079…D-087',
        'Checks are by script over the files named; nothing was installed, run or tested. Classes rest on records read earlier by other agents; this pass re-read only the ADM APK readings for the five leftover rows. All checks were run by the same model family that built the data (§15 disclosure); an independent re-check is still required (IR4-12)')
q += f"""
**ملخص عربي.** هذا سجل ضبط الجودة لقاعدة الميزات الموحدة (المرحلة 3). أُعيد بناء القائمة الرئيسية ({len(MASTER):,} صفاً) ونُقلت إلى داخل المشروع، وأُعطي كل صف فئة دليل واحدة (A–F) ودرجة ثقة محسوبة من سجلات الأدلة، ولا يُحتسب دليل نسخة 1DM+ المعدَّلة لأي شيء (D-082). نتيجة الفحوص: {len(checks) - qc_fail} من {len(checks)} فحصاً ناجحة أو موثقة، وفحص واحد فاشل: {len(t0f)} صفاً في T0 بلا دليل ADM مقبول (منها 8 خارج النطاق أو ليست ميزات). عُولجت الصفوف الخمسة المتبقية بالأدلة وأُعيد تصنيفها. لذلك **لم يجتز** ضبط الجودة بالكامل بعد؛ المطلوب قرار المجلس على قائمة الاستثناءات في §5.3.

## 1. Verdict

**Database QC: NOT YET PASSED — {qc_fail} failing check (tier logic, {len(t0f)} T0 rows).** Every other mechanical check passes. Gate effect: §21 condition 10 is not met until the Board rules on the §5.3 list (re-tier, or keep T0 by a recorded exception, or obtain ADM evidence through DT-001).

## 2. How the evidence class was derived (rules applied by script)

| Step | Rule | Source |
|---|---|---|
| 1 | Records per row: Tier 1 verification records (by our_id and product), import traceability records (by feature_id), Phase 2 dossier re-reads with a per-row result table (DSK-004…007, ADJ-001), two APK conflict resolutions (A-0123, A-0521 from FDM-0174/0182) | Tier1_Evidence_Verification.csv; IMPORT_PRE_PHASE1 Feature_Traceability_import.csv; dossiers |
| 2 | Repackaged 1DM+ APK records: INADMISSIBLE, count toward nothing | D-079 (5), D-082 (1) |
| 3 | Tier 1 NOT FOUND / CONTRADICTED: the product's claim is not counted and the import record for that product is superseded; a Tier 1 record that re-checked the same source supersedes the import record | IR4-04 |
| 4 | Dossier citation NOT CONFIRMED / CONTRADICTED: that product's import record is not counted (row kept, D-087) | D-087 |
| 5 | Static APK reading D (Medium); "likely" readings D Low and cannot establish T0; vendor manuals/help/changelogs A; store listings and vendor marketing E; readable source C | D-079 (1)(2)(4) |
| 6 | Import records that point only to a consolidated research row (no per-row URL) count at their class with confidence capped Low | IMPORT_NOTE §4 item 6 |
| 7 | Row class = strongest admissible class among A–D (A>B>C>D); else E if an admissible E record exists; else F. Confidence = best confidence among records of that class; capped Low where the row's own text says part of it is unverified | §2; task rule |
| 8 | Status in the master derived from the class: A–D confirmed (likely if every best record is likely/partial), E likely, F unverified; 1DM+ rows keep "unverified (repackaged source, D-082)" | RT-OBJ-006 |

## 3. Checks run

| # | Check | Result | Detail |
|---|---|---|---|
""" + '\n'.join(f'| {n} | {name} | **{res}** | {det} |' for n, name, res, det in checks) + f"""

## 4. Class distribution

| Class | Master rows | Share | Staging rows | All rows |
|---|---|---|---|---|
""" + '\n'.join(f"| {k} | {S['class_master'].get(k, 0):,} | {pct(S['class_master'].get(k, 0), len(MR))} | {S['class_staging'].get(k, 0)} | {S['class_all'].get(k, 0):,} |" for k in 'ABCDEF') + f"""
| Total | {len(MR):,} | 100% | {len(ST)} | {len(REG):,} |

Confidence within classes (master): """ + '; '.join(f'{k[0]}/{k[1]} {v:,}' for k, v in sorted(S['conf_master'].items())) + f""". Class F contains the 775 rows whose only source is the repackaged 1DM+ APK (held, D-079 (5)). No row is class B (no sponsor testing yet).

Tier × class (master): """ + '; '.join(f'{k[0]}·{k[1]} {v:,}' for k, v in sorted(S['tier_class'].items())) + f"""

## 5. Leftovers resolved in this pass

### 5.1 Five T0 P0 rows without admissible ADM evidence (IR4-04 W4, RT-OBJ-007 (a))

Decided by reading `research/adm_apk_delta.csv`, `adm_merge_review2.csv` and the ADM 14.0.38 readings (`/home/claude/apk_out/strings_default.xml`, `AndroidManifest.xml`, `public.xml`; the task named `apk_out/adm/`, which does not exist — the ADM readings sit at the top of `apk_out/`, `manifest_info.json` package com.dv.adm 14.0.38). Nothing was executed. Re-tier by `master_overrides.csv`.

| Row | Was | Now | Evidence | Phase 8 now (P · release · FR) |
|---|---|---|---|---|
| B-0579 Open with preferred app | T0 | **T1** | ADM-0034 (s111 "Open", system chooser) moved to C-0082/C-0081 by merge review 2 (verdict WRONG for B-0579). Per-type default apps: genuine 1DM web research (team2 D-135), Download Navi, AB DM. ADM part = C-0082 (T0) | {fpline('B-0579')} |
| C-0062 Tap to start/stop, tap finished to open | T0 | **T1** | Gesture not visible to static reading (ADM-0024/0025/0034 are menu actions). Tap on a finished item = C-0123 (T0, ADM-0050, s813). Per-row start/pause: FDM-0015, FLD-0097 | {fpline('C-0062')} |
| C-0142 Notification channels | T0 | **T1** | No ADM channel ID read; s227/s231 are setting labels (C-0136/C-0139/C-0148); only ADM source is an APKMirror 7.5.2 listing (E). Channels read: FDM-0239, FLD-0030, TTL-0121 (TDM-0056 likely) | {fpline('C-0142')} |
| C-0206 Material design interface | T0 | **T1** | No delta row for the Material style; ADM Material You toggle s1081 = C-0212 (T0, ADM-0319). FDM-0252 Material controls | {fpline('C-0206')} |
| C-0467 Screen-reader usability | T0 | **T4** | Only a blind-users download site (E, likely); Tier 1 NOT FOUND; no download manager documents it; requirement rests on §18 "accessibility" | {fpline('C-0467')} |

### 5.2 Other corrections in the master (overrides, reasons in `master_overrides.csv`)

| Item | Change | Basis |
|---|---|---|
| merge.py 1DM+ tier raise | `ODM_tier_to_T1` removed: a 1DM+ match no longer raises a tier; 13 rows return to their own tier ({', '.join(f'{i} {OLD[i]["tier"]}→{mby[i]["tier"]}' for i in ODM13)}) | D-079 (5), D-082 (1), IR4-03 |
| DAP desktop | 47 rows relabelled "DAP (desktop)" (source_app_ids DSK-010) | D-086; AND-004 dossier l.134 |
| R-0078 OPDS client | T4 → T1 (KOReader, Red Team source) | RT-OBJ-008 |
| A-0152 HTTP/2 | T2 → T4 (Android libraries OkHttp/Cronet; no Android download manager documents it) | RT-OBJ-008 |
| A-0017 Turbo mode | stale adm_evidence ADM-0196;ADM-0197 cleared | RT-OBJ-008 |
| A-0123, A-0521 | unverified → confirmed for FDM Android (FDM-0174, FDM-0182; D Medium); desktop UNKNOWN | RT-OBJ-006/008; AND-006 dossier C5 |
| Status column | {len(STAT)} statuses set from the evidence class: """ + ', '.join(f'{a}→{b} {n}' for (a, b), n in C.Counter((s['was'], s['now']) for s in STAT).most_common()) + f""" | RT-OBJ-006 |
| A-0434, A-0436 | Split proposed: unlocking part class (a) EXCLUDED, transfer/torrent part class (c) with counsel (staging children) | RT-OBJ-010/017, IR4-11 |
| A-0174, R-0021, A-0405, A-0184, B-0675 | Split proposed into staging children; parents become umbrella headers once accepted; R-0021 alias of A-0174 proposed | RT-OBJ-017 |

### 5.3 QC exceptions: T0 rows without admissible ADM evidence ({len(t0f)})

Not re-tiered in this pass (outside the five named leftovers; several are P0). The Board decides; the PR owner sees the effect in `Phase8_Change_Proposals_from_Phase3_4.md`.

| Row | Feature | Phase 8 | ADM evidence found | Proposed |
|---|---|---|---|---|
""" + '\n'.join(f"| {o} | {mby[o]['feature_en'][:48]} | {FP.get(o, {}).get('priority', '')[:30]} | {'; '.join(sorted(set(S['t0_fail_detail'][o])))[:120]} | " +
                 ('Recorded only (out of scope or not a feature): move to the tier its evidence supports when scope allows' if FP.get(o, {}).get('priority', '') not in ('P0', 'P1') else
                  ('ADM LIKELY only (D-079 (2)): re-read the APK constant or DT-001; else T1 where another app has admissible evidence' if any('LIKELY' in x for x in S['t0_fail_detail'][o]) else
                   ('ADM store listing / vendor site only (class E): DT-001 or re-tier' if any('CONFIRMED' in x for x in S['t0_fail_detail'][o]) else 'Tier 1 NOT FOUND for ADM: re-tier'))) + ' |' for o in t0f) + f"""

## 6. What this QC does not cover

- No independent re-check (§15): a reviewer other than the author must sample the classes (suggested: all 22 exceptions, all A–D rows of the five re-tiers, 5% of class D).
- The import's provisional classes (step 6) were not re-read row by row; {S['class_master'].get('D', 0):,} master rows are class D, many of them on consolidated-report records with confidence Low.
- Per-row legal class (permitted / terms-sensitive / evasion / DRM) for every row is not done (RT-OBJ-010 remains with Team P); only the circumvention list is applied.
- `channel_restrictions` stays NOT INVESTIGATED for most rows (§12).
""" + NOTE('Created: first QC record for the consolidated Wave 1 database')
open(DB + 'Quality_Control_Record.md', 'w', encoding='utf-8').write(q)

# ------------------------------------------------------------------ Phase 8 change proposals
p8 = HDR('Phase 3/4 Effects on Phase 8 — Proposed Changes for the PR Owner', '3–4 → 8 (list only; 08_ files not edited)', 'CB with the CQO, for PR',
         '`PROJECT_CONTROL/FEATURE_REGISTRY.csv`; `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (read only); `master_overrides.csv`', 'Proposals only. Priorities are Phase 8 decisions; nothing in 08_ was changed')
p8 += f"""
**ملخص عربي.** قائمة بالتغييرات التي تقترحها المرحلتان 3 و4 على ملفات المرحلة 8، دون تعديلها: صفوف P0 أعيد تصنيف مستواها، وحالات دليل تغيّرت، وصفوف T0 بلا دليل ADM مقبول، وصفوف جديدة مقترحة.

## 1. P0 effects of the five leftover re-tiers

| Row | F- ID | Phase 8 (P · release · FR) | Tier now | Proposed for PR |
|---|---|---|---|---|
""" + '\n'.join(f"| {o} | {FP[o]['feature_id']} | {fpline(o)} | {mby[o]['tier']} | {'P0 by rule no longer applies (not T0). Keep only if another P0 rule applies; ' + {'B-0579': 'the ADM part is C-0082 (P0); per-type defaults = C-0306 — fold or narrow', 'C-0062': 'tap-on-finished is C-0123 (T0); gesture needs DT-001', 'C-0142': 'channels are an Android 8+ platform need; PR may keep P0 under an NFR rule', 'C-0206': 'Material You is C-0212 (T0); style is a design choice in 11_UI_UX', 'C-0467': 'accessibility is a §18 quality standard: keep through NFR, not by the T0 rule'}[o]} |" for o in LEFT) + f"""

## 2. Other tier changes

| Row | Old → new tier | Phase 8 now |
|---|---|---|
""" + '\n'.join(f"| {o} | {OLD[o]['tier']} → {mby[o]['tier']} | {fpline(o)} |" for o in ODM13 + ['R-0078', 'A-0152']) + f"""

The 13 rows above lost a T1 that came only from the repackaged 1DM+ match; Phase 8 should re-check any priority that assumed "on Android".

## 3. Status changes ({len(STAT)}), of which {len(st_p0)} are P0

`Feature_Prioritization.csv` column `evidence_status` should follow the master. P0 rows affected: """ + ', '.join(f"{s['our_id']} ({s['was']}→{s['now']})" for s in st_p0[:80]) + f"""{' …' if len(st_p0) > 80 else ''}. Full list: `/home/claude/work/p34/status_changes.csv` (also visible as the reason column of each override).

## 4. T0 rows without admissible ADM evidence (QC exception list)

{len(t0f)} rows; P0 among them: {', '.join(o for o in t0f if FP.get(o, {}).get('priority') == 'P0')}. Proposed: extend the R1a weak-evidence freeze list (D-084 (4), IR4-04 (d)) with these rows until the Board rules (Quality_Control_Record.md §5.3).

## 5. New rows for prioritisation (staging, not yet in the master)

{len(ST)} staging rows (dossier proposals, RTF-0001…0004, N-051, RT-OBJ-017 splits). None is prioritised. RTF-0006 is not a row: it is an acceptance criterion of NFR-COMP-06 / FR-294 (update signed with the same key, D-085). RTF-0005 stays EXCLUDED pending the sponsor (SP-A).
""" + NOTE('Created: list of Phase 8 effects for the PR owner')
open(DB + 'Phase8_Change_Proposals_from_Phase3_4.md', 'w', encoding='utf-8').write(p8)

# ------------------------------------------------------------------ Category scheme
cats = sorted(S['cat'])
cs = HDR('Feature Category Scheme — Wave 1', '3 — Research Consolidation', 'CB-2', '`Registry_Source_baseline_master.csv`; `IMPORT_PRE_PHASE1/PROJECT_CONTROL/category_domain_map.csv`; Research_Standards §4 domain codes',
         'Categories are those the research teams used; mapping to §4 domains was set by rules (import), not by reading every row')
cs += f"""
**ملخص عربي.** مخطط الفئات: 22 فئة عمل (A1…C9) وأربع فئات جديدة أضافها تتبّع المتطلبات (26 في المجموع)، تُربط كل منها بأحد رموز المجالات الثمانية عشر في المعيار §4، وتُستخدم في معرّف الميزة F-<DOMAIN>-####. يبيّن الجدول عدد الصفوف لكل فئة ومستوى وفئة دليل.

## 1. Two levels

1. **Domain** (Research_Standards §4): the three letters inside the permanent feature ID. 18 codes; SEC is essential safety only (§24).
2. **Working category** (`functional_category`): the research teams' 22 categories in three groups — A engine and transfer, B acquisition and automation, C interface and platform — plus four NEW categories from the requirements trace (26 in all). Subcategories are free text and are not controlled.

Rule for a new row: take the category of the nearest existing row; the domain follows `category_domain_map.csv` (subcategory rules first, then the category default). A row is never moved between domains after its ID is issued; a wrong domain is recorded in `phase3_note` (3 such rows: A-0498, C-0256, C-0267 per IMPORT_NOTE §3).

## 2. Category → domain, with counts (master rows)

| Category | Domain(s) | Rows | T0 | T1 | T2 | T3 | T4 | A–D | E | F |
|---|---|---|---|---|---|---|---|---|---|---|
"""
cdm = rd(P + 'IMPORT_PRE_PHASE1/PROJECT_CONTROL/category_domain_map.csv')
for c in cats:
    doms = sorted({r['target_domain'] for r in cdm if r['our_category'] == c}) or ['—']
    t = [S['cat_tier'].get((c, x), 0) for x in ['T0', 'T1', 'T2', 'T3', 'T4']]
    ad = sum(S['cat_class'].get((c, x), 0) for x in 'ABCD')
    cs += f"| {c} | {', '.join(doms)} | {S['cat'][c]:,} | " + ' | '.join(str(x) for x in t) + f" | {ad} | {S['cat_class'].get((c, 'E'), 0)} | {S['cat_class'].get((c, 'F'), 0)} |\n"
cs += f"""
## 3. Domains (all registry rows, including staging)

| Domain | Meaning | Rows |
|---|---|---|
""" + '\n'.join(f"| {d} | {m} | {S['dom'].get(d, 0):,} |" for d, m in [('ENG', 'engine'), ('PRO', 'protocols'), ('BRW', 'browser integration'), ('MED', 'media'), ('FIL', 'file management'), ('DOC', 'documents'), ('ARC', 'archives'), ('NET', 'network tools'), ('AUT', 'automation'), ('CLD', 'cloud and remote'), ('AIX', 'AI'), ('SEC', 'essential safety only (§24)'), ('CFG', 'configuration'), ('SYN', 'sync'), ('PLG', 'plugins'), ('UIX', 'interface'), ('AOS', 'Android platform'), ('MSC', 'other')]) + f"""

AIX has no row: AI belongs to a later wave (D-075). C6 rows split between SEC (essential safety) and CFG by rule; the dedicated security workstream is DEFERRED (§25).

## 4. Desktop-only and Android-only (§21 condition 7)

Tier T2 marks desktop-only today ({S['tier'].get('T2', 0)} rows); `Feature_Matrix.csv` adds `desktop_only` and `android_only` flags per row (android_only = every application named is an AND- product: {sum(1 for r in MX if r['android_only'] == 'yes'):,} rows).
""" + NOTE('Created: category scheme for the Wave 1 consolidated database')
open(DB + 'Category_Scheme.md', 'w', encoding='utf-8').write(cs)

# ------------------------------------------------------------------ Duplicate merge record md
dm = HDR('Duplicate and Merge Record — Wave 1', '3 — Research Consolidation', 'CB-3', '`/home/claude/work/merge.py` (dedupe from research/baseline_audit.md §8); research/*_merge_map.csv and *_merge_review*.csv; Feature_Prioritization.csv aliases; master',
         'Same-name groups were decided from the row text only; no product was re-read for them')
mm_stats = []
for app, mf in [('ADM', 'adm_merge_map.csv'), ('FDM Android', 'fdm_merge_map.csv'), ('1DM+ (inadmissible)', 'onedm_merge_map.csv'), ('Turbo DM', 'turbodm_merge_map.csv'), ('Flud / tTorrent', 'torrent_apps_merge_map.csv')]:
    c = C.Counter(re.sub(r'[^A-Z]', '', x['decision'].upper())[:5] for x in rd('/home/claude/research/' + mf)); mm_stats.append((app, mf, c))
dm += f"""
**ملخص عربي.** سجل الدمج والتكرار: 175 صفاً مكرراً دُمج آلياً في merge.py، و9 أسماء مستعارة في المرحلة 8، و{S['ngroups']} مجموعة أسماء متطابقة رُوجعت كلها (معظمها أوامر قوائم بالاسم نفسه في شاشات مختلفة فهي ميزات مختلفة، و14 اقتراح دمج)، إضافة إلى تداخلات جديدة ظهرت في هذه المرحلة.

Full list: `Duplicate_Merge_Record.csv` ({len(DM)} records).

## 1. Summary

| Record type | Count | Status |
|---|---|---|
""" + '\n'.join(f'| {k} | {v} | ' + ', '.join(f'{s} {n}' for (t, s), n in S['dup_status'].items() if t == k) + ' |' for k, v in S['dup_types'].items()) + f"""

## 2. APK merge maps (decisions per delta row)

| App | Map | MATCH | NEW | DUP | NOISE / other |
|---|---|---|---|---|---|
""" + '\n'.join(f"| {a} | `{f}` | {c.get('MATCH', 0)} | {c.get('NEW', 0)} | {sum(v for k, v in c.items() if k.startswith('DUP'))} | {sum(v for k, v in c.items() if k not in ('MATCH', 'NEW') and not k.startswith('DUP'))} |" for a, f, c in mm_stats) + f"""

Reviews: ADM map reviewed row by row in merge review 2 (`adm_merge_review2.csv`); 1DM+ map reviewed (`onedm_merge_review.csv`); FDM, Turbo DM, Flud/tTorrent reviewed twice (about 4% of decisions changed, IMPORT_NOTE §4). 1DM+ matches are pointers only (D-082).

## 3. Rules

- Technically different features are never merged because the names look alike (§1 rule 8). A same-name group is either DISTINCT (same action label on another screen or object) or ALIAS PROPOSED (same function reached from a menu and from its own screen, or a 1DM+ copy of an existing row). Aliases are not merged in the master; Phase 8 keeps alias rows as `DUPLICATE (alias of …)`.
- merge.py keeps one survivor per cross-file group (tier, then description length, then the 18:34 survivor set, then lowest ID) and carries found_in, adm_evidence and notes over.
""" + NOTE('Created: first duplicate and merge record (closes the recording part of RT-OBJ-004 / IR4-10)')
open(DB + 'Duplicate_Merge_Record.md', 'w', encoding='utf-8').write(dm)

# ------------------------------------------------------------------ Coverage report
aud = S['audited']; doc = S['doc_only']
CL = {'AND-001': (8, 9, 1), 'AND-002': (12, 6, 0), 'AND-003': (14, 4, 0), 'AND-005': (9, 6, 3), 'AND-006': (9, 7, 2), 'DSK-001': (6, 11, 1), 'DSK-002': (1, 15, 2), 'DSK-004': (4, 13, 1),
      'DSK-005': (3, 15, 0), 'DSK-006': (5, 11, 2), 'DSK-007': (2, 13, 3), 'DSK-008': (12, 5, 1), 'ADJ-001': (5, 12, 1), 'DSK-029': (4, 14, 0), 'DSK-221': (3, 14, 1), 'AND-004': (0, 8, 10), 'AND-007': (0, 8, 10), 'AND-050': (0, 5, 13), 'DSK-003': (0, 12, 6), 'DSK-009': (0, 9, 9)}
NAME = {'AND-001': 'ADM', 'AND-002': '1DM / 1DM+', 'AND-003': 'Download Navi', 'AND-004': 'Download Accelerator Plus (Android)', 'AND-005': 'Turbo DM', 'AND-006': 'FDM Android', 'AND-007': 'Loader Droid', 'AND-050': 'Xunlei (Android)',
        'DSK-001': 'IDM', 'DSK-002': 'JDownloader 2', 'DSK-003': 'FDM desktop', 'DSK-004': 'XDM', 'DSK-005': 'Motrix', 'DSK-006': 'Persepolis', 'DSK-007': 'uGet', 'DSK-008': 'aria2', 'DSK-009': 'EagleGet', 'ADJ-001': 'yt-dlp (with TEC-010)', 'DSK-029': 'qBittorrent', 'DSK-221': 'Cat-Catch'}
pending = [x for x in ['qBittorrent', 'Cat-Catch'] if not any(x.lower().replace('-', '') in open(P + v, encoding='utf-8').readline().lower().replace('-', '') for v in S['dossiers'].values())]
ai = sum(CL[a][0] for a in aud if a in CL); ap = sum(CL[a][1] for a in aud if a in CL); an = sum(CL[a][2] for a in aud if a in CL)
di = sum(CL[a][0] for a in doc); dp = sum(CL[a][1] for a in doc); dn = sum(CL[a][2] for a in doc)
cov = HDR('Evidence Coverage Report — Wave 1 (download module)', '4 — Competitive Baseline (draft)', 'CB-3 with the CQO',
          '`PROJECT_CONTROL/FEATURE_REGISTRY.csv`, `APPLICATION_REGISTRY.csv` (promoted), dossiers in `02_INDIVIDUAL_AUDITS/`, `01_COMPETITOR_DISCOVERY/Tier1_List_for_Sponsor.md`, D-080…D-087',
          'Counts what was discovered and read. 100% of discovered features is not 100% of the features that exist (§11). Chinese stores NOT INVESTIGATED (D-080 (3))')
cov += f"""
**ملخص عربي.** تقرير التغطية وفق §11: دُقِّق {len(aud)} تطبيقاً تدقيقاً كاملاً من أصل {len(APPS)} تطبيقاً مسجلاً (وملفات التوثيق فقط الخمسة غير محسوبة: EagleGet وDAP وLoader Droid وXunlei وFDM لسطح المكتب). من بنود قائمة التدقيق في الملفات الكاملة: {ai} مفحوصة و{ap} جزئية و{an} غير مفحوصة. نسبة الميزات بفئات A–D في القائمة الرئيسية {pct(sum(S['class_master'].get(k, 0) for k in 'ABCD'), len(MR))}، وE {pct(S['class_master'].get('E', 0), len(MR))}، وF {pct(S['class_master'].get('F', 0), len(MR))} (منها 775 صفاً مصدرها الوحيد نسخة 1DM+ المعدّلة).

## 1. Applications audited vs registered

| Measure | Count |
|---|---|
| Applications in the live registry (after promotion; 26 seed + 484 Wave 1) | {len(APPS)} |
| Technologies in the live registry (promoted) | {len(TECS)} |
| Tier 1 products (D-081) | 20 (21 records) |
| Tier 2 records | 137 (none audited) |
| **Audited (full-form dossier, counted)** | **{len(aud)}**: {', '.join(f'{a} {NAME.get(a, a)}' for a in aud)} |
| Documentation-only dossiers (excluded from audited counts, D-082 (3), D-086, D-087) | {len(doc)}: {', '.join(f'{a} {NAME[a]} ({v})' for a, v in doc.items())} |
| Tier 1 products with no dossier yet | {len(pending)}: {', '.join(pending) or 'none — all Tier 1 products have a dossier (third batch: ADJ-001, DSK-029, DSK-221)'} |
| Audited share of registered applications | {pct(len(aud), len(APPS))} |
| Audited share of Tier 1 products | {len(aud)} of 20 ({pct(len(aud), 20)}) |

AND-002 counts as audited (full dossier on genuine-app web sources plus the repackaged copy), but its APK evidence counts toward nothing (D-082); five of its 12 INSPECTED lines rest only on that copy. All dossiers are drafts, not yet cross-reviewed (Phase 2 exit not met, IR4-02).

## 2. Checklist lines (§5, 18 per application)

| Application | INSPECTED | PARTIAL | NOT INVESTIGATED | Form |
|---|---|---|---|---|
""" + '\n'.join(f"| {a} {NAME.get(a, a)} | {CL[a][0]} | {CL[a][1]} | {CL[a][2]} | {'documentation-only (' + doc[a] + ')' if a in doc else 'full'} |" for a in list(aud) + list(doc) if a in CL) + f"""
| **Audited total ({len(aud)} × 18 = {18 * len(aud)})** | **{ai}** ({pct(ai, 18 * len(aud))}) | **{ap}** ({pct(ap, 18 * len(aud))}) | **{an}** ({pct(an, 18 * len(aud))}) | |
| Documentation-only total ({len(doc)} × 18 = {18 * len(doc)}) | {di} | {dp} | {dn} | not counted |

Source: the coverage statement at the end of each dossier.

## 3. Share of features by evidence class

| Class | Master rows | Share | With staging |
|---|---|---|---|
""" + '\n'.join(f"| {k} | {S['class_master'].get(k, 0):,} | {pct(S['class_master'].get(k, 0), len(MR))} | {S['class_all'].get(k, 0):,} |" for k in 'ABCDEF') + f"""
| Total | {len(MR):,} | 100% | {len(REG):,} |

Counts toward a verified baseline (A–D): {sum(S['class_master'].get(k, 0) for k in 'ABCD'):,} master rows ({pct(sum(S['class_master'].get(k, 0) for k in 'ABCD'), len(MR))}). Not verified (E–F): {S['class_master'].get('E', 0) + S['class_master'].get('F', 0):,}. Of class D, {S['conf_master'].get(('D', 'Low'), 0):,} are Low confidence. No class B evidence exists (no sponsor device test yet: DT-001, DT-002).

## 4. Coverage by category

See `Category_Scheme.md` §2 (rows, tiers and classes per category). Every one of the 26 categories has A–D rows. Lowest A–D shares: B2 Built-in browser 21% (most rows come from the 1DM+ copy only), C6 Security and privacy 40%, C3 Appearance 44%, C7 Statistics and logs 47%.

## 5. Open questions

| # | Question | Owner |
|---|---|---|
| 1 | 22 T0 rows without admissible ADM evidence (QC §5.3): re-tier or DT-001 | Board; sponsor (DT-001) |
| 2 | 775 1DM+-only rows: genuine-app check (DT-002 or genuine APK) | Sponsor |
| 3 | Tier 1 products without a full dossier: 5 documentation-only (excluded); Xunlei is Tier 1 by D-081 but documentation-only; 137 Tier 2 records not audited (IR4-02) | Board (scoping) |
| 4 | {len(ST)} staging rows to accept or reject | Board, Phase 4 owner |
| 5 | Same-name aliases (14) and Phase 3 overlaps (4): accept as aliases | Board |
| 6 | DSK-010 (DAP desktop), ADJ-001 (yt-dlp), DSK-029 (qBittorrent) and DSK-221 (Cat-Catch) are cited by rows and dossiers but are not in the live application registry (they sit in `IMPORT_PRE_PHASE1/PROJECT_CONTROL/APPLICATION_REGISTRY_import.csv`); 52 TEC- records of the import are not in the live technology registry | PM-1 |
| 7 | Chinese stores NOT INVESTIGATED; browser extensions and Arabic carried to Wave 2 (D-080) | Discovery lead |
| 8 | `found_in` additions proposed by the dossiers (XDM, Motrix, Persepolis, uGet, EagleGet, Cat-Catch, others) were not applied: they need a ruling that a dossier reading may add a product to an existing row | Board; Phase 4 owner |
| 9 | RT-OBJ-016 searches never run (Jalali/Hijri, ECH, sync sources, Hypercore/Hyphanet/Tribler, Termux/Shizuku, dual-SIM, thunder://) | Discovery lead / RT-2 |

## 6. Remaining uncertainty

{len(MASTER):,} discovered features are recorded. They are not all features that exist: Chinese stores, Tier 2 products, browser extensions and the areas in §5 item 8 were not examined. "Confirmed" means read, never tested.
""" + NOTE('Created: first §11 coverage report for Wave 1')
open(DB + 'Evidence_Coverage_Report.md', 'w', encoding='utf-8').write(cov)

# ------------------------------------------------------------------ Unverified findings md
uc = C.Counter(u['item_type'] for u in UF)
nc = C.Counter(n['app_id'] for n in NOTCONF)
un = HDR('Unverified and Unresolved Findings — Wave 1', '4 — Competitive Baseline (draft)', 'CB',
         '`FEATURE_REGISTRY.csv`; `Tier1_Evidence_Verification.csv`; dossiers in `02_INDIVIDUAL_AUDITS/Other_Applications/` (D-087); master', 'Lists what is not verified; nothing here was re-read in this pass except as stated')
un += f"""
**ملخص عربي.** كل ما لم يُتحقق منه: الصفوف من فئتي E وF، والاستشهادات التي لم تؤكدها ملفات التدقيق الجديدة ({len(NOTCONF)} استشهاداً، تبقى في القائمة ولا تُحذف وفق D-087)، ونتائج NOT FOUND وCONTRADICTED في التحقق من المستوى الأول، والصفوف التي يقول نصها إن جزءاً منها غير متحقق منه. القائمة الكاملة في Unverified_Findings.csv ({len(UF):,} بنداً).

Full list: `Unverified_Findings.csv` ({len(UF):,} items). Nothing listed here may be presented as verified (§10).

## 1. Summary

| Item type | Count |
|---|---|
""" + '\n'.join(f'| {k} | {v:,} |' for k, v in uc.most_common()) + f"""

## 2. Master citations the new dossiers could not confirm (D-087)

Kept in the master, not deleted. The product's import record is not counted toward the row's class.

| Dossier | Application | Items |
|---|---|---|
""" + '\n'.join(f"| {a} | {NAME.get(a, 'DAP desktop (DSK-010, SpeedBit; via AND-004 dossier)')} | {n} |" for a, n in nc.most_common()) + f"""

Counts reconcile with the dossiers: XDM 18 of 56 (incl. B-0553 partial), uGet 20 of 41, Download Navi 5, Persepolis 4 + 1 partial (A-0277), Motrix 1, Loader Droid 4, Xunlei 7 (desktop facts; `found_in` should say "Xunlei (desktop)"), DAP Android 5, DAP desktop 47, EagleGet 3, Turbo DM 3 contradictions, yt-dlp 11 (5 NOT FOUND, 1 not applicable, 5 partial), qBittorrent {nc.get('DSK-029', 0)} (dossier: 7 PARTIAL, 4 not confirmed).

## 3. Features not verified

- Class F: {S['class_master'].get('F', 0):,} master rows — 775 from the repackaged 1DM+ copy only (held until DT-002 or a genuine APK), the rest with no admissible record.
- Class E: {S['class_master'].get('E', 0):,} master rows (store listings, marketing pages, single secondary sources).
- {selfc} class A–D rows whose own text says part of the claim is unverified (confidence capped Low; split the verified and unverified parts).
- Tier 1 results NOT FOUND ({uc.get('TIER1 NOT FOUND', 0)}) and CONTRADICTED ({uc.get('TIER1 CONTRADICTED', 0)}): the product's claim is not counted.

## 4. Unresolved items

| Item | Status | Owner |
|---|---|---|
| RTF-0005 DPI-circumvention transport | EXCLUDED pending sponsor (SP-A); not staged | Sponsor |
| RTF-0006 update signed with the same key | Criterion of NFR-COMP-06 / FR-294 (D-085), not a row | PR |
| C-0483 "hidden ad fraud and bundled adware" (EagleGet) | Wording unsupported (S5 shows disclosed bundling only) — reword | Phase 4 owner |
| Xunlei rows A-0110, A-0188, A-0426, A-0427, A-0476, C-0217, C-0502 | Desktop facts; relabel `found_in` "Xunlei (desktop)" proposed (not done: no D- ruling) | Board |
| 22 T0 rows without admissible ADM evidence | QC exception (Quality_Control_Record §5.3) | Board; DT-001 |
""" + NOTE('Created: first unverified-findings file (D-087 applied)')
open(DB + 'Unverified_Findings.md', 'w', encoding='utf-8').write(un)

# ------------------------------------------------------------------ Minimum baseline md
by = [b for b in BL if b['in_draft_baseline'] == 'YES']; lay = C.Counter(b['baseline_layer'] for b in by)
floor_p = C.Counter(FP.get(b['our_id'], {}).get('priority', '') for b in by if b['tier'] == 'T0')
mb = HDR('Verified Minimum Competitive Baseline — DRAFT (Wave 1, download module)', '4 — Competitive Baseline (draft; approval after Phase 5)', 'CB with the CQO',
         '`PROJECT_CONTROL/FEATURE_REGISTRY.csv`; `Minimum_Baseline.csv`; `Quality_Control_Record.md`; `Evidence_Coverage_Report.md`; `05_RED_TEAM/Red_Team_Report.md`, `Objection_Responses.md`',
         'Draft. Not approved by the Board or the sponsor. Built on dossiers that are themselves drafts; QC not yet passed (22 T0 exceptions)')
mb += f"""
**ملخص عربي.** هذه مسودة خط الأساس (المرحلة 4). القاعدة: تدخل الميزة إذا كان لها دليل من الفئات A–D من تطبيق دُقِّق، وكانت ممكنة تقنياً وقانونياً على Android وضمن النطاق. النتيجة {len(by):,} ميزة من أصل {len(MR):,}: الحد الأدنى (الموجود في ADM بدليل مقبول) {lay.get('FLOOR (in ADM)', 0)} ميزة، وميزات Android التنافسية {lay.get('ANDROID COMPETITIVE', 0)}، وميزات مأخوذة من تطبيقات سطح المكتب {lay.get('DESKTOP-DERIVED (desktop only today)', 0)}. لم يُعتمد شيء بعد؛ الاعتماد للمجلس بعد المرحلة 5، ثم قرار الراعي.

Status: **DRAFT ISSUED {DATE} — NOT APPROVED.** Row list: `Minimum_Baseline.csv` (column `in_draft_baseline`).

## 1. Baseline rule (as in the template, made operational)

A master row enters the draft baseline when all hold:
1. Evidence class A–D, from at least one **audited** application (full-form dossier: {', '.join(aud)}). Documentation-only dossiers do not count (D-082 (3), D-086, D-087).
2. The row is a feature in scope: not excluded as circumvention (D-082 (2)), not DEFERRED or OUT OF CURRENT SCOPE (§25), not an alias, UI string or APK annex item, not held on 1DM+ evidence (D-079 (5)).
3. A T0 row also needs admissible ADM evidence (QC check 8).

Class E and F items are listed separately (`Unverified_Findings.md`). Feasibility levels (high/medium/low) are kept as attributes; only "restricted or infeasible" excludes.

## 2. Result

| Layer | Meaning | Rows |
|---|---|---|
| FLOOR (in ADM) | T0 with admissible ADM evidence — the minimum: the product must match ADM here | {lay.get('FLOOR (in ADM)', 0)} |
| ANDROID COMPETITIVE | T1: in another Android app, A–D from an audited app | {lay.get('ANDROID COMPETITIVE', 0)} |
| DESKTOP-DERIVED | T2: desktop only today (separated, §21 condition 7) | {lay.get('DESKTOP-DERIVED (desktop only today)', 0)} |
| **Draft baseline** | | **{len(by):,}** |
| Not in the draft | see reasons below | {len(MR) - len(by):,} |

Class of the draft rows: """ + ', '.join(f'{k} {v}' for k, v in sorted(S['baseline_class'].items())) + f""". T3/T4 rows never enter: their evidence is from tools that were not audited.

Reasons a row is not in the draft (first reason): """ + '; '.join(f'{k} {v:,}' for k, v in S['baseline_no_reason'].most_common(8)) + f""".

Phase 8 already prioritised against an earlier list (Feature_Prioritization.csv). Floor rows by their Phase 8 priority: """ + ', '.join(f'{k} {v}' for k, v in floor_p.most_common()) + f""". Differences are listed for PR in `Phase8_Change_Proposals_from_Phase3_4.md`; Phases 8–10 must be re-derived from the approved baseline (RT-OBJ-001).

## 3. Completeness gate (Directive Part 2 §21)

| # | Condition | Status | Evidence |
|---|---|---|---|
| 1 | Discovery registry reviewed | MET (with conditions) | Phase 1 Verifier and batch 1X/1Y/1Z; D-080; staging registries promoted to live ({len(APPS)} apps, {len(TECS)} technologies) |
| 2 | All priority applications audited | **NOT MET** | {len(aud)} of 20 Tier 1 products audited in full; 5 documentation-only; {len(pending)} pending; 137 Tier 2 not audited (IR4-02) |
| 3 | All feature categories examined | PARTLY MET | Every working category has rows and A–D evidence; AI and later-wave domains are outside Wave 1 (D-075); NOT INVESTIGATED areas in Coverage §5 |
| 4 | Every finding has an evidence classification | MET | QC checks 6–7: one class A–F and a confidence per row |
| 5 | Unknown and unverified documented | MET | `Unverified_Findings.md` / `.csv` ({len(UF):,} items) |
| 6 | Duplicates reconciled | PARTLY MET | `Duplicate_Merge_Record.md`: all same-name groups decided; aliases and 4 overlaps await the Board |
| 7 | Desktop-only and Android-only separated | MET | Tier T2 and the matrix flags; DAP desktop relabelled (D-086) |
| 8 | Technical and legal restrictions assessed | PARTLY MET | Feasibility and implementation class per row; circumvention exclusions applied; per-row legal class not done (RT-OBJ-010); channel restrictions mostly NOT INVESTIGATED |
| 9 | Red Team gap analysis | MET (Phase 5) | Red_Team_Report.md; Objection_Responses.md |
| 10 | Database passed QC | **NOT MET** | Quality_Control_Record.md: 1 failing check (22 T0 rows) |

**Phase 4 exit (conditions 1–8 and 10): NOT MET** — conditions 2 and 10 fail; 3, 6, 8 partly met. The draft is issued so that the Board and the Red Team can review it.

## 4. Approval record — for the Board (left blank)

| Item | Entry |
|---|---|
| Reviewed by (Board seats) | |
| Date | |
| Decision (APPROVED / APPROVED WITH CONDITIONS / REJECTED — FURTHER RESEARCH REQUIRED) | |
| Conditions | |
| Decisions on: 22 T0 exceptions (QC §5.3) | |
| Decisions on: {len(ST)} staging rows (accept / reject each) | |
| Decisions on: same-name aliases and RT-OBJ-017 splits | |
| Sponsor decision (only the sponsor fills this) | |

Never record here that the sponsor approved anything unless the sponsor did.
""" + NOTE('Template replaced by the first draft baseline (it said NOT ESTABLISHED)')
open(DB + 'Minimum_Baseline.md', 'w', encoding='utf-8').write(mb)

# ------------------------------------------------------------------ All_Features.md
af = HDR('Master Feature Database — All Features (Markdown view)', '3 — Research Consolidation', 'CB', f'`PROJECT_CONTROL/FEATURE_REGISTRY.csv` (single source of truth), built from `04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv` (SHA-256 `{MSHA}`)',
         'Readable view regenerated from the registry; edit the registry, never this file')
af += f"""
**ملخص عربي.** هذا العرض المقروء لسجل الميزات: {len(MR):,} ميزة من القائمة الرئيسية و{len(ST)} صفاً مقترحاً (staging) لم يدخل القائمة بعد. لكل صف فئة دليل وثقة ومستوى.

Features recorded: **{len(MR):,} master rows + {len(ST)} staging rows = {len(REG):,}.**

## Canonical paths (RT-OBJ-021)

| Object | Canonical file | Note |
|---|---|---|
| Feature registry | `PROJECT_CONTROL/FEATURE_REGISTRY.csv` | single source of truth for Phase 3 onward |
| Registry source (master list) | `04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv` | byte copy of `/home/claude/out/baseline_master.csv`, which is the build output of `/home/claude/work/merge.py` with `master_overrides.csv`; the copy outside the tree is a working file, not a deliverable. SHA-256 in `Registry_Source_Manifest.csv` |
| Evidence records | `04_MASTER_FEATURE_DATABASE/Feature_Traceability.csv` | §3 |
| Matrix | `04_MASTER_FEATURE_DATABASE/Feature_Matrix.csv` | |

## Record format

The 27 template columns of `FEATURE_REGISTRY.csv` are unchanged in name and order. Phase 3 appended eight columns:

| Column | Meaning |
|---|---|
| our_id | Research row ID (A-/B-/C-/R-/X-/ADM-/FDM-/ODM-/TDM-/FLD-/TTL-) or STG- for staging rows |
| tier | T0 in ADM (with admissible evidence), T1 other Android app, T2 desktop only, T3 specialised tools, T4 outside download managers; staging rows UNTIERED |
| evidence_confidence | High / Medium / Low (Quality_Control_Record §2) |
| evidence_basis | Up to six admissible records: app:class/confidence (source) |
| admissible_records, excluded_records | Counts of records counted and not counted |
| row_type | MASTER or STAGING |
| phase3_note | Creation or correction note for the row |

`verification_status` uses the §2 vocabulary with "read, not tested" qualifiers; `priority` is copied from Phase 8 and marked "(Phase 8 draft)".

## Counts

| Domain | Rows | A | C | D | E | F |
|---|---|---|---|---|---|---|
"""
dc = C.Counter((r['feature_id'][2:5], r['evidence_class']) for r in REG)
for d in sorted({r['feature_id'][2:5] for r in REG}):
    af += f"| {d} | {S['dom'][d]:,} | " + ' | '.join(str(dc.get((d, k), 0)) for k in 'ACDEF') + ' |\n'
af += '\n## Features by domain\n'
for d in sorted({r['feature_id'][2:5] for r in REG}):
    af += f'\n### {d}\n\n| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |\n|---|---|---|---|---|---|---|\n'
    for r in sorted((x for x in REG if x['feature_id'][2:5] == d), key=lambda x: x['feature_id']):
        af += f"| {r['feature_id']} | {r['our_id']} | {r['standardized_feature_name'].replace('|', '/')[:80]} | {r['functional_category'][:28]} | {r['tier'][:10]} | {r['evidence_class']} / {r['evidence_confidence']} | {r['scope_status'][:40].replace('|', '/')} |\n"
af += NOTE('Template replaced by the regenerated view of the consolidated registry')
open(DB + 'All_Features.md', 'w', encoding='utf-8').write(af)

# ------------------------------------------------------------------ manifest
mf = [('04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv', 'Registry source: byte copy of /home/claude/out/baseline_master.csv (canonical in-tree copy, RT-OBJ-021)', 'python3 /home/claude/work/merge.py (with master_overrides.csv) then cp -p'),
      ('PROJECT_CONTROL/FEATURE_REGISTRY.csv', 'Consolidated feature registry (master + staging)', 'python3 -I /home/claude/work/p34/build_registry.py'),
      ('04_MASTER_FEATURE_DATABASE/Feature_Traceability.csv', 'Evidence records (§3)', 'build_registry.py'), ('04_MASTER_FEATURE_DATABASE/Feature_Matrix.csv', 'Comparison matrix', 'build_registry.py'),
      ('04_MASTER_FEATURE_DATABASE/Unverified_Findings.csv', 'Unverified findings list', 'build_registry.py'), ('04_MASTER_FEATURE_DATABASE/Duplicate_Merge_Record.csv', 'Duplicate and merge record', 'build_registry.py'),
      ('04_MASTER_FEATURE_DATABASE/Minimum_Baseline.csv', 'Draft baseline rows', 'build_registry.py'), ('PROJECT_CONTROL/APPLICATION_REGISTRY.csv', 'Live application registry (promoted)', 'promotion script (Phase 3/4)'),
      ('PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv', 'Live technology registry (promoted)', 'promotion script (Phase 3/4)')]
with open(DB + 'Registry_Source_Manifest.csv', 'w', encoding='utf-8', newline='') as f:
    w = csv.writer(f); w.writerow(['file', 'role', 'sha256', 'bytes', 'data_rows', 'generated_by', 'generated_at', 'note'])
    for p, role, gen in mf:
        n = len(rd(P + p)); w.writerow([p, role, sha(P + p), os.path.getsize(P + p), n, gen, DATE, f'Phase 3/4 consolidation {DATE} (CB with CQO); master SHA-256 {MSHA}'])
    w.writerow(['/home/claude/out/download-manager-features.xlsx', 'Workbook rebuilt from the master (outside the tree; not a deliverable)', sha('/home/claude/out/download-manager-features.xlsx'), os.path.getsize('/home/claude/out/download-manager-features.xlsx'), '', 'build_xlsx.py; recalc.py 0 errors', DATE, 'Working file'])
print('QC', [(c[0], c[2]) for c in checks]); print('pending', pending)
