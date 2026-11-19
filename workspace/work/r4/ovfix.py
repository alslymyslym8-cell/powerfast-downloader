import csv,io
F='/home/claude/work/master_overrides.csv'
rows=list(csv.DictReader(open('/home/claude/work/r4/bak/master_overrides.csv',encoding='utf-8',newline='')))
H=list(rows[0].keys())
odm=[r['id'] for r in rows if r['field']=='notes_append' and r['value'].startswith('D-079: evidence only from a repackaged')]
assert len(odm)==775
new=[]
for i in odm:
    new.append(dict(id=i,field='status',value='unverified (repackaged source, D-082)',reason='IR4-03 (correction round 4, Verifier with PR, 2026-11-18): D-082 (1), D-079 (5): only evidence is the third-party repackaged 1DM+ 20.0 APK, not an admissible source; was "confirmed"/"likely"'))
    new.append(dict(id=i,field='notes_append',value='tier provisional: rests only on inadmissible evidence',reason='IR4-03 (correction round 4): tier letter T1 kept as a pointer only; it counts toward no T1 status (D-079 (5), D-082 (1)); no new tier code introduced'))
R4='IR4-04 (correction round 4, Verifier with PR, 2026-11-18): '
T0=[
('A-0225','T1','',"T0 -> T1: ADM 14.0.38 has only a per-download Only-via-Wi-Fi flag (ADM-0105, now linked to C-0132 by adm_merge_review2.csv); per-download mobile/roaming choice is in Loader Droid and Turbo DM 8.05 APK (TDM-0142)"),
('B-0625','T1','',"T0 -> T1: ADM 14.0.38 has only a per-download Only-via-Wi-Fi flag (ADM-0105, now C-0132 by adm_merge_review2.csv); per-link mobile/roaming choice is in Loader Droid (team report)"),
('A-0392','T1','',"T0 -> T1: ADM shows only count rows in Properties (ADM-0137...0147, now A-0390 by adm_merge_review2.csv); peer list and piece map are in FDM Android 6.36.0 APK (FDM-0079), Flud (FLD-0111), tTorrent"),
('C-0209','T1','',"T0 -> T1: ADM 14.0.38 Theme offers light/dark only (ADM-0321 -> C-0207; ADM-0324 -> C-0244 by adm_merge_review2.csv); pure black theme is in Download Navi, AB DM, YTDLnis; ADM 12.3 changelog mention is an older version"),
('C-0112','T1','',"T0 -> T1: no ADM 14.0.38 string or delta row; ADM support is one 2015 article on ADM 5.0.9 (tapscape, class D Low); segmented progress is in FDM Android 6.36.0 APK (FDM-0073) and Turbo DM 8.05 APK (TDM-0059, TDM-0149)"),
('A-0012','T2','',"T0 -> T2: ADM support is two old third-party articles (tapscape 2015 on 5.0.9; afd-techtalk 2016), class D Low; ADM 14.0.38 pre-allocates an empty file (ADM-0184); IDM documents assembly (class A, desktop); 1DM+ evidence inadmissible (D-082). Stays P0 in Phase 8 by rule 8 (Download_Engine_Specification ES-02.5 join fallback)"),
]
for i,t,ev,why in T0:
    new.append(dict(id=i,field='tier',value=t,reason=R4+why))
    new.append(dict(id=i,field='adm_evidence',value=ev,reason=R4+'ADM link rejected by merge review 2 or never present; adm_evidence refreshed from the reviewed ADM map'))
    new.append(dict(id=i,field='notes_append',value='IR4-04: '+why,reason=R4+'tier decision recorded in the row'))
new.append(dict(id='A-0275',field='adm_evidence',value='ADM-0117',reason=R4+'stays T0: ADM 14.0.38 string s395 (ADM-0117, read directly in strings_default.xml): "Perhaps for downloading from this site requires registration in ADM Browser"'))
new.append(dict(id='A-0275',field='notes_append',value='IR4-04: T0 kept; ADM evidence ADM-0117 (s395: a site may need registration in ADM Browser before download); cookie hand-over itself not shown by static reading (DT-001)',reason=R4+'A-0275 had no APK ID'))
new.append(dict(id='C-0499',field='notes_append',value='IR4-04: ADM-0417 link rejected by merge review 2 (row is market data); ADM-0417 radio ids include radio_lifetime, so a one-time option exists, but prices are filled at run time and not read; price figures unverified; payment out of current scope (not prioritised)',reason=R4+'T0 kept on record only: OUT OF CURRENT SCOPE (payment)'))
rows+=new
o=io.StringIO(newline=''); w=csv.DictWriter(o,fieldnames=H,lineterminator='\r\n'); w.writeheader(); w.writerows(rows)
open(F,'w',encoding='utf-8',newline='').write(o.getvalue())
print(len(rows),len(new))
