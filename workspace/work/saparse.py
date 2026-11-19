import re
P='/home/claude/project/BEYOND_ADM/'
def parse_sa(path=P+'09_SYSTEM_ARCHITECTURE/System_Architecture.md'):
    L=open(path,encoding='utf-8').read().split('\n')
    s=next(i for i,l in enumerate(L) if l.startswith('### 13.1'))
    e=next(i for i,l in enumerate(L) if l.startswith('### 13.2'))
    rows={}
    for i in range(s,e):
        if L[i].startswith('| FR-'):
            c=[x.strip() for x in L[i].strip().strip('|').split('|')]
            rows[c[0]]=c
    return L,s,e,rows
