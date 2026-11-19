import sys,re
from bs4 import BeautifulSoup
def show(ab,i,lv=3):
    soup=BeautifulSoup(open(f'/home/claude/design/project/{ab}.dc.html',encoding='utf-8').read(),'lxml')
    for s in soup.find_all(string=re.compile(re.escape(i))):
        el=s.parent
        for _ in range(lv): el=el.parent if el.parent else el
        print(f'== {ab} {i}:', re.sub(r'\s+',' ',el.get_text(' | ',strip=True))[:420])
for a in sys.argv[1:]:
    ab,i=a.split(':'); show(ab,i)
