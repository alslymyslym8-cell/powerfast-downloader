"""Correction round 3: update Test_Case_Inventory_staging.csv for changed/removed rows; add new cases.
Never deletes a case. Writes TC_new.csv and tc_changes.json."""
import csv, collections, json, re

CR = 'Correction round 3 (2026-11-18)'
ID = r'(?:\b(?!FR-|DT-|TC-|RT-|SP-|ON-|RR-|PS-|OD-|CR-)[A-Z]{1,3}-\d{3,4}\b)'
fp = {r['our_id']: r for r in csv.DictReader(open('/home/claude/work/p8fix/FP_new.csv', encoding='utf-8'))}
fpb = {r['our_id']: r for r in csv.DictReader(open('/home/claude/work/p8fix/FP_before.csv', encoding='utf-8-sig'))}
tcs = list(csv.DictReader(open('/home/claude/work/p8fix/TC_before.csv', encoding='utf-8')))
HEADER = list(tcs[0].keys())
PRI = re.compile(r'^P[0-4]$')
frinfo = json.load(open('/home/claude/work/p8fix/fr_changes.json'))['fr_log']
emptied = {k for k, v in frinfo.items() if v.get('emptied')}
fr_pri = {}
for r in fp.values():
    if PRI.match(r['priority']) and r['fr_id']:
        fr_pri[r['fr_id']] = r['priority']

def cls(k):
    r = fp.get(k)
    if r is None:
        return 'unknown'
    p = r['priority']
    if PRI.match(p):
        return 'held' if r['release_phase'].startswith('Held') else 'ok'
    if p.startswith('DUPLICATE'):
        return 'alias'
    if p.startswith('NOT A FEATURE (UI copy'):
        return 'uicopy'
    if p.startswith('RETIRED'):
        return 'retired'
    return 'gone'   # annex, not-a-feature, excluded, folded, etc.

def survivor(k):
    r = fp[k]
    if r['priority'].startswith('DUPLICATE'):
        return re.search(r'alias of (\S+)\)', r['priority']).group(1)
    if r['priority'].startswith('RETIRED'):
        return re.search(r'merged into ([A-Z]{1,3}-\d{4})', r['scope_status']).group(1)
    return None

