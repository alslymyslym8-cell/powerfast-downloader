import csv,re,collections,sys
sys.path.insert(0,'/home/claude/work')
from frparse import parse_fr
STOP=set('the a an and or of to in on for with is are be by from at as it its this that than not no any each every one all only after before when where which per same into within over under between both their they them has have was were stays stay new shown show user users file files download downloads task tasks fr row rows criteria criterion apply applies universal u1 u2 u3 u4 test tests case cases e.g i.e also more less least most set setting settings check checked'.split())
def toks(s):
    s=s.lower()
    w=re.findall(r'[a-z][a-z0-9\-\+/\.]*[a-z0-9]|\d+(?:\.\d+)?',s)
    return set(x for x in w if x not in STOP and len(x)>1)
def rows_of(crit):
    m=re.match(r'^\[([^\]]+)\]',crit)
    return [x.strip() for x in m.group(1).split(',')] if m else []
def body(crit): return re.sub(r'^\[[^\]]+\]\s*','',crit)
def tctext(t): return ' '.join([t['scenario'],t['steps'],t['expected_result'],t['failure_mode_covered']])
def score(crit,t):
    a=toks(body(crit)); b=toks(tctext(t))
    if not a: return 0
    return len(a&b)/len(a)
def facets(t):
    e=t['expected_result']; s=t['steps']
    pe=re.split(r'\(([a-h])\)\s',e); ps=re.split(r'\(([a-h])\)\s',s)
    if len(pe)<3: return [t['scenario']+' '+s+' '+e+' '+t['failure_mode_covered']]
    de={pe[i]:pe[i+1] for i in range(1,len(pe)-1,2)}; dsx={ps[i]:ps[i+1] for i in range(1,len(ps)-1,2)}
    return [de[k]+' '+dsx.get(k,'') for k in de]
def score2(crit,t):
    a=toks(body(crit)); best=0
    for f in facets(t):
        b=toks(f)
        if a and b: best=max(best,2*len(a&b)/(len(a)+len(b)))
    return best
