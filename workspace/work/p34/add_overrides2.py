import csv
OV='/home/claude/work/master_overrides.csv'
ex=list(csv.DictReader(open(OV,encoding='utf-8')))
assert not any('RT-OBJ-008' in o['reason'] and o['reason'].startswith('Phase 3/4') for o in ex)
m={r['id']:r for r in csv.DictReader(open('/home/claude/out/baseline_master.csv',encoding='utf-8-sig'))}
R='Phase 3/4 consolidation (CB with CQO, 2026-11-18): '
n=[]
def add(i,f,v,why): n.append(dict(id=i,field=f,value=v,reason=R+why))
add('R-0078','tier','T1','RT-OBJ-008: KOReader (Android e-reader) browses and downloads from OPDS catalogues (05_RED_TEAM/Red_Team_Report.md RT-OBJ-008, source https://ocdevel.com/blog/20261013-ereader-opds-rss-calibre-koreader, 2026-10-13; read by the Red Team, not re-read here)')
add('R-0078','found_in',m['R-0078']['found_in']+'; KOReader','RT-OBJ-008: KOReader added as the Android app (Red Team source)')
add('R-0078','notes_append','Phase 3/4: T4 -> T1 (RT-OBJ-008): KOReader browses OPDS catalogues on Android (Red Team source, ocdevel.com 2026-10-13); N-050 folded here','RT-OBJ-008 tier decision recorded in the row')
add('A-0152','tier','T4','RT-OBJ-008: HTTP/2 is supported by Android libraries named in found_in (OkHttp, Cronet); no Android download manager in our sources documents it; "desktop only" (T2) was wrong. T4 = outside download managers')
add('A-0152','notes_append','Phase 3/4: T2 -> T4 (RT-OBJ-008): Android libraries OkHttp and Cronet support HTTP/2; no Android download manager found documenting it','RT-OBJ-008 tier decision recorded in the row')
add('A-0017','adm_evidence','','RT-OBJ-008: stale ADM IDs ADM-0196/ADM-0197 cleared; the ADM claim was removed (adm_tier_fixes.csv remove_ADM_claim)')
add('A-0017','notes_append','Phase 3/4: stale adm_evidence ADM-0196;ADM-0197 cleared (RT-OBJ-008)','RT-OBJ-008')
for i,fid,txt in [('A-0123','FDM-0174',"Snail mode switch: 'Frees up as much Internet bandwidth as possible without stopping downloads'"),('A-0521','FDM-0182',"Pause slow downloads: 'Speed does not exceed' threshold 'for' duration")]:
    add(i,'status','confirmed',f'RT-OBJ-006/008: FDM Android 6.36.0 APK {fid} (research/fdm_apk_delta.csv, status confirmed) shows the feature; 02_INDIVIDUAL_AUDITS/FDM/AND-006_Dossier.md conflict C5 proposes the raise (class D Medium, D-079). Desktop FDM stays UNKNOWN (DSK-003 dossier)')
    add(i,'notes_append',f'Phase 3/4: status unverified -> confirmed for FDM Android only ({fid}, static APK reading, class D Medium); FDM desktop UNKNOWN','RT-OBJ-006/008 recorded in the row')
for i,txt in [('A-0434','the directdl hoster-link part is unlocking (class (a), EXCLUDED, D-082 (2)); the transfer part stays class (c) with counsel'),('A-0436','the web-download (hoster link) part is unlocking (class (a), EXCLUDED, D-082 (2)); the torrent/Usenet part stays class (c) with counsel')]:
    add(i,'notes_append',f'Phase 3/4: split proposed (RT-OBJ-010/017, IR4-11): {txt}; child staging rows STG-SPLIT-{i}-1 and -2 in FEATURE_REGISTRY.csv','RT-OBJ-010/017 legal split recorded')
for i in ['A-0174','R-0021','A-0405','A-0184','B-0675']:
    add(i,'notes_append',f'Phase 3/4: bundled row (RT-OBJ-017); split proposed into staging rows STG-SPLIT-{i}-n in FEATURE_REGISTRY.csv; this row becomes an umbrella header once the Board accepts the split','RT-OBJ-017 split recorded')
with open(OV,'a',encoding='utf-8',newline='') as f: csv.DictWriter(f,fieldnames=['id','field','value','reason']).writerows(n)
print('added',len(n))
