import re
from rep import apply
P = '/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/FDM/DSK-003_Dossier.md'

# 1. class relabels inside tables (QML-based D -> D Low; features page A -> E)
s = open(P, encoding='utf-8').read()
L = s.split('\n')
n = 0
def setcls(i, old, new):
    global n
    assert old in L[i], (i, old, L[i])
    L[i] = L[i].replace(old, new, 1)
    n += 1

# checklist rows (file lines 46-61 -> index 45-60)
chk = {
 1: ('| A, D | S1, S3 §5, S6 |', '| E, D Low | S1, S3 §5, S6 |'),
 2: ('| D | S3 §5; S2 line 7 |', '| D Low | S3 §5; S2 line 7 |'),
 6: ('| D | S1 (F-WIKI, F-TS); S3 §5 |', '| D, D Low | S1 (F-WIKI, F-TS); S3 §5 |'),
 7: ('| D | S1; S3 §5 |', '| D, D Low | S1; S3 §5 |'),
 8: ('| D | S1; S3 §3; S10 §10 |', '| D, D Low | S1; S3 §3; S10 §10 |'),
 9: ('| D | S3 §5 |', '| D Low | S3 §5 |'),
 10: ('| D | S1 (F-TS); S3 §5 |', '| D, D Low | S1 (F-TS); S3 §5 |'),
 13: ('| A, D | S6; S1; S3 §5 |', '| E, D, D Low | S6; S1; S3 §5 |'),
 14: ('| A, D | S6; S3 §5 |', '| E, D Low | S6; S3 §5 |'),
 16: ('| D | S3 |', '| D Low | S3 |'),
}
for i, line in enumerate(L):
    m = re.match(r'\| (\d+) \| ', line)
    if m and 44 <= i <= 61 and int(m.group(1)) in chk:
        setcls(i, *chk[int(m.group(1))])
# line 5
for i, line in enumerate(L):
    if line.startswith('| 5 | Task details and context menus | PARTIAL'):
        L[i] = ('| 5 | Task details and context menus | NOT INVESTIGATED: desktop context menus are only assumed to match Android and were not verified; '
                'the standalone per-download window has one third-party source (TechSpot) only (review F-08, condition 3) | D (window only) | S1 (F-TS); S3 §5 |')
        n += 1
# inventory rows: QML-sourced D -> D Low
for i in range(66, 90):
    if L[i].startswith('| ') and '| PARTIAL | D |' in L[i]:
        setcls(i, '| PARTIAL | D |', '| PARTIAL | D Low |' if 'S3' in L[i].split('| PARTIAL | D |')[1] else '| PARTIAL | D |')
# feature inventory (§5)
f5 = {
 'A-0001 |': ('| A (existence), E (speed) | S6 |', '| E | S6 |'),
 'A-0046 |': ('| A | S6 |', '| E | S6 |'),
 'A-0292, A-0294 |': ('| A, D | S6, S1 |', '| E, D | S6, S1 |'),
 'A-0113, C-0342 |': ('| A, D | S6; S1; S2 row 17 |', '| E, D | S6; S1; S2 row 17 |'),
 'B-0615 |': ('| A, D | S6; S1 (F-WIKI, F-TS) |', '| E, D | S6; S1 (F-WIKI, F-TS) |'),
 'B-0527, B-0569 |': ('| A | S6 |', '| E | S6 |'),
 'A-0441, B-0673 |': ('| A | S6, S7 |', '| A (S7 release posts), E (S6) | S6, S7 |'),
 'A-0475 |': ('| A | S6 |', '| E | S6 |'),
 'A-0102, B-0110 |': ('| A (3.9), D (6.x) | S6; S1 |', '| E (3.9), D (6.x) | S6; S1 |'),
 'C-0231 |': ('| A | S6 |', '| E | S6 |'),
 'A-0486 |': ('| A | S6 |', '| E | S6 |'),
 'B-0562, C-0395 |': ('| D | S3 §5; S1 |', '| D Low (QML), D (Wikipedia) | S3 §5; S1 |'),
 'QML-10 |': ('| D, A | S3 §5; S6 |', '| D Low, E | S3 §5; S6 |'),
 '— | No ads; free |': ('| A | S6 |', '| E | S6 |'),
 'A-0165, A-0468 |': None,
}
for i in range(118, 170):
    line = L[i]
    if not line.startswith('| '):
        continue
    done = False
    for key, rp in f5.items():
        if rp and line.startswith('| ' + key):
            setcls(i, *rp); done = True; break
    if done:
        continue
    if line.startswith('| QML-'):
        setcls(i, '| D | S3 §5', '| D Low | S3 §5')
    elif line.endswith('| A | S6 |'):  # legacy rows on the features page
        setcls(i, '| A | S6 |', '| E | S6 |')
    # status vocabulary: features page is marketing (E) under D-079(4)
    L[i] = L[i].replace('| Officially documented, not independently verified |', '| Stated on the vendor features page (E), not independently verified |')
    L[i] = L[i].replace('| Officially documented (legacy, not in 6.x) |', '| Stated on the vendor features page (E; legacy, not in 6.x) |')
    L[i] = L[i].replace('| Officially documented (legacy) |', '| Stated on the vendor features page (E; legacy) |')
    L[i] = L[i].replace('| Officially documented for legacy 3.9 only |', '| Stated on the vendor features page (E) for legacy 3.9 only |')
    L[i] = L[i].replace('| Officially documented (24) |', '| Stated on the vendor features page (E): 24 |')
    L[i] = L[i].replace('| Officially documented |', '| Stated on the vendor features page (E) |')
    L[i] = L[i].replace('| Officially documented (concept), modes per Wikipedia |', '| Concept stated on the vendor features page (E); modes per Wikipedia (D) |')
open(P, 'w', encoding='utf-8').write('\n'.join(L))
print('table cells changed', n)
