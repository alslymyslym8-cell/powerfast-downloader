import csv,re,collections,sys,json
sys.path.insert(0,'/home/claude/work')
from frparse import parse_fr
from sim import toks,score2 as score,body,rows_of,tctext
P='/home/claude/project/BEYOND_ADM/'
FRP=P+'08_PRODUCT_REQUIREMENTS/Functional_Requirements.md'
CSVP=P+'03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv'
SRC='/home/claude/work/Test_Case_Inventory_staging.csv'  # original 617 (backup)
TH=0.32
frs,order,L=parse_fr(FRP)
with open(SRC,encoding='utf-8',newline='') as fh:
    rd=csv.DictReader(fh); FIELDS=rd.fieldnames; T=list(rd)
assert len(T)==617
TI={t['test_case_id']:t for t in T}
def envpick(prefix): return next(t['environment_required'] for t in T if t['environment_required'].startswith(prefix))
ENV_RIG=envpick('JVM unit/property tests plus local fault-injection')
ENV_DEV=envpick('Reference device matrix (Testing_QA_Plan §5): Pixel')
ENV_CI=envpick('CI on every merge')
ENV_DOC='Document review: re-check of the row against its cited source and the R0 device inventory of ADM (build plan §5.2); no build needed for the source part'
# ---------- criteria
SKIP=('Universal criteria','Essential safety','Rows with evidence status','Row-level criteria')
def specific(f):
    out=[]
    for n,(i,c) in enumerate(f['criteria'],1):
        if f['pri']=='P0':
            if c.startswith('['): out.append((n,c))
        else:
            if not c.startswith(SKIP): out.append((n,c))
    return out
# ---------- candidate tcs
tcfr=collections.defaultdict(set); tcrow=collections.defaultdict(set)
for t in T:
    rf=t['related_feature_ids']
    for f in re.findall(r'FR-\d{3}',rf): tcfr[f].add(t['test_case_id'])
    for r in re.findall(r'\b[A-Z]{1,4}-\d{4}\b',rf): tcrow[r].add(t['test_case_id'])
children=collections.defaultdict(list)
for k,f in frs.items():
    if f['split']: children[f['split']].append(k)
def cited(k):
    l=L[frs[k]['testline']]; return set(re.findall(r'TC-\d{5}',l))
def is_parity(t): return 'criteria U1, U4' in t['scenario'] or t['scenario'].endswith('ADM parity and reference-device coverage (criteria U1, U4)')
# scope retirements (excluded security content)
SCOPE_RETIRE={}
for t in T:
    if 'WebView hardening checklist' in t['scenario'] and 'Safe Browsing' in t['steps']:
        SCOPE_RETIRE[t['test_case_id']]='steps check Safe Browsing and JavaScript-bridge settings, which were removed as dedicated security work (System_Architecture §9.7 items 1-2; alignment decision OD-3)'
SCOPE_RETIRE['TC-00575']='expected result requires fuzzing of exported components, removed from NFR-SAF-04 in correction round 1 (review F-8); replaced by a scripted-intent case'
def cands(k):
    f=frs[k]; s=set(tcfr[k])|cited(k)
    if f['split']: s|=tcfr[f['split']]
    for c in children[k]: s|=tcfr[c]
    for r in f['rows']: s|=tcrow[r]
    return [TI[x] for x in sorted(s) if x in TI]
# ---------- matching
match=collections.defaultdict(list)     # (fr,n) -> [tc]
tcmatched=collections.defaultdict(set)  # tc -> {(fr,n)}
for k in frs:
    for n,c in specific(frs[k]):
        explicit=set(re.findall(r'TC-\d{5}',c))
        for t in cands(k):
            tid=t['test_case_id']
            if tid in SCOPE_RETIRE: continue
            if is_parity(t): continue
            sc=score(c,t)
            if sc>=TH or tid in explicit:
                match[(k,n)].append(tid); tcmatched[tid].add((k,n))
# parity cases cite for their FR (universal criteria U1/U4)
parity=collections.defaultdict(list)
for t in T:
    if is_parity(t) and t['test_case_id'] not in SCOPE_RETIRE:
        for f in re.findall(r'FR-\d{3}',t['related_feature_ids']): parity[f].append(t['test_case_id'])
# ---------- retire decisions
retired={}
for t in T:
    tid=t['test_case_id']
    if tid in SCOPE_RETIRE: retired[tid]=SCOPE_RETIRE[tid]; continue
    fr_refs=re.findall(r'FR-\d{3}',t['related_feature_ids'])
    other=re.search(r'NFR-|PS-\d|SPIKE-DEFECT',t['related_feature_ids'])
    if not fr_refs or other or is_parity(t): continue
    if tcmatched.get(tid): continue
    pris={frs[f]['pri'] for f in fr_refs if f in frs}
    if not pris & {'P0','P1'}: continue
    best=0
    for f in fr_refs:
        for n,c in specific(frs[f]): best=max(best,score(c,t))
    retired[tid]='written against the pre-correction category-template criteria; it does not test any current acceptance criterion of %s (best word-overlap with a current criterion %.2f, threshold %.2f)'%(', '.join(fr_refs),best,TH)