log = collections.defaultdict(list)
for t in tcs:
    if t['status'] == 'RETIRED':
        continue
    rel = t['related_feature_ids']
    frs = re.findall(r'FR-\d+', rel)
    more = re.search(r' and \d+ more', rel)
    ids = re.findall(ID, rel)
    if not ids:
        continue
    newids, notes, gone = [], [], []
    for k in ids:
        c = cls(k)
        if c in ('ok', 'held', 'uicopy', 'unknown'):
            newids.append(k)
        elif c in ('alias', 'retired'):
            s = survivor(k)
            newids.append(s)
            notes.append(f'{k} → {s} ({c})')
        else:
            gone.append(k)
    newids = list(dict.fromkeys(newids))
    # FR ids of remaining rows
    rowfrs = []
    for k in newids:
        f = fp[k]['fr_id'] if k in fp else ''
        if k in fp and cls(k) == 'uicopy':
            mmp = re.search(r'parent (FR-\d+)', fp[k]['scope_status'])
            f = mmp.group(1) if mmp and mmp.group(1) not in emptied else ''
        if f and f not in rowfrs:
            rowfrs.append(f)
    def frnow(k):
        if k not in fp:
            return ''
        if cls(k) == 'uicopy':
            mmp = re.search(r'parent (FR-\d+)', fp[k]['scope_status'])
            return mmp.group(1) if mmp and mmp.group(1) not in emptied else ''
        return fp[k]['fr_id']
    newfrs = []
    for f in frs:
        if f in emptied:
            continue
        had = [k for k in ids if fpb.get(k, {}).get('fr_id') == f]
        still = [k for k in newids if frnow(k) == f]
        if had and not still:
            continue
        newfrs.append(f)
    for k in newids:
        f = frnow(k)
        moved = k in fpb and fpb[k]['fr_id'] != fp[k]['fr_id'] and PRI.match(fp[k]['priority'])
        surv = k not in ids
        if f and (moved or surv) and f not in newfrs:
            newfrs.append(f)
    changed = bool(gone or notes or newfrs != frs)
    if newids and all(cls(k) == 'uicopy' for k in newids) and not rowfrs:
        t['status'] = 'RETIRED'
        t['notes'] += f' | RETIRED {CR}: the rows it tested are UI copy (RT-OBJ-003) whose parent requirement was emptied ({", ".join(frs)}); case kept, not deleted.'
        log['retired'].append((t['test_case_id'], ids))
        continue
    if not newids or all(cls(k) == 'gone' for k in ids):
        if t['test_case_id'] in ('TC-01025', 'TC-01052'):
            # keep the manifest-diff check: re-point to FR-269 (permissions, P0, R1a) and NFR-PRIV-06
            t['related_feature_ids'] = 'FR-269; C-0369, C-0371'
            t['priority'] = 'P0'
            t['scenario'] = t['scenario'] + ' [re-pointed to FR-269 / NFR-PRIV-06 in correction round 3]'
            t['notes'] += f' | {CR}: the 1DM+ permission rows it named ({", ".join(ids)}) moved to the APK evidence annex (RT-OBJ-002); the case is kept as the manifest-diff check of NFR-PRIV-06 under FR-269: every requested permission must be on the approved list and justified by a named FR.'
            log['repointed'].append(t['test_case_id'])
            continue
        t['status'] = 'RETIRED'
        t['notes'] += f' | RETIRED {CR}: every row it tested left the prioritised set ({"; ".join(k + " " + fp[k]["priority"] for k in ids)}); case kept, not deleted.'
        log['retired'].append((t['test_case_id'], ids))
        continue
    if all(cls(k) == 'held' for k in newids) and newids:
        t['status'] = 'HELD'
        t['notes'] += f' | HELD {CR}: every row it tests rests only on the repackaged 1DM+ APK (D-079); not run until DT-002 or a genuine APK confirms them.'
        log['held'].append(t['test_case_id'])
    if all(cls(k) == 'uicopy' for k in newids):
        t['notes'] += f' | {CR}: the rows it names are UI copy (RT-OBJ-003); the case now checks the messages as UI copy of the parent requirement.'
        log['uicopy'].append(t['test_case_id'])
    if changed:
        t['related_feature_ids'] = '; '.join(newfrs) + '; ' + ', '.join(newids) + (more.group(0) if more else '')
        bits = []
        if gone:
            bits.append('removed ' + ', '.join(f'{k} ({fp[k]["priority"]})' for k in gone))
        if notes:
            bits.append('re-pointed ' + ', '.join(notes))
        if newfrs != frs:
            bits.append(f'FR {", ".join(frs)} → {", ".join(newfrs)}')
        t['notes'] += f' | {CR}: ' + '; '.join(bits) + '.'
        log['amended'].append(t['test_case_id'])
    p = {fr_pri.get(f) for f in newfrs if fr_pri.get(f)}
    if len(p) == 1 and t['priority'] != list(p)[0] and t['priority'].startswith('P'):
        old = t['priority']
        t['priority'] = list(p)[0]
        t['notes'] += f' | {CR}: priority {old} → {t["priority"]} (FR priority changed).'
        log['priority'].append(t['test_case_id'])

# TC-00001: RT-OBJ-011 — byte-identity test listed the accelerator rows (now not features; handled above)
# new cases
def tc(i, rel, dom, scen, pre, steps, exp, fail, env, pri, origin, note):
    return dict(test_case_id=f'TC-{i:05d}', related_feature_ids=rel, domain=dom, scenario=scen, preconditions=pre,
                steps=steps, expected_result=exp, failure_mode_covered=fail, environment_required=env, priority=pri,
                origin_source_ids=origin, status='PLANNED', notes=f'NEW {CR}: ' + note)
