"""Correction round 3: re-sync Functional_Requirements.md with FP_new.csv; add criteria from the C-items,
D-077, D-079 and GIP; add FR-382..FR-384. Writes FR_new.md and fr_changes.json."""
import csv, collections, json, re

FP = '/home/claude/work/p8fix/FP_new.csv'
FPB = '/home/claude/work/p8fix/FP_before.csv'
SRC = '/home/claude/work/p8fix/FR_before.md'
OUT = '/home/claude/work/p8fix/FR_new.md'
CR = 'Correction round 3 (2026-11-18)'
ID = r'(?:\b(?!FR-|DT-|TC-|RT-|SP-|ON-|RR-|PS-|OD-|CR-)[A-Z]{1,3}-\d{3,4}\b)'
rows = list(csv.DictReader(open(FP, encoding='utf-8')))
fp = {r['our_id']: r for r in rows}
before = {r['our_id']: r for r in csv.DictReader(open(FPB, encoding='utf-8-sig'))}
PRI = re.compile(r'^P[0-4]$')
by_fr = collections.defaultdict(list)
for r in rows:
    if PRI.match(r['priority']) and r['fr_id']:
        by_fr[r['fr_id']].append(r['our_id'])

def short(rel):
    if rel.startswith('Held pending DT-002 and legal'):
        return 'HELD+LEGAL'
    if rel.startswith('Held pending DT-002'):
        return 'HELD'
    if rel.startswith('Not scheduled — legal'):
        return 'LEGAL'
    for k in ['R1a', 'R1b', 'R2', 'R3', 'R4', 'R5+', 'R5 ']:
        if rel.startswith(k):
            return k.strip()
    if rel.startswith('Unscheduled'):
        return 'Unscheduled'
    return 'NS'

def removal_reason(k):
    r = fp.get(k)
    if r is None:
        return 'not in CSV'
    p = r['priority']
    if p.startswith('DUPLICATE'):
        return p.replace('DUPLICATE (alias of ', 'duplicate, merged into ').rstrip(')')
    if p.startswith('NOT A FEATURE (UI copy'):
        return 'UI copy, not a feature (RT-OBJ-003)'
    if p.startswith('NOT A FEATURE (APK'):
        return 'APK evidence annex (RT-OBJ-002)'
    if p.startswith('NOT A FEATURE'):
        return 'not a feature (RT-OBJ-007)'
    if p.startswith('RETIRED'):
        return 'retired ID'
    if p.startswith('EXCLUDED'):
        return p.lower()
    if p.startswith('FOLDED'):
        return 'folded into a baseline row (GIP C-11)'
    return f'moved to {r["fr_id"]} ({p}, {short(r["release_phase"])})'

def alias_target(k):
    p = fp[k]['priority'] if k in fp else ''
    mm = re.match(r'DUPLICATE \(alias of (\S+)\)', p)
    return mm.group(1) if mm else None

# GIP §5 field 10 per-idea criteria (C-8) and §3 signature criteria are not parsed; §5 only
gip = open('/home/claude/project/BEYOND_ADM/06_INNOVATION/Global_Innovation_Proposal.md', encoding='utf-8').read()
sec5 = gip[gip.index('## 5. Other ideas'):gip.index('## 6. Ideas not proposed')]
crit10 = {}
for line in sec5.splitlines():
    mm = re.match(r'\| \*\*(N-\d{3})\*\*', line)
    if mm:
        cells = [c.strip() for c in line.strip().strip('|').split('|')]
        crit10[mm.group(1)] = cells[-1]

text = open(SRC, encoding='utf-8').read()
lines = text.split('\n')
# locate FR sections
starts = [i for i, l in enumerate(lines) if l.startswith('#### FR-')]
sections = {}
order = []
for n, s in enumerate(starts):
    e = starts[n + 1] if n + 1 < len(starts) else len(lines)
    for j in range(s + 1, e):
        if lines[j].startswith(('### ', '## ')):
            e = j
            break
    fr = re.match(r'#### (FR-\d+)', lines[s]).group(1)
    sections[fr] = (s, e)
    order.append(fr)