# ---------- new cases
DOMCAT=collections.defaultdict(collections.Counter)
FRDOM=collections.defaultdict(collections.Counter)
for t in T:
    for f in re.findall(r'FR-\d{3}',t['related_feature_ids']):
        if f in frs: FRDOM[f][t['domain']]+=1; DOMCAT[frs[f]['cat'][0]][t['domain']]+=1
def domain(k):
    f=frs[k]
    if FRDOM[k]: return FRDOM[k].most_common(1)[0][0]
    if f['split'] and FRDOM[f['split']]: return FRDOM[f['split']].most_common(1)[0][0]
    if DOMCAT[f['cat'][0]]: return DOMCAT[f['cat'][0]].most_common(1)[0][0]
    return 'MSC'
RIGPAT=re.compile(r'\brig\b|segment|If-Range|ETag|Range|HTTP|kill -9|fault|watchdog|probe|redirect|retry|retries|429|503|SHA-256|proxy|SOCKS|server',re.I)
DOCPAT=re.compile(r'^(Re-check before build|The .{0,80}claim is not built)',re.I)
def env(c):
    b=body(c)
    if DOCPAT.search(b): return ENV_DOC
    if re.search(r'power cut|device test|TalkBack|reference device|swiped|screen off|notification|S6|S7|S8|Android stops',b,re.I): return ENV_DEV
    if RIGPAT.search(b): return ENV_RIG
    return ENV_DEV
def summ(b,n=95):
    b=re.sub(r'\s+',' ',b).strip()
    s=re.split(r'(?<=[:;.])\s',b)[0].rstrip(':;.')
    if len(s)>n: s=s[:n].rsplit(' ',1)[0]+' …'
    return s
newrows=[]; nid=618
def add_case(k,n,c,reason):
    global nid
    f=frs[k]; rws=rows_of(c) or f['rows']
    b=body(c)
    tid='TC-%05d'%nid; nid+=1
    rowtxt=', '.join(rws) if len(rws)<=12 else ', '.join(rws[:12])+' and %d more'%(len(rws)-12)
    row={
     'test_case_id':tid,
     'related_feature_ids':'%s; %s'%(k,rowtxt),
     'domain':domain(k),
     'scenario':'%s %s: %s'%(k,f['title'],summ(b)),
     'preconditions':'Build under test with rows %s available; the fixtures, server behaviour or device state that the criterion names (Functional_Requirements.md %s, criterion %d); environment as in the environment column'%(rowtxt,k,n),
     'steps':'1. Prepare the fixture or device state named in the criterion. 2. Exercise rows %s as the criterion describes. 3. Measure or observe each value the criterion names (counts, hashes, timings, messages, states). 4. Compare with the expected result and record pass, fail or exception with its reason.'%rowtxt,
     'expected_result':b,
     'failure_mode_covered':'Rows %s do not behave as %s criterion %d requires (missing behaviour, wrong value or regression)'%(rowtxt,k,n),
     'environment_required':env(c),
     'priority':f['pri'] if f['pri'] in ('P0','P1') else 'P1',
     'origin_source_ids':'Functional_Requirements.md %s acceptance criterion %d (per-row criteria of correction round 1); Feature_Prioritization.csv (fr_id=%s)'%(k,n,k),
     'status':'PLANNED',
     'notes':'NEW (alignment after correction round 1, 2026-11-18): written one-to-one from the criterion, %s. Steps are generic and are detailed in Phase 10. FR title: %s (%s %s); release %s.'%(reason,f['title'],f['cat'][0],f['cat'][1],f['rel'])}
    newrows.append(row); match[(k,n)].append(tid); tcmatched[tid].add((k,n))
    return tid
for k in sorted(frs,key=lambda x:int(x[3:])):
    f=frs[k]
    if f['pri']=='P0':
        for n,c in specific(f):
            if not [x for x in match[(k,n)] if x not in retired]: add_case(k,n,c,'because no existing case tested it')
    elif f['pri']=='P1':
        sp=specific(f)
        if sp and not any(x not in retired for n,_ in sp for x in match[(k,n)]):
            n,c=sp[0]; add_case(k,n,c,'because no existing case tested any criterion of this P1 FR (one case is the minimum; other criteria of the FR get cases in Phase 10)')
# scope replacement cases
def add_raw(rel,dom,scen,pre,steps,exp,fail,envv,pri,orig,notes):
    global nid
    tid='TC-%05d'%nid; nid+=1
    newrows.append(dict(zip(FIELDS,[tid,rel,dom,scen,pre,steps,exp,fail,envv,pri,orig,'PLANNED',notes]))); return tid
