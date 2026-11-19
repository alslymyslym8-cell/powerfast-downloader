import csv, re, os, collections
R='/home/claude/research/'
def load(f): return list(csv.DictReader(open(R+f,encoding='utf-8')))
COLS=['id','category','subcategory','feature_en','description_ar','description_en','found_in','tier','android_feasibility','status','notes']
rows=[]
for f in 'ABC': rows+=load(f'baseline_{f}.csv')
by={r['id']:r for r in rows}
for r in rows: r['adm_evidence']=''; r['origin']='market baseline'
log=collections.Counter()
# tier fixes
for t in load('adm_tier_fixes.csv'):
    r=by.get(t['baseline_id'])
    if not r: log['fix_missing_id']+=1; continue
    ch=t['change']
    if ch=='upgrade_to_T0':
        r['tier']='T0'
        if 'ADM' not in r['found_in']: r['found_in']=('ADM 14.0.38; '+r['found_in']).strip('; ')
    elif ch=='remove_ADM_claim':
        r['tier']=t['new_tier'] or r['tier']
        parts=[p.strip() for p in r['found_in'].split(';') if p.strip() and not p.strip().upper().startswith('ADM')]
        r['found_in']='; '.join(parts)
        r['notes']=(r['notes']+' | ADM claim removed: contradicted by ADM 14.0.38 APK').strip(' |')
    if t.get('corrected_description_en'): r['description_en']=t['corrected_description_en']
    if t.get('corrected_description_ar'): r['description_ar']=t['corrected_description_ar']
    if t.get('evidence_adm_id'): r['adm_evidence']=t['evidence_adm_id']
    log[ch]+=1
# ADM rows
adm={r['id']:r for r in load('adm_apk_delta.csv')}
admsheet=[]
for m in load('adm_merge_map.csv'):
    a=adm[m['adm_id']]; d=m['decision']; umb=m['reason'].lower().startswith('umbrella')
    feas=a['android_feasibility']; 
    if feas.startswith('feasible'):
        extra=feas[len('feasible'):].strip(' ;')
        a['android_feasibility']='medium' if extra and 'not required' not in extra else 'high'
        if extra: a['notes']=(a['notes']+' | '+extra).strip(' |')
    if d=='NEW' or (d=='MATCH' and umb):
        n=dict(a); n['area_adm']=a['category']; n['category']=m['target_category'] or a['category']
        n['adm_evidence']=a['id']; n['origin']='ADM APK (new row)' if d=='NEW' else 'ADM APK (split from umbrella row '+m['baseline_ids']+')'
        rows.append(n); log['adm_added_'+('new' if d=='NEW' else 'umbrella')]+=1
    elif d=='MATCH':
        for b in m['baseline_ids'].split(';'):
            b=b.strip()
            if b in by:
                r=by[b]; r['adm_evidence']=(r['adm_evidence']+'; '+a['id']).strip('; ')
                if r['tier']!='T0': r['tier']='T0'; log['tier_T0_via_match']+=1
        log['adm_matched']+=1
    else: log['adm_noise']+=1
    admsheet.append(dict(a, decision=d, baseline_ids=m['baseline_ids'], reason=m['reason']))
# audit additions (skip threat-model requirements: not product features; security planning skipped by client)
for x in load('baseline_additions.csv'):
    if x['found_in'].lower().startswith('none found'): log['x_skipped_threat_model']+=1; continue
    x['adm_evidence']=''; x['origin']='completeness audit'; rows.append(x); log['x_added']+=1
# requirement additions
if os.path.exists(R+'requirements_additions.csv'):
    for x in load('requirements_additions.csv'):
        x['adm_evidence']=''; x['origin']='client requirements gap'; rows.append(x); log['r_added']+=1