changes = {}
ui_by_parent = collections.defaultdict(list)
for r in rows:
    if r['priority'].startswith('NOT A FEATURE (UI copy'):
        mm = re.search(r'parent (FR-\d+)', r['scope_status'])
        if mm:
            ui_by_parent[mm.group(1)].append(r['our_id'])

EXTRA = collections.defaultdict(list)   # fr -> criteria lines to add
REPLACE = {}                            # (fr, startswith) -> new line or None to drop
EXTRA['FR-001'].append("  - [A-0016] (review C-11; Download_Engine_Specification ES-02.2, P-1) 'Classic' (fixed equal split) and 'Smart' reproduce ADM's behaviour as observed in device test DT-001; what ADM's Smart does is UNKNOWN (ADM's tip recommends it for servers that limit multi-threading or refuse resume, which reads like a compatibility mode). The engine's dynamic splitting runs behind both: on the rig profile with unequal per-connection speeds it completes faster than fixed splitting (S16: 7.15 s vs 26.44 s at 8 connections), and on equal-speed links it is not slower than fixed by more than the margin fixed after S18 (S16: 1.2–6.5%).")
REPLACE[('FR-001', '  - [A-0016]')] = None
REPLACE[('FR-006', '  - [ADM-0196]')] = "  - [ADM-0196] (review C-11) The Multi-Threading setting 'Classic / Smart' is offered with ADM's labels; each mode reproduces ADM's behaviour as observed in DT-001, with the engine's dynamic splitting behind both (FR-001 criterion [A-0016])."
EXTRA['FR-003'].append("  - [A-0064, A-0065] (review C-10; Download_Engine_Specification P-3) With default settings the task never gives up sooner than ADM on an intermittent link: against a rig server that fails every attempt, the default budget keeps retrying for at least the ADM default persistence of 128 errors × 16 s ≈ 34 min before 'failed'; a user-set maximum still applies exactly.")
EXTRA['FR-294'].append("  - [C-0473, C-0475] (D-077; RT-OBJ-009 resolution 3) When Android refuses to install an update — for example after Google's developer verification reaches the user's device and the advanced flow is off (07_FEASIBILITY/Distribution_Options.md F7) — the updater detects the refusal, keeps the installed version working, and posts one notification that opens the download page with install help (advanced flow, ADB); no silent failure and no retry loop, in 100% of fixture cases (installer refusal simulated).")
REPLACE[('FR-302', '  - [C-0505, C-0508, C-0510]')] = "  - [C-0508] (D-077, sponsor 17:46: no Google developer registration) The APK is published on the project's own website and its mirrors (channels per `13_ROADMAP/Release_Strategy.md`) and installs on Android 8–17 with no Google account; an Arabic and English install-help page explains unknown sources, Play Protect prompts and, once Google's verification applies to the device, the advanced flow or ADB, with the warning that a 7-day allowance makes later updates fail (Distribution_Options.md F5, F7). A legacy build line is not created unless the sponsor decides it."
REPLACE[('FR-302', '  - [C-0515]')] = None
REPLACE[('FR-302', '  - [C-0514]')] = "  - [C-0514] When an update source is unreachable, the app names an alternative official source (website mirror or self-hosted repository); it never points to a Google Play listing (D-077)."
EXTRA['FR-323'].append("  - (GIP C-9, C-16) Works with no Google account and no Play metadata on either phone; once Google's developer verification applies to the receiving phone it needs the advanced flow or ADB to install (D-077), and the app says so before the transfer starts. Alternatives on record: F-Droid nearby swap and USB/SD repository mirrors; the claimed novelty is app plus engine and rule packs, no-downgrade, without Play or the F-Droid client.")
EXTRA['FR-324'].append("  - (GIP C-9) The check works with no Google account and no Play metadata (the existing offline-verification route is Play-only, W-08). GIP C-2 (P1, R2) waits for the Board ruling on review finding F-11 (§25).")
EXTRA['FR-329'].append("  - [N-062 display part] (GIP C-3) File names always show their true final extension, and right-to-left override and other bidi control characters in names are isolated so they cannot reorder the extension or the sentence around it, in 100% of the fixture names.")
EXTRA['FR-333'].append("  - (GIP C-4, C-13) Signature idea. Per-idea criterion (GIP §5 field 10): " + crit10.get('N-007', ''))
EXTRA['FR-326'].append("  - (GIP C-4, C-13) No longer a signature idea; priority unchanged.")
EXTRA['FR-319'].append("  - (GIP C-1, C-13) Priority P1 (prior art: DontKillMyApp benchmark); no longer a signature idea.")
EXTRA['FR-327'].append("  - (GIP C-1) Priority P1 (prior art: Wget2 issue #580 overlap proposal). Per-idea criterion (GIP §5 field 10): " + crit10.get('N-003', ''))
EXTRA['FR-328'].append("  - (GIP C-1) Priority P1 (prior art: Chunk, open-source tool for slow servers).")
EXTRA['FR-071'].append("  - [A-0447] Only-premium mode uses only the user's own premium hoster accounts (not app payment; final check NF-6); it never unlocks links through a debrid service (X-8).")
EXTRA['FR-037'].append("  - [FDM-0197] The default User-Agent is a standard, current Chrome-on-Android string (boundary class b, `07_FEASIBILITY/Circumvention_Exclusions.md`); no TLS-fingerprint imitation (A-0266 EXCLUDED).")
EXTRA['FR-070'].append("  - [FDM-0276, TTL-0056] During a remote session, actions that only work locally are hidden; UPnP mapping of the web-interface port is off by default and needs the user's explicit choice (NFR-SAF-02 served-API rule).")
EXTRA['FR-057'].append("  - [FLD-0071, FLD-0074, TTL-0062] A feed item is downloaded only if it matches the user's regular expression; the feed is refreshed at the set interval (minimum and maximum enforced) and not more often (request log at the test server).")
EXTRA['FR-267'].append("  - [FDM-0183, FDM-0211] Invalid traffic-limit or proxy values are refused with a message naming the field; nothing invalid is saved.")
EXTRA['FR-299'].append("  - [TDM-0127] Documented service intent actions (start, pause, stop) reach the engine only from the app itself or a caller the user approved (NFR-SAF-04).")
EXTRA['FR-181'].append("  - [B-0613] With 'stop when the queue is empty' on, the service stops within 5 s after the last task finishes and the notification is removed.")
EXTRA['FR-086'].append("  - [B-0027] A link handed over from another edition (ADM/1DM intent extras) opens the add sheet with every field the caller sent.")
EXTRA['FR-021'].append("  - [A-0120] Named speed-limit profiles can be created, renamed and switched; switching applies within 1 s without restarting segments (FR-006 limiter rule).")

