import csv,pickle,re
OV='/home/claude/work/master_overrides.csv'
rows,_,_=pickle.load(open('/home/claude/work/merged.pkl','rb'))
by={r['id']:r for r in rows}
existing=list(csv.DictReader(open(OV,encoding='utf-8')))
assert not any('Phase 3/4' in o['reason'] for o in existing), 'already applied'
new=[]
R='Phase 3/4 consolidation (CB with CQO, 2026-11-18): '
ret={
'B-0579':('T1','T0 -> T1: no admissible ADM evidence for a preferred app per file type. ADM-0034 (s111 "Open", system chooser) was moved to C-0082/C-0081 by adm_merge_review2.csv (verdict WRONG for B-0579); the ADM open action is C-0082 (T0). Per-type default apps: genuine 1DM web research (team2_idm_1dm.md D-135, Play listing and changelog) and Download Navi / AB DM (market baseline); the 1DM+ APK is a pointer only (D-082). Overlaps C-0082 and C-0306'),
'C-0062':('T1','T0 -> T1: the tap-on-item start/stop gesture is not shown by static reading of ADM 14.0.38 (adm_merge_review2.csv: ADM-0024/0025/0034 are context-menu actions; Tier1 NOT FOUND). Tap on a finished item is master row C-0123 (T0, ADM-0050, s813 "Open or download again?"). Per-row start/pause control read in FDM Android 6.36.0 APK (FDM-0015) and Flud 1.8.3.1 APK (FLD-0097); gesture on ADM needs DT-001'),
'C-0142':('T1','T0 -> T1: no ADM notification-channel ID or name was read (strings s227 "Service icon" and s231 "Icons downloads" are setting labels, ADM-0239/ADM-0247, now C-0136/C-0139/C-0148); the only ADM source is an APKMirror listing of ADM 7.5.2 (team1 S8, class E, old version); Tier1 NOT FOUND. Channels read in FDM Android (FDM-0239), Flud (FLD-0030), tTorrent Lite (TTL-0121); Turbo DM likely (TDM-0056)'),
'C-0206':('T1','T0 -> T1: no ADM delta row shows the Material style (ADM-0321 is the light/dark theme, now C-0207, verdict WRONG for C-0206 in adm_merge_review2.csv; Tier1 NOT FOUND). ADM Material You toggle s1081 (ADM-0319) is master row C-0212 (T0). Material controls read in FDM Android 6.36.0 APK (FDM-0252); team1 S13/S33 web sources not re-read'),
'C-0467':('T4','T0 -> T4: the only ADM source is a blind-users download site (team1 S42b, class E, status likely; Tier1 NOT FOUND); no surveyed download manager documents screen-reader support (team1 2.17); 1DM+ ODM-0173 is inadmissible (D-082). The requirement rests on the sponsor quality list (Research_Standards §18 "accessibility"), not on a competitor, hence T4 (outside download managers)'),
}
for i,(t,why) in ret.items():
    assert by[i]['tier']=='T0', i
    new.append(dict(id=i,field='tier',value=t,reason=R+'leftover T0 P0 row without admissible ADM evidence (IR4-04): '+why))
    new.append(dict(id=i,field='notes_append',value='Phase 3/4: '+why,reason=R+'tier decision recorded in the row'))
# 13 rows no longer raised by a 1DM+ match (merge.py fix)
for r in rows:
    if 'odm_raise_blocked' in r:
        new.append(dict(id=r['id'],field='notes_append',value=f"Phase 3/4: tier stays {r['tier']}; the 1DM+ 20.0 APK match is a pointer only and no longer raises the tier to T1 (D-079 (5), D-082 (1); merge.py fix)",reason=R+'merge.py ODM_tier_to_T1 removed (IR4-03)'))
# DAP desktop relabel (D-086)
dap='A-0114, A-0130, A-0020, A-0108, A-0139, A-0160, A-0165, A-0237, A-0246, A-0283, A-0284, A-0254, A-0448, A-0544, A-0545, A-0549, B-0083, B-0048, B-0051, B-0124, B-0307, B-0468, B-0553, B-0569, B-0520, B-0531, B-0562, B-0593, B-0642, B-0594, B-0610, B-0646, B-0732, C-0023, C-0085, C-0125, C-0094, C-0038, C-0178, C-0259, C-0260, C-0356, C-0374, C-0390, C-0397, C-0414, C-0483'.split(', ')
assert len(dap)==47 and len(set(dap))==47
for i in dap:
    parts=[p.strip() for p in by[i]['found_in'].split(';') if p.strip()]
    np=[('DAP (desktop)' if p in ('DAP','DAP (desktop)') else p) for p in parts]
    if not any(p=='DAP (desktop)' for p in np): print('no DAP token',i,by[i]['found_in']); continue
    np=list(dict.fromkeys(np))
    v='; '.join(np)
    if v!=by[i]['found_in']:
        new.append(dict(id=i,field='found_in',value=v,reason=R+'D-086: DAP desktop (DSK-010, SpeedBit) relabelled "DAP (desktop)"; not the Android product AND-004 (02_INDIVIDUAL_AUDITS/Other_Applications/AND-004_Dossier.md l.134)'))
    else: new.append(dict(id=i,field='notes_append',value='Phase 3/4: "DAP (desktop)" label confirmed (D-086)',reason=R+'D-086 relabel: already labelled'))
with open(OV,'a',encoding='utf-8',newline='') as f:
    w=csv.DictWriter(f,fieldnames=['id','field','value','reason']); w.writerows(new)
print('added',len(new))
