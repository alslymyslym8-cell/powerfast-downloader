import csv,collections
R='/home/claude/research/'
jobs=[('fdm_v.txt','fdm_merge_map.csv','fdm_id','fdm_merge_review.csv'),
      ('tdm_v.txt','turbodm_merge_map.csv','tdm_id','turbodm_merge_review.csv'),
      ('tor_v.txt','torrent_apps_merge_map.csv','app_id','torrent_apps_merge_review.csv')]
master={r['id'] for r in csv.DictReader(open('/home/claude/out/baseline_master.csv',encoding='utf-8-sig'))}
for v,m,k,o in jobs:
    mp={r[k]:r for r in csv.DictReader(open(R+m,encoding='utf-8-sig'))}
    rows=[]; seen=set()
    for line in open('/home/claude/revscripts/'+v,encoding='utf-8'):
        line=line.strip()
        if not line: continue
        i,nd,ids,ver,reason=line.split('|',4)
        assert i in mp and i not in seen,(i); seen.add(i)
        for b in [x for x in ids.split(';') if x]: assert b in master and not b.startswith(('FDM-','TDM-','FLD-','TTL-')),b
        rows.append([i,mp[i]['decision'],nd,ids,ver,reason])
    rows.sort()
    with open(R+o,'w',encoding='utf-8',newline='') as f:
        w=csv.writer(f,quoting=csv.QUOTE_MINIMAL); w.writerow([k,'old_decision','new_decision','new_baseline_ids','verdict','reason']); w.writerows(rows)
    back=list(csv.reader(open(R+o,encoding='utf-8')))
    assert all(len(r)==6 for r in back)
    nm=sum(1 for r in mp.values() if r['decision']=='MATCH')
    c=collections.Counter((r[1],r[4]) for r in rows)
    W=c[('MATCH','WRONG')];P=c[('MATCH','PARTIAL')]
    print(o,'rows',len(back)-1,'MATCH',nm,'OK',nm-W-P,'WRONG',W,'PARTIAL',P,'dups',c[('NEW','DUPLICATE')],'noise',sum(v for (a,b),v in c.items() if b=='NOISE_WRONG'), dict(c))
