import re
from rep import apply
P = '/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/1DM/AND-002_Dossier.md'
FLAG_ONLY = '⚠ **REPACKAGED SOURCE (D-079(5))** — rests only on SRC-00010; provisional pending DT-002'
FLAG_PART = '⚠ **REPACKAGED SOURCE (D-079(5))** for the APK part — that part provisional pending DT-002; the vendor (A) part stands'
FLAG_NONE = 'No repackaged-source dependence (vendor sources only)'
FLAG_PARTIAL_ONLY = '⚠ **REPACKAGED SOURCE (D-079(5))** — APK part rests only on SRC-00010; provisional pending DT-002'
lines = {
 1: ('only', None), 2: ('only', None),
 3: ('only', 'PARTIAL (downloader Advanced 30, browser Advanced 32, torrent 30); code-built lists not read — PARTIAL by the dossier\'s own qualifier (review F-05)'),
 4: ('only', None), 5: ('only', None), 6: ('part', None), 7: ('part', None), 8: ('part', None), 9: ('part', None),
 10: ('only', None), 11: ('only', None), 12: ('only', None),
 13: ('only', 'PARTIAL (accessibility screen 14, theme editor 38, RTL flags read); TalkBack untested — PARTIAL, as in AND-001 and AND-006 (review F-05)'),
 14: ('part', None), 15: ('none', None), 16: ('only', None), 17: ('none', None), 18: ('none', None),
}
L = open(P, encoding='utf-8').read().split('\n')
a = L.index('## Audit depth checklist')
b = L.index('## Screen and setting inventory')
L[a + 2] = '| # | Area | Status | Evidence class | Source IDs | Repackaged-source flag (D-079(5)) |'
L[a + 3] = '|---|---|---|---|---|---|'
n = 0
for i in range(a + 4, b):
    m = re.match(r'\| (\d+) \| ', L[i])
    if not m:
        continue
    k = int(m.group(1))
    kind, newstatus = lines[k]
    c = L[i].split('|')
    # c: ['', ' # ', ' Area ', ' Status ', ' Class ', ' Source ', '']
    if newstatus:
        c[3] = ' ' + newstatus + ' '
    cls = c[4].strip()
    cls = re.sub(r'\bD\b', 'D Low (repackaged source)', cls, count=1)
    c[4] = ' ' + cls + ' '
    flag = {'only': FLAG_ONLY, 'part': FLAG_PART, 'none': FLAG_NONE}[kind]
    if k in (3, 10, 12, 13, 16):
        flag = FLAG_PARTIAL_ONLY
    L[i] = '|'.join(c[:-1]) + '| ' + flag + ' |'
    n += 1
open(P, 'w', encoding='utf-8').write('\n'.join(L))
print('checklist lines flagged', n)
