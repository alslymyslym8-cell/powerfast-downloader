import re
from rep import apply
P = '/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/FDM/AND-006_Dossier.md'
s = open(P, encoding='utf-8').read()
L = s.split('\n')

MAP = {'C': 'D Medium', 'D': 'D Low', 'C, D': 'D Medium, D Low', 'D, C': 'D Low, D Medium',
       'C (presence only)': 'D Medium (presence in the Android library only; for the desktop product D Low, D-079(3))',
       'C (absence)': 'D Medium (absence)', 'C (FDM-0112)': 'D Medium (FDM-0112)'}
n = 0
# locate table regions by headers
start = s.split('\n').index('## Audit depth checklist')
end = [i for i, l in enumerate(L) if l == '## Conflicts between sources'][0]
for i in range(start, end):
    l = L[i]
    if not l.startswith('|') or l.startswith('|---'):
        continue
    cells = l.split('|')
    changed = False
    for j in range(1, len(cells) - 1):
        c = cells[j].strip()
        if c in MAP:
            # only class-like columns: skip if header row
            cells[j] = ' ' + MAP[c] + ' '
            changed = True
    if changed:
        L[i] = '|'.join(cells)
        n += 1
open(P, 'w', encoding='utf-8').write('\n'.join(L))
print('table rows relabelled', n)