# other app APK inventories
for pre,dfile,mfile,idc,app in [('FDM','fdm_apk_delta.csv','fdm_merge_map.csv','fdm_id','FDM Android 6.36.0'),('ODM','onedm_apk_delta.csv','onedm_merge_map.csv','odm_id','1DM+ 20.0'),('TDM','turbodm_apk_delta.csv','turbodm_merge_map.csv','tdm_id','Turbo Download Manager 8.05'),('TOR','torrent_apps_delta.csv','torrent_apps_merge_map.csv','app_id','')]:
    if not (os.path.exists(R+dfile) and os.path.exists(R+mfile)): continue
    by={r['id']:r for r in rows}
    d={r['id']:r for r in load(dfile)}
    for m in load(mfile):
        a=d.get(m[idc]); dec=m['decision'].strip().upper()
        if not a: log[pre+'_missing']+=1; continue
        appn=app or a['found_in']
        if dec=='NEW':
            n=dict(a); n['category']=m['target_category'] or a['category']; n['adm_evidence']=''; n['origin']=appn+' APK (new row)'
            rows.append(n); log[pre+'_new']+=1
        elif dec=='MATCH':
            for b in m['baseline_ids'].split(';'):
                b=b.strip(); r=by.get(b)
                if not r: continue
                if appn not in r['found_in']:
                    r['found_in']=(r['found_in']+'; '+appn+' (APK)').strip('; ')
                if r['tier'] in ('T2','T3','T4'):
                    # Phase 3 fix 2026-11-18 (D-079 (5), D-082 (1), IR4-03): the 1DM+ copy is a third-party
                    # repackaged APK, not admissible evidence; a 1DM+ match is a pointer only and raises no tier.
                    if pre=='ODM': log['ODM_tier_raise_blocked']+=1; r['odm_raise_blocked']=r['tier']
                    else: r['tier']='T1'; log[pre+'_tier_to_T1']+=1
            log[pre+'_match']+=1
        elif dec.startswith('DUP'): log[pre+'_dup']+=1
        else: log[pre+'_noise']+=1

# corrections found by APK readings
corr={'A-0001':'Turbo DM 8.05 APK: connection cap is 9, not 10.','C-0479':'Turbo DM 8.05 APK: no Firebase SDK bundled.','B-0207':'Turbo DM 8.05 APK: only an Android/Desktop User-Agent choice, no custom string.','B-0223':'Turbo DM 8.05 APK: blocker is a domain list with hosts import, no cosmetic or script filtering.','B-0590':'Turbo DM 8.05 APK: no scheduler; Turbo DM claim removed.','A-0017':'Turbo DM 8.05 APK: Turbo mode is "Maximize All Open Connections", not multi-source.'}
for r in rows:
    if r['id'] in corr:
        r['notes']=(r['notes']+' | CORRECTION: '+corr[r['id']]).strip(' |'); log['corrections']+=1
        if r['id']=='B-0590':
            r['found_in']='; '.join(p.strip() for p in r['found_in'].split(';') if p.strip() and 'turbo' not in p.lower())

# 1DM+ corrections from the merge review
import os as _os
if _os.path.exists(R+'onedm_corrections.csv'):
    oc={c['baseline_id']:c for c in load('onedm_corrections.csv')}
    for r in rows:
        c=oc.get(r['id'])
        if not c: continue
        r['notes']=(r['notes']+' | CORRECTION (1DM+ 20.0 APK): '+c['correction_note']).strip(' |'); log['odm_corrections']+=1
        if c['found_in_action'].strip()=='remove_1DM':
            r['found_in']='; '.join(p.strip() for p in r['found_in'].split(';') if p.strip() and '1dm' not in p.lower())
# dedupe cross-file pairs
by={r['id']:r for r in rows}
txt=open(R+'baseline_audit.md',encoding='utf-8').read()
sec=txt.split('## 8. Cross-file duplicates')[1].split('## 9.')[0]
tables=re.split(r'\n\|\s*Row 1\s*\|',sec)
first=tables[1] if len(tables)>1 else ''
# stop at a blank line followed by prose (end of first table)
first=first.split('\n\n')[0]
pairs=re.findall(r'\|\s*([ABC]-\d{4})\s*\|\s*([ABC]-\d{4})\s*\|',first)
parent={}
def find(x):
    while parent.get(x,x)!=x: x=parent[x]
    return x