RIG = 'Product fault-injection HTTP server (design of spike S2 FaultServer)'
new = [
 tc(1100, 'FR-003; A-0064, A-0065', 'ENG', 'FR-003 Retry: default retry budget persists at least as long as ADM (≈ 34 min)', RIG + '; server set to fail every attempt (connection reset)', '1. Start a download with default settings. 2. Let it fail repeatedly. 3. Record the time and the number of attempts until the task becomes failed. 4. Repeat with a user-set maximum of 3.', 'Measured: time to failed; attempts. Pass: default persists ≥ 128 × 16 s ≈ 34 min before failed; with maximum 3, exactly 3 retries.', 'Gives up sooner than ADM on intermittent links', 'E3 Rig lab', 'P0', 'Functional_Requirements.md FR-003 criterion (review C-10); Download_Engine_Specification P-3', 'tests review C-10.'),
 tc(1101, 'FR-001; FR-006; A-0016, ADM-0196', 'ENG', 'FR-001/FR-006 Classic and Smart reproduce ADM behaviour (DT-001) with dynamic splitting behind both', 'ADM 14.0.x on the same device (DT-001); rig profiles: unequal per-connection speeds, server limiting connections, server refusing Range', '1. Run each profile in ADM Classic, ADM Smart, our Classic, our Smart. 2. Record connection count, restarts and completion time.', 'Measured: connections, restarts, time. Pass: our modes match the behaviour observed in ADM per profile (same connection pattern class); dynamic splitting not slower than fixed beyond the S18 margin.', 'Smart mode built on a wrong reading of ADM', 'E3 Rig lab and E4', 'P0', 'Functional_Requirements.md FR-001 [A-0016], FR-006 [ADM-0196] (review C-11)', 'tests review C-11; needs device test DT-001.'),
 tc(1102, 'FR-294; C-0473, C-0475', 'AOS', 'FR-294 Updater: Android refuses the update (D-077)', 'Installed release build; update APK; installer refusal simulated (session commit failure) and, when available, a certified device with the advanced flow off', '1. Trigger an update check and install. 2. Make the platform refuse. 3. Observe app state and notifications for 24 h.', 'Measured: app state; notifications; retries. Pass: installed version keeps working; exactly one notification opens the download page with install help (advanced flow, ADB); 0 retry loops.', 'Silent update failure or retry loop for unregistered apps', 'E2 CI and E4', 'P0', 'Functional_Requirements.md FR-294 [C-0473, C-0475] (D-077; RT-OBJ-009)', 'tests the D-077 updater fallback.'),
 tc(1103, 'FR-302; C-0508, C-0514', 'MSC', 'FR-302 Distribution under D-077: APK install with no Google account; install-help page; no Play link', 'Release APK on the project website and a mirror; Android 8 and Android 17 test devices without a Google account', '1. Install from the website. 2. Open the install-help page in Arabic and English. 3. Make the update source unreachable. 4. Search the build for market:// and play.google.com links.', 'Measured: install; help content; fallback source; links. Pass: installs; help covers unknown sources, Play Protect, advanced flow/ADB and the 7-day warning; alternative official source named; 0 Play links.', 'Instructions missing when verification starts; dead Play links', 'E2 CI and E4', 'P0', 'Functional_Requirements.md FR-302 (D-077)', 'tests the D-077 distribution criterion; C-0515 rate link excluded.'),
 tc(1104, 'FR-383; N-107', 'AOS', 'FR-383 Delta self-update: hash and signing certificate checked before install', 'Two consecutive release builds; patches: valid, corrupted, wrong base, rebuilt package signed with a foreign key', '1. Apply each patch. 2. Observe whether the system installer is called. 3. Observe the fallback download.', 'Measured: installer calls; fallback. Pass: installer called only for the valid patch; every other case falls back to the full package; 100% of fixtures.', 'Corrupted or foreign package handed to the installer', 'E2 CI and E4', 'P3', 'Functional_Requirements.md FR-383 (GIP C-15)', 'tests GIP C-15.'),
 tc(1105, 'FR-383; N-107', 'UIX', 'FR-383 Delta self-update: delta and full size shown before download', 'Update available with a delta', '1. Open the update screen on a metered network.', 'Pass: delta size and full size both shown before any byte is spent.', 'Hidden update cost on metered networks', 'E4 Device lab', 'P3', 'Functional_Requirements.md FR-383', 'tests GIP C-15 user-facing part.'),
 tc(1106, 'FR-382; N-022', 'ENG', 'FR-382 Waste meter: bytes paid twice counted from the ledger', RIG + '; forced restarts and failed resumes', '1. Run downloads with induced restarts. 2. Compare the waste figure with rig-side byte counts.', 'Pass: bytes re-fetched after failed resumes counted exactly on rig runs; waste ratio shown per download and per month; label says counters are the app\'s own.', 'Waste under-reported', 'E3 Rig lab', 'P3', 'Functional_Requirements.md FR-382 (GIP §5 N-022)', 'tests GIP C-14 / §5 field 10.'),
 tc(1107, 'FR-329; N-084', 'UIX', 'FR-329 True extension and bidi isolation of file names (N-062 display part)', 'Fixture names with U+202E, U+2066–2069, Arabic text and double extensions', '1. Add downloads with each fixture name. 2. Read the list, notification and properties in Arabic and English.', 'Pass: the true final extension is shown and cannot be reordered; sentences around the name keep their order; 100% of fixtures.', 'Right-to-left override disguises an extension', 'E2 CI and E4', 'P3', 'Functional_Requirements.md FR-329 (GIP C-3)', 'tests GIP C-3.'),
 tc(1108, 'FR-057; FLD-0071, FLD-0074, TTL-0062', 'PRO', 'FR-057 RSS: regex filter and refresh interval', 'Test feed server with known items; request log', '1. Set a regex and an interval. 2. Publish matching and non-matching items. 3. Count feed requests.', 'Pass: only matching items downloaded; requests at the set interval, not more often; limits enforced.', 'Unwanted downloads; feed polling drains data', 'E3 Rig lab', 'P1', 'Functional_Requirements.md FR-057', 'new rows of the 18:34 baseline.'),
 tc(1109, 'FR-267; FDM-0183, FDM-0211', 'CFG', 'FR-267 Validation of traffic-limit and proxy settings', 'Settings screens', '1. Enter invalid values (negative limits, bad host, port 0, 70000). 2. Save.', 'Pass: each invalid value refused with a message naming the field; nothing invalid saved.', 'Invalid settings saved silently', 'E2 CI', 'P1', 'Functional_Requirements.md FR-267', 'new rows of the 18:34 baseline.'),
 tc(1110, 'FR-070; FDM-0276, TTL-0056', 'CLD', 'FR-070 Remote session hides local-only actions; UPnP off by default', 'Remote-control session from a second device; router with UPnP', '1. Open the list during a remote session. 2. Inspect actions. 3. Check router mappings on a fresh install, then after enabling.', 'Pass: local-only actions hidden; no UPnP mapping until the user enables it.', 'Port opened without consent', 'E4 Device lab', 'P1', 'Functional_Requirements.md FR-070', 'new rows of the 18:34 baseline.'),
 tc(1111, 'FR-037; FDM-0197', 'NET', 'FR-037 Default User-Agent is a standard Chrome-on-Android string', 'Test server logging request headers', '1. Download with defaults. 2. Read the User-Agent and the TLS ClientHello.', 'Pass: standard current Chrome-on-Android UA; TLS ClientHello is the app stack\'s own (no fingerprint imitation).', 'UA boundary crossed into fingerprint imitation', 'E3 Rig lab', 'P1', 'Functional_Requirements.md FR-037', 'new row; boundary class b.'),
 tc(1112, 'FR-181; B-0613', 'AUT', 'FR-181 Service stops when the queue is empty', 'Queue with two short downloads; option on', '1. Let both finish. 2. Time the service stop and notification removal.', 'Pass: service stops ≤ 5 s after the last task; notification removed.', 'Service left running', 'E4 Device lab', 'P1', 'Functional_Requirements.md FR-181', 'new row (survivor of A-0537).'),
 tc(1113, 'FR-086; B-0027', 'UIX', 'FR-086 Link hand-off from another edition opens the add sheet with every field', 'Caller app sending ADM/1DM-style intent extras (URL, name, headers, referer)', '1. Send the intent. 2. Read the add sheet.', 'Pass: every field the caller sent is shown; nothing starts without confirmation (NFR-SAF-04).', 'Fields lost on hand-off', 'E4 Device lab', 'P1', 'Functional_Requirements.md FR-086', 'new row (survivor of A-0498).'),
 tc(1114, 'FR-299; TDM-0127', 'AOS', 'FR-299 Service intent actions accepted only from the app or an approved caller', 'Second test app sending the documented actions', '1. Send start, pause, stop from the app and from an unapproved app.', 'Pass: app actions work; unapproved caller is ignored or asked to confirm.', 'Foreign app controls downloads silently', 'E2 CI and E4', 'P1', 'Functional_Requirements.md FR-299', 'new row.'),
 tc(1115, 'FR-021; A-0120', 'ENG', 'FR-021 Named speed-limit profiles', RIG, '1. Create two profiles. 2. Switch while downloading. 3. Measure the rate.', 'Pass: switching applies within 1 s without restarting segments; rate within PS-14.', 'Profile switch restarts segments', 'E3 Rig lab', 'P2', 'Functional_Requirements.md FR-021', 'new row (survivor of C-0341); first case for this P2 FR.'),
 tc(1116, 'FR-071; A-0447', 'CLD', 'FR-071 Only-premium mode uses the user\'s own accounts; no debrid unlocking', 'Hoster fixture with free and premium paths; user premium account fixture', '1. Enable only-premium. 2. Add free and premium links. 3. Inspect requests.', 'Pass: only links served by the user\'s own premium account start; no request to a debrid unlock endpoint.', 'Crossing the X-8 boundary', 'E3 Rig lab', 'P2', 'Functional_Requirements.md FR-071', 'new row (survivor of B-0707).'),
]
tcs += new
with open('/home/claude/work/p8fix/TC_new.csv', 'w', encoding='utf-8', newline='') as fh:
    w = csv.DictWriter(fh, fieldnames=HEADER)
    w.writeheader()
    w.writerows(tcs)
log['new'] = [t['test_case_id'] for t in new]
json.dump(log, open('/home/claude/work/p8fix/tc_changes.json', 'w'), indent=1)
print({k: len(v) for k, v in log.items()})
print(collections.Counter(t['status'] for t in tcs))
print('retired:', log['retired'][:40])
