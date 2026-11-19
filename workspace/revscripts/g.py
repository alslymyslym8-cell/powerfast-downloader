import csv,sys,re
m=[r for r in csv.DictReader(open('/home/claude/out/baseline_master.csv',encoding='utf-8-sig')) if not r['id'].startswith(('FDM-','TDM-','FLD-','TTL-'))]
for pat in sys.argv[1:]:
    print('=====',pat)
    for r in m:
        t=r['feature_en']+' :: '+r['description_en']
        if re.search(pat,t,re.I): print(' ',r['id'],t[:190])