newfr = {
 'FR-382': dict(after='FR-335', title='Waste meter and true on-wire cost (N-022)', pri='P3', ids=['N-022'], split='FR-335 (correction round 3, GIP C-13/C-14)',
   statement='The download module shall provide Waste meter and true on-wire cost: it shows how many bytes were paid for twice (restarts, failed resumes) and how far real consumption exceeded the file size, per download and per month.',
   crit=['  - (GIP §5 field 10) ' + crit10.get('N-022', ''), '  - Signature idea (GIP C-13); reads the crash-consistent byte ledger committed in R1 (X-7, OD-1 approved by the sponsor in D-078).', '  - Usability test with at least 10 target users (Yemen) per feature passes the task-success rate set in Phase 10 (build plan §5.7).', '  - Universal criteria U2 and U3 apply.']),
 'FR-383': dict(after='FR-346', title='Delta updates for the app itself (N-107)', pri='P3', ids=['N-107'], split='FR-346 (correction round 3, GIP C-15)',
   statement='The download module shall provide delta updates for the app itself: an update is fetched as a binary difference against the installed package and rebuilt on the phone.',
   crit=['  - (GIP C-15) Before the system installer is called, the rebuilt package\'s SHA-256 equals the published full-package hash and its signing certificate equals the installed app\'s; a failed check falls back to the full package, in 100% of fixture cases (corrupted patch, wrong base, foreign signature).', '  - The download size of each delta is reported next to the full size on the update screen (metered users, D-077: every update is an off-Play download).', '  - If Android refuses the install (FR-294 updater rule, D-077), the delta path behaves like the full path: the installed version keeps working and the user gets one notification with install help.', '  - Universal criteria U2 and U3 apply.']),
 'FR-384': dict(after='FR-023', title='HLS and DASH as download protocols — R1b part', pri='P0', ids=['A-0156', 'A-0157'], split='FR-023 (correction round 3, RT-OBJ-012: R1 split into R1a/R1b, one release per FR)',
   statement='The download module shall provide these capabilities of "HTTP family" in A2 Protocols and sources: HLS (m3u8) as a download protocol; MPEG-DASH (mpd) as a download protocol.',
   crit=None),
}

