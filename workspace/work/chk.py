import csv,collections,sys
for f in ['baseline_A','baseline_B','baseline_C','adm_apk_delta','innovations']:
    rows=list(csv.DictReader(open(f'/home/claude/research/{f}.csv',encoding='utf-8')))
    print(f,len(rows),list(rows[0].keys())[:13])
    for k in ('category','tier','status','android_feasibility','phase','novelty'):
        if k in rows[0]:
            c=collections.Counter((r[k] or '')[:45] for r in rows)
            print('  ',k,c.most_common(20) if k!='novelty' else len(c))
