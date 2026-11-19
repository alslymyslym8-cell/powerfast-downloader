import csv, re
from rep import apply
P = '/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/JDownloader/DSK-002_Dossier.md'
T = '/home/claude/project/BEYOND_ADM/04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv'
t = {x['our_id']: x for x in csv.DictReader(open(T, newline='', encoding='utf-8-sig')) if x['product'].startswith('JDown')}
RESTR = '**restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor feature only, not a product feature'
CIRC = {
    'A-0451': RESTR, 'A-0452': RESTR, 'A-0453': RESTR + ' (part of the IP-reconnect family)', 'A-0454': RESTR,
    'A-0455': RESTR, 'A-0458': RESTR, 'B-0709': RESTR, 'B-0728': RESTR, 'B-0730': RESTR,
    'A-0443': 'multi-hoster ("debrid") part: ' + RESTR + '; the user\'s own premium account login is not affected',
    'B-0608': 'the reconnect and captcha-service actions: ' + RESTR,
    'B-0662': 'the reconnect and captcha triggers: ' + RESTR,
}
L = open(P, encoding='utf-8').read().split('\n')
n = c = 0
for i, l in enumerate(L):
    m = re.match(r'\| ((?:[A-Z])-\d{4}) \|', l)
    if m and len(l.split('|')) == 9 and m.group(1) in t:
        cells = l.split('|')
        x = t[m.group(1)]
        res = x['verification_result']
        res = 'NOT CHECKED' if res.startswith('NOT CHECKED') else res
        cells[7] = f" {x['evidence_class']} (Tier 1: {res}) "
        if m.group(1) in CIRC:
            cells[3] = cells[3].rstrip() + ' — ' + CIRC[m.group(1)] + ' '
            c += 1
        L[i] = '|'.join(cells)
        n += 1
open(P, 'w', encoding='utf-8').write('\n'.join(L))
print('rows', n, 'circumvention-marked', c)