def rel_text(ids):
    c = collections.Counter(short(fp[k]['release_phase']) for k in ids)
    parts = []
    for key in ['R1a', 'R1b', 'R2', 'R3', 'R4', 'R5', 'R5+', 'Unscheduled']:
        if c.get(key):
            parts.append(f'{key} ({c[key]})')
    held = [k for k in ids if short(fp[k]['release_phase']) in ('HELD', 'HELD+LEGAL')]
    legal = [k for k in ids if short(fp[k]['release_phase']) in ('LEGAL', 'HELD+LEGAL')]
    if held:
        parts.append(f'held pending DT-002 (D-079) ({len(held)})')
    if legal:
        parts.append(f'not scheduled until legal review ({len(legal)}: {", ".join(legal)})')
    return '; '.join(parts) if parts else 'none'

out_sections = {}
fr_log = {}
for fr in order:
    s, e = sections[fr]
    sec = lines[s:e]
    ids_new = by_fr.get(fr, [])
    src_i = next(i for i, l in enumerate(sec) if l.startswith('- **Source row IDs:**'))
    srcline = sec[src_i][len('- **Source row IDs:** '):]
    mm = re.match(r'((?:' + ID + r'(?:, )?)+)(.*)$', srcline)
    old_ids = re.findall(ID, mm.group(1)) if mm else []
    suffix = mm.group(2) if mm else ''
    removed = [k for k in old_ids if k not in ids_new]
    added = [k for k in ids_new if k not in old_ids]
    ordered = [k for k in old_ids if k in ids_new] + added
    pri_i = next(i for i, l in enumerate(sec) if l.startswith('- **Priority:**'))
    old_pri_line = sec[pri_i]
    split = re.search(r' · \*\*Split from:\*\*.*$', old_pri_line)
    split = split.group(0) if split else ''
    held_ids = [k for k in ordered if short(fp[k]['release_phase']) in ('HELD', 'HELD+LEGAL')]
    if not ordered:
        sec[pri_i] = f'- **Priority:** — · **Rows:** 0 · **Release:** none — FR emptied in {CR}; kept as a numbered record{split}'
        sec[src_i] = f'- **Source row IDs:** none (was: {", ".join(old_ids)}; ' + '; '.join(f'{k} {removal_reason(k)}' for k in removed) + ')'
        sec.insert(pri_i, '- **Status:** EMPTIED in correction round 3 — no prioritised row is left; the number is not reused.')
        fr_log[fr] = dict(emptied=True, removed=removed, added=[])
        out_sections[fr] = sec
        continue
    pris = {fp[k]['priority'] for k in ordered}
    assert len(pris) == 1, (fr, pris)
    pri = pris.pop()
    sec[pri_i] = f'- **Priority:** {pri} · **Rows:** {len(ordered)} · **Release:** {rel_text(ordered)}{split}'
    note = ''
    if removed:
        note = ' (' + CR + ' removed: ' + '; '.join(f'{k} — {removal_reason(k)}' for k in removed) + ')'
    if added:
        note += f' (added in {CR}: {", ".join(added)})'
    sec[src_i] = f'- **Source row IDs:** {", ".join(ordered)}{suffix}{note}'
    if added or removed:
        st_i = next(i for i, l in enumerate(sec) if l.startswith('- **Statement:**'))
        st = sec[st_i]
        first = before[old_ids[0]]['feature_en'] if old_ids and old_ids[0] in before else None
        pos = st.find(first) if first else -1
        if pos > 0:
            prefix = re.sub(r'the \d+ (P\d) capabilities', lambda mm: f'the {len(ordered)} {mm.group(1)} capabilities', st[:pos])
            sec[st_i] = prefix + '; '.join(fp[k]['feature_en'] for k in ordered) + f'. ({CR}: statement re-listed from the current rows.)'
        else:
            sec[st_i] = st.rstrip() + f' ({CR}: rows now {", ".join(ordered)}.)'
    # criteria editing
    ac_i = next((i for i, l in enumerate(sec) if l.startswith('- **Acceptance criteria:**')), None)
    tr_i = next((i for i, l in enumerate(sec) if l.startswith('- **Test reference:**')), len(sec))
    newcrit = []
    dropped = []
    replaced = []
    for l in sec[ac_i + 1:tr_i]:
        key = next((k for (f2, k) in REPLACE if f2 == fr and l.startswith(k)), None)
        if key is not None:
            rep = REPLACE[(fr, key)]
            if rep is None:
                ids_l = re.findall(ID, l)
                if ids_l and all(k not in ordered for k in ids_l):
                    dropped.append(l.strip()[:60])
                else:
                    replaced.append(l.strip()[:60])
            else:
                newcrit.append(rep)
                replaced.append(l.strip()[:60])
            continue
        b = re.match(r'(  - \[)([^\]]*)(\].*)$', l)
        if b:
            ids_in = re.findall(ID, b.group(2))
            if ids_in:
                keep = []
                for k in ids_in:
                    if k in ordered:
                        keep.append(k)
                    elif alias_target(k) and alias_target(k) in ordered:
                        keep.append(alias_target(k))
                keep = list(dict.fromkeys(keep))
                if not keep:
                    dropped.append(l.strip()[:60])
                    continue
                if keep != ids_in:
                    rest = re.sub(r'^(' + ID + r'(?:, ' + ID + r')*)', '', b.group(2))
                    l = b.group(1) + ', '.join(keep) + rest + b.group(3)
        lr = re.match(r'(  - Rows with evidence status likely/unverified \()([^)]*)(\).*)$', l)
        if lr:
            ids_in = re.findall(ID, lr.group(2))
            keep = [k for k in ids_in if k in ordered]
            if not keep:
                continue
            l = lr.group(1) + ', '.join(keep) + lr.group(3)
        newcrit.append(l)
    adds = list(EXTRA.get(fr, []))
    if fr in ui_by_parent:
        adds.append(f'  - [UI copy, RT-OBJ-003] The attached messages {", ".join(sorted(ui_by_parent[fr]))} exist in Arabic and English with one suggested action each (NFR-REL-05) and appear in the state they describe; they are checked as UI copy of this requirement, not as features.')
    if held_ids:
        adds.append(f'  - Held rows (D-079): {", ".join(held_ids)} rest only on the third-party repackaged 1DM+ 20.0 APK; they are not built, tested or counted for release until confirmed on the genuine 1DM/1DM+ (device test DT-002 or a genuine APK).')
    if fr.startswith('FR-') and any(k.startswith('N-') for k in ordered) and len(ordered) > 1:
        per = [f'  - [{k}] (GIP C-8, §5 field 10) {crit10[k]}' for k in ordered if k in crit10]
        if per:
            newcrit = [l for l in newcrit if 'gets a success measure and a correctness measure' not in l]
            adds = per + adds
    if replaced:
        adds.append(f'  - ({CR}) Criteria reworded from the review C-items or D-077 (old text begins): ' + ' | '.join(replaced) + '.')
    if dropped:
        adds.append(f'  - ({CR}) Criteria removed because every row they named left this FR: ' + ' | '.join(dropped) + '.')
    sec = sec[:ac_i + 1] + newcrit + adds + sec[tr_i:]
    out_sections[fr] = sec
    fr_log[fr] = dict(removed=removed, added=added, dropped=len(dropped), held=len(held_ids), pri=pri, rows=len(ordered))

