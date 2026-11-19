import csv,sys
R='/home/claude/research/'
d={r['id']:r for r in csv.DictReader(open(R+'onedm_apk_delta.csv',encoding='utf-8-sig'))}
m=list(csv.DictReader(open(R+'onedm_merge_map.csv',encoding='utf-8-sig')))
b={r['id']:r for r in csv.DictReader(open('/home/claude/out/baseline_master.csv',encoding='utf-8-sig')) if not r['id'].startswith('ODM-')}
def dump(dec,lo,hi):
    rows=[x for x in m if x['decision']==dec][lo:hi]
    for x in rows:
        o=d[x['odm_id']]
        print(f"## {x['odm_id']} [{o['subcategory']}] {o['feature_en']} :: {o['description_en'][:110]} || {o['notes'][:40]}")
        for bid in x['baseline_ids'].split(';'):
            bid=bid.strip()
            if not bid: continue
            if bid in b: print(f"   -> {bid} {b[bid]['feature_en']} :: {b[bid]['description_en'][:100]}")
            else: print(f"   -> {bid} MISSING")
if __name__=='__main__':
    dump(sys.argv[1],int(sys.argv[2]),int(sys.argv[3]))
