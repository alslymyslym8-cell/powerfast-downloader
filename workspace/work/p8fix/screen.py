import csv,collections,re,sys
m={r['id']:r for r in csv.DictReader(open('/home/claude/out/baseline_master.csv',encoding='utf-8-sig'))}
def classify(r):
    fe=r['feature_en'].strip(); sub=r['subcategory']
    if re.match(r'Status and error messages', fe) or sub.startswith('Status/Error') : return 'message'
    if sub in ('Errors','Error explanations','Statuses','Status','Toasts','Options (strings only)'): return 'message'
    if re.fullmatch(r'[A-Z][A-Z0-9_]{3,}( / [A-Z][A-Z0-9_]{3,})*', fe): return 'permission/constant'
    if re.search(r'android\.permission|\b\w+(Service|Receiver|Provider|Activity)\b', fe) and ' ' not in fe.split('(')[0].strip(): return 'component'
    if re.search(r'%[sd1-9]|\{\d\}', fe) or re.search(r'[.?!…]$', fe) and len(fe.split())>=3: return 'sentence string'
    return None
if __name__=='__main__':
    f={r['our_id']:r for r in csv.DictReader(open('/home/claude/project/BEYOND_ADM/08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv',encoding='utf-8-sig'))}
    res={k:classify(r) for k,r in m.items()}
    hits=[k for k,v in res.items() if v]
    print(len(hits), collections.Counter(res[k] for k in hits))
    print(collections.Counter(k.split('-')[0] for k in hits))
    print(collections.Counter(f[k]['priority'] if k in f else 'new' for k in hits))
    for cls in ['message','permission/constant','component','sentence string']:
        print('==',cls)
        for k in [h for h in hits if res[h]==cls]: print(' ',k,'|',m[k]['subcategory'][:25],'|',m[k]['feature_en'][:80],'|',f.get(k,{}).get('priority','new'),m[k]['tier'])