# new FR sections
def make_new(fr, d):
    ids = d['ids']
    sec = [f'#### {fr} — {d["title"]}', '', f'- **Statement:** {d["statement"]}',
           f'- **Priority:** {d["pri"]} · **Rows:** {len(ids)} · **Release:** {rel_text(ids)} · **Split from:** {d["split"]}',
           f'- **Source row IDs:** {", ".join(ids)}', '- **Acceptance criteria:**']
    if d['crit'] is None:  # FR-384: move the A-0156 / A-0157 criteria from FR-023
        s, e = sections['FR-023']
        for l in lines[s:e]:
            if l.startswith(('  - [A-0156]', '  - [A-0157]')):
                sec.append(l)
        sec.append('  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.')
        s, e = sections['FR-023']
        tr = next(l for l in lines[s:e] if l.startswith('- **Test reference:**'))
        sec.append(tr.replace('TC-00042, ', ''))
    else:
        sec += d['crit']
        sec.append('- **Test reference:** ' + ('TC-01104, TC-01105' if fr == 'FR-383' else 'TC-01106') + ' (`Test_Case_Inventory_staging.csv`, added in correction round 3).')
    sec.append('')
    return sec

# FR-023 keeps the HLS/DASH criteria removed by the generic rule (rows moved) -> they are in FR-384 now
final = []
i = 0
emitted = set()
while i < len(lines):
    l = lines[i]
    mm = re.match(r'#### (FR-\d+)', l)
    if mm and mm.group(1) in sections:
        fr = mm.group(1)
        s, e = sections[fr]
        final += out_sections[fr]
        i = e
        for nf, d in newfr.items():
            if d['after'] == fr:
                final += make_new(nf, d)
        continue
    final.append(l)
    i += 1
