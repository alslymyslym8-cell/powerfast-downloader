import csv, sys
path, prod, *ids = sys.argv[1:]
rows = {r['id']: r for r in csv.DictReader(open(path, encoding='utf-8-sig'))}
print('total', len(rows), '| naming', prod, sum(1 for r in rows.values() if prod.lower() in r['found_in'].lower()))
for i in ids:
    r = rows.get(i)
    if not r: print(i, 'MISSING'); continue
    print(f"{i} | {r['tier']} | {r['feature_en'][:80]} | {r['description_en'][:160]}")