r575=add_raw('NFR-SAF-04','SEC','NFR-SAF-04: exported components and scripted intent tests (replaces TC-00575)','Build under test; list of exported components from the merged manifest; a helper app that sends intents','1. Review the merged manifest and justify each exported component. 2. From the helper app, send each documented intent of every exported component, with and without extras. 3. Check that a visible confirmation appears before any download starts, unless the user allowed that caller. 4. Check the Private Space warning (C-0402).','Every exported component justified; 0 downloads start without the visible confirmation (unless the user allowed that caller); Private Space warning (C-0402) works (NFR-SAF-04 as corrected in round 1)','Silent download start from another app; unjustified exported component',ENV_DEV,'P0','Non_Functional_Requirements.md NFR-SAF-04; Quality_Acceptance_Standards.md §1-§2','NEW (alignment after correction round 1): replaces retired TC-00575 without the fuzzing step (dedicated security testing DEFERRED, §25). §24 consideration: Basic data protection.')
rwv=add_raw('NFR-SAF-02; FR-102; FR-103; FR-104; FR-105; FR-106; FR-107; FR-108; FR-109; FR-110','BRW','NFR-SAF-02: WebView file and content access off, mixed content blocked (replaces the WebView hardening checklist cases)','Build under test; mixed-content fixture page served over HTTPS that loads an HTTP script and image; a page that requests a file:// and a content:// URL','1. For every WebView instance of the built-in browser, read the file-access, content-access and mixed-content settings in a debug build. 2. Load the mixed-content fixture. 3. Load the file:// and content:// fixture.','File and content access are off and mixed content is blocked on 100% of WebView instances; the fixture loads no HTTP sub-resource and no local file (NFR-SAF-02; System_Architecture §9.0)','Local file exposure or mixed-content downgrade in the built-in browser',ENV_DEV,'P0','Non_Functional_Requirements.md NFR-SAF-02; System_Architecture.md §9.0; ADR-008','NEW (alignment after correction round 1): replaces the retired WebView hardening checklist cases (TC-00178, TC-00182, TC-00186, TC-00190, TC-00194, TC-00198, TC-00202, TC-00206, TC-00210) without the Safe Browsing and JavaScript-bridge checks removed as dedicated security work (§9.7 items 1-2, OD-3).')
# ---------- write CSV
out=[]
for t in T:
    t=dict(t); tid=t['test_case_id']
    if tid in retired:
        rep=''
        if tid=='TC-00575': rep=' Replaced by %s.'%r575
        elif tid in SCOPE_RETIRE: rep=' Replaced by %s.'%rwv
        else:
            reps=sorted({x for (k,n) in [] for x in []})
        t['status']='RETIRED'
        t['notes']=(t['notes']+' | ' if t['notes'] else '')+'RETIRED 2026-11-18 (alignment after correction round 1): '+retired[tid]+'.'+rep+' Kept for traceability, not deleted.'
    elif tid in tcmatched:
        keys=sorted(tcmatched[tid])
        frset=sorted({k for k,n in keys},key=lambda x:int(x[3:]))
        miss=[f for f in frset if f not in t['related_feature_ids']]
        if miss: t['related_feature_ids']='; '.join(miss)+'; '+t['related_feature_ids']
        t['notes']=(t['notes']+' | ' if t['notes'] else '')+'ALIGNED 2026-11-18: tests '+'; '.join('%s criterion %d'%(k,n) for k,n in keys)+'.'
    out.append(t)
out+=newrows
with open(CSVP,'w',encoding='utf-8',newline='') as fh:
    w=csv.DictWriter(fh,fieldnames=FIELDS,quoting=csv.QUOTE_MINIMAL); w.writeheader(); w.writerows(out)
# ---------- results
act={t['test_case_id'] for t in out if t['status']!='RETIRED'}
p0tot=p0cov=0; p1tot=p1cov=0; p1crit=p1critcov=0
fr_cases={}
for k,f in frs.items():
    sp=specific(f)
    cs=sorted({x for n,_ in sp for x in match[(k,n)] if x in act} | {x for x in parity.get(k,[]) if x in act}, key=lambda x:int(x[3:]))
    fr_cases[k]=cs
    if f['pri']=='P0':
        for n,_ in sp:
            p0tot+=1; p0cov+= any(x in act for x in match[(k,n)])
    if f['pri']=='P1':
        p1tot+=1; p1cov+= any(x in act for n,_ in sp for x in match[(k,n)])
        for n,_ in sp: p1crit+=1; p1critcov+=any(x in act for x in match[(k,n)])
res=dict(total=len(out),active=len(act),retired=len(out)-len(act),new=len(newrows),p0=(p0cov,p0tot),p1=(p1cov,p1tot),p1crit=(p1critcov,p1crit),retired_ids=sorted(retired),
  frs_with_cases=sum(1 for v in fr_cases.values() if v))
json.dump({'res':res,'fr_cases':fr_cases,'match':{'%s#%d'%k:v for k,v in match.items()}},open('/home/claude/work/s2.json','w'))
print(res['total'],res['active'],res['retired'],res['new'],res['p0'],res['p1'],res['p1crit'],res['frs_with_cases'])
