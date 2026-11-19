import re,glob,os,json,random
C=json.load(open('/home/claude/design/project/canvas.json'))['boards']
res={}
for f in sorted(glob.glob('/home/claude/design/project/*.dc.html')):
    b=os.path.basename(f); t=open(f,encoding='utf-8').read(); p=[]
    if t.count('<x-dc>')!=1 or t.count('</x-dc>')!=1: p.append('x-dc open/close count %d/%d'%(t.count('<x-dc>'),t.count('</x-dc>')))
    elif t.find('</x-dc>')<t.find('<x-dc>'): p.append('x-dc order')
    m=re.findall(r'<script type="text/x-dc" data-dc-script data-props=\'([^\']*)\'>(.*?)</script>',t,flags=re.S)
    if len(m)!=1: p.append('data-dc-script blocks: %d'%len(m))
    else:
        props,code=m[0]
        try:
            j=json.loads(props); h=j['$preview']['height']; w=j['$preview']['width']
        except Exception as e:
            p.append('data-props not valid JSON: %s'%props); mh=re.search(r'"height":(\d+)',props); h=int(mh.group(1)) if mh else None; w=None
        if h!=C[b]['h']: p.append(f'$preview height {h} != canvas {C[b]["h"]}')
        if w is not None and w!=C[b]['w']: p.append(f'$preview width {w} != canvas {C[b]["w"]}')
        if 'class Component extends DCLogic' not in code: p.append('no Component class')
        if t.find('data-dc-script')<t.find('</x-dc>'): p.append('script before </x-dc>')
    if not t.rstrip().endswith('</html>'): p.append('file not closed')
    res[b[:-8]]=p
random.seed(77); samp=sorted(random.sample(sorted(res),20))
json.dump(dict(all=res,sample=samp),open('valid.json','w'),ensure_ascii=False,indent=1)
print('sample',samp)
for k in samp: print(k,res[k])
bad={k:v for k,v in res.items() if v}; print('all invalid',len(bad))
import collections; print(collections.Counter(x.split(':')[0] for v in bad.values() for x in v))
