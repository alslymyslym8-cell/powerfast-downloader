import sys,csv
R='/home/claude/research/'
d={}
for f in ['baseline_A.csv','baseline_B.csv','baseline_C.csv','adm_apk_delta.csv']:
    for x in csv.DictReader(open(R+f,encoding='utf-8')): d[x['id']]=x['feature_en']+' :: '+x['description_en'][:int(sys.argv[1])]
for x in csv.DictReader(open(R+'innovations.csv',encoding='utf-8')): d[x['id']]=x['name_en']+' :: '+x['description_en'][:int(sys.argv[1])]
for i in sys.argv[2:]: print(i,d.get(i,'??'))
