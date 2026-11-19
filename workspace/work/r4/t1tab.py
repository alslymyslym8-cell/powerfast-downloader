import csv,collections
rs=list(csv.DictReader(open('/home/claude/project/BEYOND_ADM/04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv',encoding='utf-8')))
cols=['CONFIRMED','LIKELY','PARTIAL','NOT FOUND','CONTRADICTED','NOT CHECKED','INADMISSIBLE (D-082)']
def k(r):
    v=r['verification_result']; return 'NOT CHECKED' if v.startswith('NOT CHECKED') else v
def f(n): return f'{n:,}'
print('| Product | Records | '+' | '.join(cols)+' |'); print('|'+'---|'*(len(cols)+2))
tot=collections.Counter()
for p in ['ADM (AND-001)','1DM / 1DM+ (AND-002)','IDM (DSK-001)','JDownloader 2 (DSK-002)','FDM desktop (DSK-003)','FDM Android (AND-006)']:
    c=collections.Counter(k(r) for r in rs if r['product']==p); n=sum(c.values()); tot.update(c)
    print(f'| {p} | {f(n)} | '+' | '.join(f(c[x]) for x in cols)+' |')
print(f'| **Total** | **{f(len(rs))}** | '+' | '.join('**'+f(tot[x])+'**' for x in cols)+' |')
print()
print('| Basis | Records | '+' | '.join(cols)+' |'); print('|'+'---|'*(len(cols)+2))
for b in ['DIRECT','CROSS-REFERENCE: merge map','CROSS-REFERENCE: APK delta','NONE']:
    c=collections.Counter(k(r) for r in rs if r['verification_basis'].startswith(b)); print(f'| {b} | {f(sum(c.values()))} | '+' | '.join(f(c[x]) for x in cols)+' |')
print(collections.Counter(r['evidence_class'] for r in rs)); print(collections.Counter(r['confidence'] for r in rs))
adm=[r for r in rs if r['verification_result']!='INADMISSIBLE (D-082)']
print('admissible',len(adm),collections.Counter(k(r) for r in adm))
print('distinct rows',len({r['our_id'] for r in rs}))
