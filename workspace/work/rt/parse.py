import re,json
L=open('/home/claude/research/client_requirements.txt',encoding='utf-8').read().split('\n')
sec=0;secname={};items=[];n=0;sub=''
SUBH={'Web protocols','File transfer protocols','Peer-to-peer','Streaming and segmented delivery','Additional technologies'}
for i,l in enumerate(L):
    l=l.strip()
    if not l: continue
    m=re.match(r'^(\d+)\. ([A-Z].*)$',l)
    if m: sec=int(m.group(1));secname[sec]=m.group(2);n=0;sub='';continue
    if sec==0: continue
    if l in SUBH: sub=l;continue
    if l.startswith('- '):
        n+=1;items.append(dict(req_id=f'REQ-{sec}.{n}',section=f'{sec}. {secname[sec]}',requirement=l[2:].rstrip('.'),kind='bullet',sub=sub));continue
    if l.endswith(':') : continue
    n+=1;items.append(dict(req_id=f'REQ-{sec}.{n}',section=f'{sec}. {secname[sec]}',requirement=l,kind='prose',sub=sub))
json.dump(items,open('items.json','w'),ensure_ascii=False,indent=0)
import collections
print(len(items),collections.Counter(x['kind'] for x in items))
for x in items:
    if x['kind']=='prose': print(x['req_id'],'|',x['requirement'][:110])
