import re
P='/home/claude/project/BEYOND_ADM/'
def parse_fr(path=P+'08_PRODUCT_REQUIREMENTS/Functional_Requirements.md'):
    lines=open(path,encoding='utf-8').read().split('\n')
    frs={}; order=[]; cat=None; cur=None; mode=None
    for i,l in enumerate(lines):
        m=re.match(r'^### Category: (\S+) (.*)$',l)
        if m: cat=(m.group(1),m.group(2)); continue
        m=re.match(r'^#### (FR-\d{3}) — (.*)$',l)
        if m:
            cur={'id':m.group(1),'title':m.group(2),'cat':cat,'start':i,'criteria':[],'rows':[],'split':None,'testline':None}
            frs[cur['id']]=cur; order.append(cur['id']); mode=None; continue
        if cur is None: continue
        if l.startswith('## ') : cur=None; continue
        m=re.match(r'^- \*\*Priority:\*\* (P\d) · \*\*Rows:\*\* (\d+) · \*\*Release:\*\* ([^·]+?)(?: · (.*))?$',l)
        if m:
            cur['pri']=m.group(1); cur['nrows']=int(m.group(2)); cur['rel']=m.group(3).strip()
            s=re.search(r'Split from:\*\* (FR-\d{3})',l)
            if s: cur['split']=s.group(1)
            cur['new']='New in correction' in l
            continue
        if l.startswith('- **Source row IDs:**'):
            cur['rows']=[x.strip() for x in l.split(':**',1)[1].split(',') if x.strip()]; continue
        if l.startswith('- **Acceptance criteria:**'): mode='crit'; continue
        if l.startswith('- **Test reference:**'): cur['testline']=i; mode=None; continue
        if l.startswith('- **'): mode=None; continue
        if mode=='crit' and l.startswith('  - '): cur['criteria'].append((i,l[4:]))
    return frs,order,lines
if __name__=='__main__':
    frs,order,_=parse_fr()
    import collections
    print(len(frs), collections.Counter(f['pri'] for f in frs.values()))
    print([f for f in order if frs[f]['testline'] is None])
    print(sum(1 for f in frs.values() if f['pri']=='P0'), sum(len([c for c in f['criteria'] if c[1].startswith('[')]) for f in frs.values() if f['pri']=='P0'))
    for k in ['FR-001','FR-115','FR-070','FR-294','FR-373']:
        f=frs[k]; print(k,f['title'],f['cat'],f['pri'],f['rel'],f['split'],len(f['criteria']))