txt = '\n'.join(final)

# index table rebuild
def section_meta(sec_lines):
    title = re.match(r'#### FR-\d+ — (.*)', sec_lines[0]).group(1)
    pl = next(l for l in sec_lines if l.startswith('- **Priority:**'))
    pm = re.match(r'- \*\*Priority:\*\* (\S+) · \*\*Rows:\*\* (\d+) · \*\*Release:\*\* (.*?)(?: · \*\*Split from|$)', pl)
    return title, pm.group(1), pm.group(2), pm.group(3)
allsec = dict(out_sections)
for nf, d in newfr.items():
    allsec[nf] = make_new(nf, d)
idx_lines = []
for l in txt.split('\n'):
    mm = re.match(r'\| (FR-\d+) \| ', l)
    if mm and mm.group(1) in allsec:
        fr = mm.group(1)
        t, p, n, rel = section_meta(allsec[fr])
        idx_lines.append(f'| {fr} | {t} | {p} | {n} | {rel} |')
        for nf, d in newfr.items():
            if d['after'] == fr:
                t, p, n, rel = section_meta(allsec[nf])
                idx_lines.append(f'| {nf} | {t} | {p} | {n} | {rel} |')
    else:
        idx_lines.append(l)
txt = '\n'.join(idx_lines)
open(OUT, 'w', encoding='utf-8').write(txt)

# coverage counts
cov = collections.defaultdict(lambda: [0, 0])
for fr, sec in allsec.items():
    t, p, n, rel = section_meta(sec)
    if p.startswith('P'):
        cov[p][0] += 1
        cov[p][1] += int(n)
json.dump(dict(fr_log=fr_log, coverage=cov, n_fr=len(allsec)), open('/home/claude/work/p8fix/fr_changes.json', 'w'), indent=1)
print(dict(cov), len(allsec))
print('emptied', [k for k, v in fr_log.items() if v.get('emptied')])
print('changed', sum(1 for v in fr_log.values() if v.get('removed') or v.get('added')))