for a,b in pairs:
    ra,rb=find(a),find(b)
    if ra!=rb: parent[rb]=ra
groups=collections.defaultdict(list)
for i in {x for p in pairs for x in p}: groups[find(i)].append(i)
drop=set()
for g in groups.values():
    g=[i for i in g if i in by]
    if len(g)<2: continue
    # sync pass 2026-11-18 evening: deterministic tie-break. Ties (same tier, same description length) were
    # broken by set order, so survivors changed from run to run (hash randomisation). PREF = survivors of the
    # frozen 18:34 baseline used by Feature_Prioritization.csv (merge review 2); then lowest ID.
    PREF={'A-0120','B-0027','B-0613','A-0447','B-0134','C-0256','C-0267'}
    g.sort(key=lambda i:(by[i]['tier'],-len(by[i]['description_en']),i not in PREF,i))
    keep=by[g[0]]
    for i in g[1:]:
        o=by[i]
        fi=[p.strip() for p in (keep['found_in']+';'+o['found_in']).split(';') if p.strip()]
        keep['found_in']='; '.join(dict.fromkeys(fi))
        keep['adm_evidence']='; '.join(dict.fromkeys([p.strip() for p in (keep['adm_evidence']+';'+o['adm_evidence']).split(';') if p.strip()]))
        keep['notes']=(keep['notes']+' | merged duplicate '+i).strip(' |')
        drop.add(i); log['dup_dropped']+=1
rows=[r for r in rows if r['id'] not in drop]
log['pairs_parsed']=len(pairs)
# --- accepted staging rows (Board ruling D-088 (2), 2026-11-18): rows proposed in Phase 2-5 and held as STAGING in the
# registry enter the master with ids S-0001... (file written by /home/claude/work/d088/step1_accept.py; extra columns ignored)
_acc='/home/claude/work/accepted_staging_rows.csv'
if os.path.exists(_acc):
    for x in csv.DictReader(open(_acc,encoding='utf-8')):
        rows.append({k:x[k] for k in COLS+['adm_evidence','origin']}); log['d088_accepted_staging']+=1
tiername={'T0':'T0 موجود في ADM (الحد الأدنى)','T1':'T1 في تطبيق Android آخر','T2':'T2 في سطح المكتب فقط','T3':'T3 في أدوات متخصصة فقط','T4':'T4 خارج مديري التحميل'}
# --- overrides (Board rulings applied after merge; file: master_overrides.csv id,field,value,reason) ---
import os
_ov='/home/claude/work/master_overrides.csv'
if os.path.exists(_ov):
    _byid={r['id']:r for r in rows}
    for o in csv.DictReader(open(_ov,encoding='utf-8')):
        r=_byid.get(o['id'])
        if r is None: log['override_missing']+=1; continue
        if o['field']=='notes_append': r['notes']=(r.get('notes','')+' | '+o['value']).strip(' |')
        else: r[o['field']]=o['value']
        log['override_applied']+=1
OUT=COLS+['adm_evidence','origin']
rows.sort(key=lambda r:(r['category'],r['tier'],r['id']))
with open('/home/claude/out/baseline_master.csv','w',encoding='utf-8-sig',newline='') as f:
    w=csv.DictWriter(f,fieldnames=OUT,extrasaction='ignore'); w.writeheader(); w.writerows(rows)
print(dict(log)); print('master rows',len(rows))
print(collections.Counter(r['tier'] for r in rows)); print(collections.Counter(r['status'] for r in rows))
c=collections.Counter(r['category'] for r in rows)
pass
import pickle; pickle.dump((rows,admsheet,OUT),open('merged.pkl','wb'))
