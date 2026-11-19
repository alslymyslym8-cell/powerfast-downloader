P='/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/ADM/AND-001_Dossier.md'
L=open(P,encoding='utf-8').read().split('\n')
a=L.index('## Audit depth checklist'); b=L.index('## Sections')
MAP={'D':'D Medium','D, A':'D Medium, A','D, E':'D Medium, E'}
n=0
for i in range(a,b):
    l=L[i]
    if not l.startswith('|') or l.startswith('|---'): continue
    c=l.split('|'); ch=False
    for j in range(1,len(c)-1):
        v=c[j].strip()
        if v in MAP: c[j]=' '+MAP[v]+' '; ch=True
        elif v.startswith('D (manifest; contract confirmed by third-party integrator source code)'):
            c[j]=' D Medium (manifest); C (third-party integrator source code, SRC-00482 — readable source code, D-079(1)) '; ch=True
    if ch: L[i]='|'.join(c); n+=1
open(P,'w',encoding='utf-8').write('\n'.join(L)); print(n)
