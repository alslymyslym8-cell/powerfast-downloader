# -*- coding: utf-8 -*-
"""Splits the Master Directive (verbatim file) and the Additional Requirements into numbered requirement items.
ID scheme: §<section>-NN (e.g. §2.1-01); list sentences 'A, B, C.' under §3.x become one item per entry;
paragraph rules get §<section>-Rn; the ten additional requirements are AR-01…AR-10 (+ AR-11 closing rule)."""
import re
P = '/home/claude/project/BEYOND_ADM/00_GOVERNANCE/Directives/'
def items():
    lines = open(P + 'Universal_Acquisition_Master_Directive_2026-11-19.txt', encoding='utf-8').read().split('\n')
    sec = '0'; title = 'PRIMARY OBJECTIVE'; out = []; cnt = {}; rcnt = {}; sub_label = ''
    def add(kind, text):
        if kind == 'R':
            rcnt[sec] = rcnt.get(sec, 0) + 1; rid = '§%s-R%d' % (sec, rcnt[sec])
        else:
            cnt[sec] = cnt.get(sec, 0) + 1; rid = '§%s-%02d' % (sec, cnt[sec])
        out.append({'req_id': rid, 'section': sec, 'section_title': title, 'group': sub_label, 'text': text.strip(), 'kind': kind})
    pending = None
    for l in lines:
        s = l.strip()
        if pending and s and s != '---':
            add('R', pending + ' — ' + s); pending = None; continue
        if sec == '22' and s and s != '---' and not re.match(r'^\d', s) and not s.endswith('.') and not s.endswith(':') and len(s) < 40:
            pending = s; continue
        if not s or s == '---' or s in ('MASTER PROJECT DIRECTIVE', 'FINAL DIRECTIVE'):
            if s == 'FINAL DIRECTIVE':
                sec = 'F'; title = 'FINAL DIRECTIVE'; sub_label = ''
            continue
        m = re.match(r'^(\d+)\. ([A-Z][A-Z0-9 ,&/\-]+)$', s)
        if m and s.upper() == s:
            sec = m.group(1); title = m.group(2); sub_label = ''; continue
        m = re.match(r'^(\d+\.\d+) (.+)$', s)
        if m and not s.endswith('.'):
            sec = m.group(1); title = m.group(2); sub_label = ''; continue
        if s in ('Android:', 'Apple:', 'Windows:', 'Linux:', 'Java:', 'Capabilities', 'Future Compatibility', 'Official Specifications and Registries', 'Open-Source Research References') or (s.endswith(':') and len(s) < 60):
            sub_label = s.rstrip(':'); continue
        if s.startswith('UNIVERSAL DOWNLOADER') or s.startswith('Complete Architecture'):
            continue
        if s.startswith('- '):
            add('B', s[2:]); continue
        m = re.match(r'^(\d+)\. (.+)$', s)
        if m:
            add('N', m.group(2)); continue
        if ('. ' in s.rstrip('.') or s.startswith('Do not')) and sec.startswith('3.'):
            add('R', s); continue
        if sec.startswith('3.') and ',' in s and s.endswith('.') and len(s.split(',')) >= 3:
            for part in s.rstrip('.').split(','):
                add('L', re.sub(r'^and ', '', part.strip()))
            continue
        if sub_label in ('Android', 'Apple', 'Windows', 'Linux', 'Java'):
            for part in re.split(r',\s*', s.rstrip('.')):
                add('L', '%s: %s' % (sub_label, part.strip()))
            continue
        if sec in ('3.4',) and ',' in s:
            for part in s.rstrip('.').split(','):
                add('L', part.strip())
            continue
        add('R', s)
    ar = open(P + 'Universal_Acquisition_Additional_Requirements_2026-11-19.md', encoding='utf-8').read().split('\n')
    for l in ar:
        m = re.match(r'^(\d+)\. (.+)$', l.strip())
        if m:
            out.append({'req_id': 'AR-%02d' % int(m.group(1)), 'section': 'AR', 'section_title': 'Additional Requirements (2026-11-19 07:30)', 'group': '', 'text': m.group(2), 'kind': 'N'})
        elif l.startswith('Do not remove'):
            out.append({'req_id': 'AR-11', 'section': 'AR', 'section_title': 'Additional Requirements (closing rule)', 'group': '', 'text': l.strip(), 'kind': 'R'})
    return out
if __name__ == '__main__':
    it = items(); import collections
    print(len(it), collections.Counter(i['kind'] for i in it))
    for i in it[:5] + it[60:70] + it[-14:]:
        print(i['req_id'], i['kind'], i['group'], '|', i['text'][:90])
    print(sorted(collections.Counter(i['section'] for i in it).items(), key=lambda x: [int(y) if y.isdigit() else 999 for y in x[0].split('.')]))
