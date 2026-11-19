import csv,sys
which=sys.argv[1]; start=int(sys.argv[2]); n=int(sys.argv[3]); dec=sys.argv[4] if len(sys.argv)>4 else 'MATCH'
files={'fdm':('fdm_apk_delta.csv','fdm_merge_map.csv'),'tdm':('turbodm_apk_delta.csv','turbodm_merge_map.csv'),'tor':('torrent_apps_delta.csv','torrent_apps_merge_map.csv')}
d,m=files[which]
R='/home/claude/research/'
delta={r['id']:r for r in csv.DictReader(open(R+d,encoding='utf-8-sig'))}
mp=list(csv.DictReader(open(R+m,encoding='utf-8-sig')))
master={r['id']:r for r in csv.DictReader(open('/home/claude/out/baseline_master.csv',encoding='utf-8-sig'))}
k=list(mp[0].keys())[0]
rows=[r for r in mp if r['decision'].startswith(dec)]
for r in rows[start:start+n]:
    x=delta.get(r[k],{})
    print(f"## {r[k]} [{r['decision']}] {x.get('feature_en','?')} :: {x.get('description_en','')[:220]} || {x.get('notes','')[:80]}")
    for b in [b.strip() for b in r['baseline_ids'].replace(';',',').replace('|',',').split(',') if b.strip()]:
        y=master.get(b)
        print(f"   -> {b}: {y['feature_en'] if y else 'MISSING'} :: {y['description_en'][:200] if y else ''}")
print('total',len(rows))
