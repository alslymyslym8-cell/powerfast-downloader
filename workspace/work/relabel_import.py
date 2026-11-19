import csv, re, sys, collections

PATH = sys.argv[1]
with open(PATH, newline='', encoding='utf-8') as f:
    raw = f.read()
bom = raw.startswith('﻿')
rows = list(csv.DictReader(raw.lstrip('﻿').splitlines(True)))
fields = list(rows[0].keys())
COL = 'correction_2026_11_18'
if COL not in fields:
    fields.append(COL)

VENDOR_DOC_URLS = (
    'https://lftp.yar.ru/lftp-man.html', 'https://developers.zenodo.org/',
    'https://tika.apache.org/3.2.3/detection.html', 'https://huggingface.co/docs/huggingface_hub/guides/download',
    'https://tus.io/protocols/resumable-upload', 'https://support.hdfgroup.org/documentation/hdf5/latest/_f_m_t3.html',
    'https://parquet.apache.org/docs/file-format/', 'https://info.arxiv.org/help/api/user-manual.html',
    'https://docs.pypi.org/api/json/', 'https://www.openarchives.org/OAI/openarchivesprotocol.html',
    'https://citation.doi.org/docs.html', 'https://specs.opds.io/opds-1.2',
)
STATIC = 'D (static APK reading; class per Board ruling D-079)'
STATIC_1DM = 'D (static APK reading; repackaged source; class per Board ruling D-079)'

counts = collections.Counter()
for x in rows:
    x.setdefault(COL, '')
    old_cls, old_conf = x['evidence_class'], x['confidence']
    new_cls, new_conf, why = old_cls, old_conf, ''
    m = re.search(r'Our status: (\w+)', x['notes_and_limitations'])
    st = m.group(1) if m else None
    if x['source_type'].startswith('Application package'):
        if x['source_id'] == 'SRC-00010':  # 1DM+ repackaged copy
            if st in ('confirmed', 'likely'):
                new_cls, new_conf = STATIC_1DM, 'Low'
            else:
                new_conf = 'Low'
                new_cls = old_cls.replace('static APK reading;', 'static APK reading; repackaged source;')
            why = ('D-079(5): evidence from a third-party repackaged 1DM+ copy (SRC-00010): class D, confidence Low, '
                   'flagged repackaged source; counts toward no verified or T0/T1 status and schedules no release item '
                   'until confirmed on the genuine app (DT-002 or a genuine APK)')
        elif st == 'confirmed':
            new_cls, new_conf = STATIC, 'Medium'
            why = 'D-079(1): static reading of a closed-source binary is class D, confidence Medium'
        elif st == 'likely':
            new_cls, new_conf = STATIC, 'Low'
            why = ('D-079(2): item the APK reader only inferred from symbols or code strings is class D, confidence Low, '
                   'and cannot by itself establish a T0 or confirmed status')
        # 'unverified' (F) rows: D-079 does not cover them; unchanged
    elif x['source_url'] in VENDOR_DOC_URLS and old_cls == 'D (proposed)':
        new_cls = 'A (proposed; vendor/project manual or specification, D-079(4))'
        why = 'D-079(4): vendor manuals, help pages and changelogs are class A'
    changed = (new_cls != old_cls) or (new_conf != old_conf)
    if changed:
        x[COL] = ((x[COL] + ' || ') if x[COL] else '') + (
            f'Correction 2026-11-18 (D-079 relabel pass, Phase 2 correction round): was {old_cls} / {old_conf}; '
            f'now {new_cls} / {new_conf}. {why}. Verification status unchanged.')
        counts['total'] += 1
        counts[(x['app_id'], 'class' if new_cls[:1] != old_cls[:1] else 'label/conf')] += 1
        if new_cls[:1] != old_cls[:1]:
            counts['class_letter_changed'] += 1
        if new_conf != old_conf:
            counts['conf_changed'] += 1
    x['evidence_class'], x['confidence'] = new_cls, new_conf

with open(PATH, 'w', newline='', encoding='utf-8') as f:
    if bom:
        f.write('﻿')
    w = csv.DictWriter(f, fieldnames=fields)
    w.writeheader()
    w.writerows(rows)
for k, v in sorted(counts.items(), key=str):
    print(v, k)
