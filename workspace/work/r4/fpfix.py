import csv,io,collections
F='/home/claude/project/BEYOND_ADM/08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv'
rows=list(csv.DictReader(open('/home/claude/work/r4/bak/Feature_Prioritization.csv',encoding='utf-8',newline='')))
H=list(rows[0].keys())
odm={r['id'] for r in csv.DictReader(open('/home/claude/work/r4/bak/master_overrides.csv',encoding='utf-8')) if r['field']=='notes_append' and r['value'].startswith('D-079: evidence only')}
C4='Correction round 4 (Verifier with PR, 2026-11-18): '
log=collections.Counter()
by={r['our_id']:r for r in rows}
for i in odm:
    r=by.get(i)
    if not r: log['odm_missing']+=1; continue
    log['odm_prev_'+r['evidence_status']]+=1
    log['odm_scope_'+r['scope_status'][:40]]+=1
    r['evidence_status']='unverified (repackaged source, D-082)'
    r['rationale']+=' '+C4+'IR4-03, D-082 (1): evidence status set to "unverified (repackaged source, D-082)"; tier provisional: rests only on inadmissible evidence (tier letter kept as a pointer, counts toward no T1 status).'
MV={
'A-0225':('T1','FR-035','R2 (build plan Phase 2: Android-market parity)','IR4-04: T0 -> T1 (ADM 14.0.38 has only a per-download Only-via-Wi-Fi flag, ADM-0105, which C-0132 carries at P0; mobile/roaming choice is in Loader Droid and Turbo DM 8.05 APK). T1 -> P1 by rule 6; no rule 8 trigger (build plan §5.3 Network lists Wi-Fi only, covered by C-0132). Moved FR-031 (R1a) -> FR-035 (R2, roadmap R2a).'),
'B-0625':('T1','FR-183','R2 (build plan Phase 2: Android-market parity)','IR4-04: T0 -> T1 (ADM 14.0.38 has only a per-download Only-via-Wi-Fi flag, carried by C-0132 at P0; per-link mobile/roaming choice is in Loader Droid). T1 -> P1 by rule 6; no rule 8 trigger (build plan §5.3 Scheduling lists charge and battery conditions only). Moved FR-178 (R1a) -> FR-183 (R2, roadmap R2a).'),
'A-0392':('T1','FR-062','R2 (build plan Phase 2: Android-market parity)','IR4-04: T0 -> T1 (ADM shows only count rows in Properties, carried by A-0390 at P0; peer list and piece map are in FDM Android, Flud, tTorrent APKs). T1 -> P1 by rule 6; no rule 8 trigger (build plan §5.3 Torrent lists file selection, seeding, force check and announce). Moved FR-050 (R1b) -> FR-062 (R2, roadmap R2a).'),
'C-0209':('T1','FR-237','R2 (build plan Phase 2: Android-market parity)','IR4-04: T0 -> T1 (ADM 14.0.38 theme is light/dark only; pure black is in Download Navi, AB DM, YTDLnis). T1 -> P1 by rule 6; no rule 8 trigger (build plan §5.3 Appearance lists light, dark, auto, colours). Moved FR-232 (R1a) -> FR-237 (R2, roadmap R2b). Evidence status likely: re-check before build.'),
'C-0112':('T1','FR-215','R2 (build plan Phase 2: Android-market parity)','IR4-04: T0 -> T1 (no ADM 14.0.38 evidence; one 2015 article on ADM 5.0.9, class D Low; segmented progress is in FDM Android and Turbo DM APKs). T1 -> P1 by rule 6; no rule 8 trigger (build plan §5.3 UI lists list, filters, sort, editor, speed graph, simple mode). Moved FR-201 (R1a) -> FR-215 (R2, roadmap R2b).'),
}
for i,(t,fr,rel,why) in MV.items():
    r=by[i]; log['moved '+i+' '+r['priority']+' '+r['fr_id']]+=1
    r['tier']=t; r['priority']='P1'; r['fr_id']=fr; r['release_phase']=rel
    r['rationale']=('T1 (other Android app): important advanced capability, Android-market parity. ' if t=='T1' else '')+C4+why+' Earlier: '+r['rationale']
r=by['A-0012']; r['tier']='T2'
r['rationale']=('Promoted to P0 (rule 8): build plan §5.3 Engine (segmented download, verified resume) and Download_Engine_Specification ES-02.5 require a hash-checked join of parts where the storage back-end has no positional write (SAF). '
  +C4+'IR4-04: T0 -> T2 (ADM evidence is two old third-party articles, class D Low; ADM 14.0.38 pre-allocates an empty file; IDM documents assembly, class A; 1DM+ inadmissible). P0 kept by rule 8, not by the T0 rule; U4 (ADM parity) no longer applies to this row. Earlier: '+r['rationale'])
r=by['A-0275']; r['rationale']+=' '+C4+'IR4-04: T0 kept on admissible evidence: ADM 14.0.38 string s395 (ADM-0117) says a site may need registration in ADM Browser before download (class D, Medium); cookie hand-over still needs device check DT-001.'
r=by['C-0499']; r['rationale']+=' '+C4+'IR4-04: ADM-0417 link rejected by merge review 2; only radio_lifetime shows a one-time option; prices unverified. Stays OUT OF CURRENT SCOPE.'
o=io.StringIO(newline=''); w=csv.DictWriter(o,fieldnames=H,lineterminator='\r\n'); w.writeheader(); w.writerows(rows)
open(F,'w',encoding='utf-8',newline='').write(o.getvalue())
for k,v in sorted(log.items()): print(k,v)
