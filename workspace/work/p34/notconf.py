import re,csv,sys
D='/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/Other_Applications/'
apps={'AND-003':'Download Navi','AND-004':'Download Accelerator Plus (Android)','AND-005':'Turbo DM','AND-007':'Loader Droid','AND-050':'Xunlei (Android)','DSK-004':'XDM','DSK-005':'Motrix','DSK-006':'Persepolis','DSK-007':'uGet','DSK-009':'EagleGet','ADJ-001':'yt-dlp','DSK-029':'qBittorrent'}
out=[]
pat=re.compile(r'NOT CONFIRMED|Not confirmed|Contradicted|Not found|Partly|PARTIAL', re.I)
for a,n in apps.items():
    txt=open(D+a+'_Dossier.md',encoding='utf-8').read().split('\n')
    for ln,l in enumerate(txt,1):
        if not l.startswith('|'): continue
        cells=[c.strip() for c in l.strip('|').split('|')]
        if len(cells)<2: continue
        ids=re.findall(r'\b[ABCRX]-\d{4}\b',cells[0])
        if not ids: continue
        rest=' | '.join(cells[1:])
        m=pat.search(rest)
        if not m: continue
        if any(c.startswith('CONFIRMED') for c in cells[1:]): continue
        if a=='AND-004': continue  # handled below
        verdict=('PARTLY CONFIRMED' if re.match(r'.*\|\s*(Confirmed|PARTIAL)',rest) and 'NOT CONFIRMED' not in rest else None) or ('CONTRADICTED' if re.search(r'contradicted',rest,re.I) and not re.search(r'not confirmed',rest,re.I) else ('PARTLY CONFIRMED' if re.search(r'^\s*Partly|\bPartly\b',rest) and not re.search('NOT CONFIRMED',rest) else ('NOT FOUND' if re.search('Not found',rest) else 'NOT CONFIRMED')))
        for i in ids: out.append(dict(our_id=i,app_id=a,application=n,verdict=verdict,dossier_line=f'02_INDIVIDUAL_AUDITS/Other_Applications/{a}_Dossier.md l.{ln}',finding=rest[:300]))
# tables that follow a "Not confirmed (n):" sentence (AND-007, AND-050)
for a in ['AND-007','AND-050']:
    t=open(D+a+'_Dossier.md',encoding='utf-8').read().split('\n'); on=False
    for ln,l in enumerate(t,1):
        if re.search(r'\*\*Not confirmed',l): on=True; continue
        if on and l.startswith('|'):
            cells=[c.strip() for c in l.strip('|').split('|')]
            ids=re.findall(r'\b[ABCRX]-\d{4}\b',cells[0])
            for i in ids: out.append(dict(our_id=i,app_id=a,application=apps[a],verdict='NOT CONFIRMED',dossier_line=f'02_INDIVIDUAL_AUDITS/Other_Applications/{a}_Dossier.md l.{ln}',finding=' | '.join(cells[1:])[:300]))
        elif on and l.strip()=='' : pass
        elif on and not l.startswith('|') and l.strip(): on=False
# AND-005 conflicts table (APK 8.05 contradicts earlier claims)
for i,v,f,ln in [('B-0207','CONTRADICTED','Custom User-Agent: only Android / Desktop choice via hidden key and Desktop Site (conflict C3)',138),('B-0223','PARTLY CONFIRMED','Content blocker: domain allow / block list, popup blocking, image switch; no script or cosmetic filters (conflict C4)',139),('C-0479','CONTRADICTED','Firebase SDK not bundled; AdMob + UMP only (conflict C6)',141)]:
    out.append(dict(our_id=i,app_id='AND-005',application=apps['AND-005'],verdict=v,dossier_line=f'02_INDIVIDUAL_AUDITS/Other_Applications/AND-005_Dossier.md l.{ln}',finding=f))
# AND-004 prose lists (l.132, l.134)
t=open(D+'AND-004_Dossier.md',encoding='utf-8').read().split('\n')
for ln,l in enumerate(t,1):
    if 'Not confirmed (5):' in l:
        for i in ['B-0117','B-0734','C-0430','C-0477','C-0479']: out.append(dict(our_id=i,app_id='AND-004',application=apps['AND-004'],verdict='NOT CONFIRMED',dossier_line=f'02_INDIVIDUAL_AUDITS/Other_Applications/AND-004_Dossier.md l.{ln}',finding='Android-labelled DAP claim not confirmed by the store listing (S1); see dossier'))
    if 'Not confirmed in this dossier' in l:
        for i in re.findall(r'[ABC]-\d{4}',l.split('Proposal')[0]): out.append(dict(our_id=i,app_id='DSK-010',application='DAP (desktop, SpeedBit)',verdict='NOT CONFIRMED (desktop product not audited)',dossier_line=f'02_INDIVIDUAL_AUDITS/Other_Applications/AND-004_Dossier.md l.{ln}',finding='Describes the SpeedBit desktop product (team3 §1.15); relabelled "DAP (desktop)" by D-086; not confirmed in any dossier'))
# DSK-009 prose (l.80)
t=open(D+'DSK-009_Dossier.md',encoding='utf-8').read().split('\n')
for ln,l in enumerate(t,1):
    if '**3 not confirmed:**' in l:
        for i,f in [('B-0117','S4 only says the exported list can be imported again, not an arbitrary link file'),('C-0179','S5 names a TaskMonitor but not that it floats'),('C-0483','"hidden ad fraud" unsupported; disclosed bundling only (S5); wording to be reviewed')]:
            out.append(dict(our_id=i,app_id='DSK-009',application='EagleGet',verdict='NOT CONFIRMED',dossier_line=f'02_INDIVIDUAL_AUDITS/Other_Applications/DSK-009_Dossier.md l.{ln}',finding=f))
# de-dup
seen=set(); res=[]
for r in out:
    k=(r['our_id'],r['app_id'])
    if k in seen: continue
    seen.add(k); res.append(r)
if __name__=='__main__':
    import collections
    print(len(res), collections.Counter(r['app_id'] for r in res))
    for r in res:
        if r['app_id'] not in ('DSK-010',): print(r['app_id'],r['our_id'],r['verdict'],r['finding'][:90])
