import re,glob,os,json,collections
from bs4 import BeautifulSoup, NavigableString
IDRE=re.compile(r'\b(?:(?:ADM|ODM|TDM|FDM|FLD|TTL|A|B|C|R|S|X)-\d{4}|N-\d{3})\b')
REL=re.compile(r'الإصدار\s*\S+|·\s*(R\d\w*\*?|P4)')
AR=re.compile(r'[؀-ۿA-Za-z]')
def clean(s):
    s=IDRE.sub(' ',s); s=REL.sub(' ',s); s=s.replace('*',' ')
    return re.sub(r'\s+',' ',s).strip()
def istag(s):
    t=s.strip(); return bool(IDRE.search(t)) and not re.search(r'[؀-ۿ]',t) and len(t)<80
out=[]
for f in sorted(glob.glob('/home/claude/design/project/*.dc.html')):
    ab=os.path.basename(f)[:-8]
    soup=BeautifulSoup(open(f,encoding='utf-8').read(),'lxml')
    body=soup.find('x-dc') or soup
    sec={}; cur='body'
    for x in body.find_all(string=True):
        xs=x.strip()
        if xs.startswith('مرسوم أعلاه'): cur='part1'
        elif xs.startswith('يُضاف إلى هذه الشاشة'): cur='part2'
        elif 'عناصر إضافية' in xs or xs.startswith('بقية عناصر'): cur='extra'
        sec[id(x)]=cur
    for s in body.find_all(string=IDRE):
        if s.parent.name in ('script','style','title'): continue
        el=s.parent; tag_text=el.get_text(' ',strip=True)
        anc=el.parent; ctx=''; how=''
        for d in range(8):
            if anc is None: break
            strings=[x for x in anc.find_all(string=True) if x.parent.name not in('script','style')]
            ntags=sum(1 for x in strings if istag(x))
            if ntags<=1:
                c=clean(anc.get_text(' ',strip=True))
                if len(AR.findall(c))>=4: ctx=c; how='own'; break
            else:
                # segment: text strings between previous tag and this tag; if empty, between this tag and next
                idx=[i for i,x in enumerate(strings) if x is s]
                if idx:
                    i=idx[0]; seg=[]
                    j=i-1
                    while j>=0 and not istag(strings[j]): seg.insert(0,strings[j]); j-=1
                    c=clean(' '.join(seg))
                    if len(AR.findall(c))<4:
                        seg=[];j=i+1
                        while j<len(strings) and not istag(strings[j]): seg.append(strings[j]); j+=1
                        c=clean(' '.join(seg)); how='seg-after'
                    else: how='seg-before'
                    if len(AR.findall(c))>=4: ctx=c; break
            anc=anc.parent
        for i in IDRE.findall(str(s)):
            out.append(dict(section=sec.get(id(s),'?'),id=i,artboard=ab,tag_text=tag_text,ctx=ctx[:300],how=how))
json.dump(out,open('tags.json','w'),ensure_ascii=False,indent=0)
print(len(out),len(set(o['id'] for o in out)),collections.Counter(o['how'] for o in out))
