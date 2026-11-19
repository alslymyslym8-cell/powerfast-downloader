#!/usr/bin/env python3
"""Build the BEYOND ADM pre-Phase-1 import package (staging files only). Run with python3 -I."""
import csv, re, os, sys, hashlib, shutil, collections, json

sys.path.insert(0, '/home/claude/merge_tools')
import catalog as C

RES = '/home/claude/research'
OUT = '/home/claude/out'
TGT = '/home/claude/project/BEYOND_ADM'  # live project: headers and seed rows are READ only
PKG = '/home/claude/merge_tools2/pkg_out'
OLD = '/home/claude/project/BEYOND_ADM/IMPORT_PRE_PHASE1'
FPRIO = '/home/claude/project/BEYOND_ADM/08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv'
DATE = '2026-11-18'
ACC = 'pre-Phase-1 research (other conversation)'
IMPORTED = 'IMPORTED PRE-PHASE-1 - not verified under Research_Standards'
AUDIT = 'NOT STARTED (pre-Phase-1 import available)'
NI = 'NOT INVESTIGATED'
UNK = 'UNKNOWN'
WARN = []

def hdr(rel):
    with open(os.path.join(TGT, rel), encoding='utf-8-sig', newline='') as f:
        return next(csv.reader(f))

def rcsv(path):
    with open(path, encoding='utf-8-sig', newline='') as f:
        return list(csv.DictReader(f))

def wcsv(rel, header, rows):
    p = os.path.join(PKG, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8', newline='') as f:
        w = csv.writer(f, lineterminator='\r\n')
        w.writerow(header)
        for r in rows:
            if isinstance(r, dict):
                missing = [k for k in r if k not in header]
                assert not missing, (rel, missing)
                w.writerow([r.get(k, '') for k in header])
            else:
                assert len(r) == len(header), (rel, r)
                w.writerow(r)
    return p

def sha(p):
    h = hashlib.sha256()
    with open(p, 'rb') as f:
        for b in iter(lambda: f.read(1 << 20), b''):
            h.update(b)
    return h.hexdigest()

if os.path.exists(PKG):
    shutil.rmtree(PKG)
os.makedirs(PKG)

master = rcsv(os.path.join(OUT, 'baseline_master.csv'))
assert len(master) == 2727
mid = {r['id']: r for r in master}

# ------------------------------------------------------------------ research files to store (step 8)
store = []  # (src_path, dest_rel)
for fn in sorted(os.listdir(RES)):
    p = os.path.join(RES, fn)
    if os.path.isfile(p) and (fn.endswith('.md') or fn.endswith('.csv')):
        store.append((p, 'RESEARCH_RECORDS/' + fn))
store.append((os.path.join(OUT, 'build_plan.md'), 'RESEARCH_RECORDS/build_plan_no_payment_security.md'))
store.append((os.path.join(OUT, 'baseline_master.csv'), 'RESEARCH_RECORDS/baseline_master.csv'))
store.append((os.path.join(OUT, 'download-manager-features.xlsx'), 'RESEARCH_RECORDS/download-manager-features.xlsx'))
for s, d in store:
    dp = os.path.join(PKG, d)
    os.makedirs(os.path.dirname(dp), exist_ok=True)
    shutil.copy2(s, dp)

# ------------------------------------------------------------------ sources (step 4)
SRC = []  # dicts
src_by_key = {}
_old_src = rcsv(os.path.join(OLD, 'PROJECT_CONTROL/SOURCE_REGISTRY_import.csv'))
def _skey(url_or_path, title):
    return url_or_path if not url_or_path.startswith('UNKNOWN') else 'TITLE:' + title
OLD_SRC = {_skey(r['url_or_path'], r['title']): r for r in _old_src}
_n = [max(int(r['source_id'][4:]) for r in _old_src)]
SRC_STATS = collections.Counter()
def add_src(key, **kw):
    k = _skey(kw.get('url_or_path', ''), kw.get('title', UNK))
    if k in OLD_SRC:
        sid = OLD_SRC[k]['source_id']; SRC_STATS['reused'] += 1
    else:
        _n[0] += 1
        sid = 'SRC-%05d' % _n[0]; SRC_STATS['new'] += 1
    row = dict(source_id=sid, url_or_path='', title=UNK, source_type='', publisher=UNK, publication_date=UNK, access_date=DATE,
               app_ids='', app_version_covered=UNK, reliability_tier=UNK, accessed_by=ACC, notes='')
    row.update(kw)
    SRC.append(row)
    src_by_key[key] = row
    return sid

add_src('client_requirements', url_or_path='client_requirements.txt (sponsor document held by the client; not included in this package)',
        title='Beyond ADM - Universal Download & Digital Resource Acquisition Platform: Comprehensive Feature Requirements & Open-Ended Technology Discovery (24 sections)',
        source_type='Sponsor requirements document', publisher='Sponsor (client)', publication_date=UNK, reliability_tier='n/a',
        notes='Sponsor document the target project does not yet hold; registered as a proposed new mandate source (see NEW_REQUIREMENTS_REGISTER_import.md). Governing input, not research evidence. SHA-256 %s.' % sha(os.path.join(RES, 'client_requirements.txt')))

APKS = [
    ('adm', 'com_dv_adm-14-0-38-android6.apk', 'com.dv.adm', '14.0.38 (versionCode 140038)', 'ADM 14.0.38', 'team1_adm_android.md', 'adm_apk_delta.csv', ''),
    ('1dm', '1DM_v20_0__Premium_.apk', 'idm.internet.download.manager.plus', '20.0 (versionCode 30257)', '1DM+ 20.0', 'onedm_android_apk.md', 'onedm_apk_delta.csv',
     '1DM+ copy repackaged by a third party (signing file META-INF/BALA.RSA; LITEAPKS / 9mod strings); premium features presumably unlocked; not the developer\'s original build. '),
    ('fdm_and', 'fdm_armv8.apk', 'org.freedownloadmanager.fdm', '6.36.0.7132 (versionCode 14265)', 'FDM Android 6.36.0', 'fdm_android_apk.md', 'fdm_apk_delta.csv', 'arm64-v8a only. '),
    ('tdm', '52d5f4d9-turbo-download-manager-8-05.apk', 'com.okythoos.android.tdmpro', '8.05 (versionCode 805)', 'Turbo Download Manager 8.05', 'turbodm_android_apk.md', 'turbodm_apk_delta.csv', ''),
    ('flud', 'a81e85fd-flud-torrent-downloader.apk', 'com.delphicoder.flud', '1.8.3.1 (versionCode 2000095)', 'Flud 1.8.3.1', 'torrent_apps_apk.md', 'torrent_apps_delta.csv', 'x86_64-only Play-derived split. '),
    ('ttorrent', '674943e1-ttorrent-lite.apk', 'hu.tagsoft.ttorrent.lite', '1.8.3 (versionCode 30000168)', 'tTorrent Lite 1.8.3', 'torrent_apps_apk.md', 'torrent_apps_delta.csv', 'signed with META-INF/BNDLTOOL.RSA (bundletool universal APK). '),
]
apk_src = {}
for key, fname, pkg, ver, label, rep, delta, extra in APKS:
    h = sha('/mnt/user-data/uploads/' + fname)
    apk_src[key] = add_src('apk:' + key, url_or_path='sponsor-supplied APK file "%s" (package %s; file not included in this package)' % (fname, pkg),
        title='%s APK (%s)' % (label, pkg), source_type='Application package (static reading)', publisher='UNKNOWN (sponsor-supplied copy; provenance not established)',
        app_version_covered=ver, reliability_tier='UNKNOWN (proposed: tier 1 if the copy is shown to be an original signed build)',
        notes='sponsor-supplied APK; static reading only; nothing was executed or tested. %sSHA-256 of the file: %s. Findings: RESEARCH_RECORDS/%s and %s.' % (extra, h, rep, delta))

def first_heading(p):
    if p.endswith('.xlsx'):
        return 'Spreadsheet of the master feature list and summaries'
    with open(p, encoding='utf-8-sig') as f:
        for line in f:
            line = line.strip()
            if p.endswith('.csv'):
                return 'CSV dataset (columns: %s)' % line[:160]
            if line.startswith('#'):
                return line.lstrip('# ').strip()[:200]
    return UNK

rec_src = {}
for s, d in store:
    fn = os.path.basename(d)
    rec_src[fn] = add_src('rec:' + fn, url_or_path=d, title=first_heading(s), source_type='Pre-Phase-1 research record (internal secondary record)',
        publisher='pre-Phase-1 research teams (other conversation)', publication_date=DATE, reliability_tier='n/a (internal record; cites its own sources)',
        notes='Produced on 2026-11-18 before Phase 0 approval and Phase 1 authorisation. Not evidence by itself: each claim must trace to the external source it cites. Stored copy in this package.')
# alias: research/build_plan.md original
assert 'build_plan.md' in rec_src

# URL extraction
URLRX = re.compile(r'https?://[^\s<>"\'`|\]\[{}]+')
def clean_url(u):
    u = u.rstrip('.,;:!?*_\'"')
    while u.endswith(')') and u.count('(') < u.count(')'):
        u = u[:-1].rstrip('.,;:!?*_')
    return u
url_files = collections.defaultdict(set)
url_count = collections.Counter()
url_title = {}
MDLINK = re.compile(r'\[([^\]]{2,120})\]\((https?://[^)\s]+)\)')
scan = [p for p, d in store if not p.endswith('.xlsx')]
for p in scan:
    t = open(p, encoding='utf-8-sig').read()
    for m in MDLINK.finditer(t):
        url_title.setdefault(clean_url(m.group(2)), m.group(1).strip())
    for line in t.split('\n'):
        mm = re.match(r'\|\s*([A-Z][A-Z0-9-]{1,14})\s*\|\s*(https?://\S+?)\s*(\||\()', line)
        if mm:
            url_title.setdefault(clean_url(mm.group(2)), 'UNKNOWN (cited in %s as source key %s)' % (os.path.basename(p), mm.group(1)))
    for u in URLRX.findall(t):
        u = clean_url(u)
        if not re.match(r'https?://[A-Za-z0-9-]+\.[A-Za-z0-9.-]+', u):
            continue
        url_files[u].add(os.path.basename(p))
        url_count[u] += 1

ARTEFACT = {'liteapks.com', 'update.9mod.com', 'www.domain.com', 't.me', 'www.google.com', 'google.com', 'www.bing.com', 'search.yahoo.com', 'www.baidu.com', 'yandex.ru',
            'cdn.jsdelivr.net', 'up.freedownloadmanager.org', 'bt.home-ix.ru'}
OFFICIAL = {'www.internetdownloadmanager.com', 'internetdownloadmanager.com', 'test.internetdownloadmanager.com', 'secure.internetdownloadmanager.com', 'support.jdownloader.org',
            'my.jdownloader.org', 'jdownloader.org', 'www.freedownloadmanager.org', 'advancedapp.kz', 'adm.dimonvideo.ru', 'www.apps2sd.info', 'apps2sd.info', 'gopeed.com',
            'www.tixati.com', 'curl.se', 'www.gnu.org', 'rclone.org', 'aria2.github.io', 'www.libtorrent.org', 'www.qbittorrent.org', 'www.biglybt.com', 'nzbget.com', 'sabnzbd.org',
            'airdcpp.net', 'localsend.org', 'api.real-debrid.com', 'docs.alldebrid.com', 'www.premiumize.me', 'www.torbox.app', 'api.torbox.app', 'www.synology.com',
            'persepolisdm.github.io', 'www.neatdownloadmanager.com', 'ninjadownloadmanager.com', 'flashget.com', 'mac.eltima.com', 'wiki.eltima.com', 'www.downthemall.org',
            'www.downloadhelper.net', 'www.4kdownload.com', 'ytdlnis.org', 'streamlink.github.io', 'deluge.readthedocs.io', 'docs.ipfs.tech', 'commons.apache.org', 'square.github.io',
            'ffmpeg.org', 'docs.pcloud.com', 'core.telegram.org', 'docs.virustotal.com', 'wiki.sponsor.ajay.app', 'arti.torproject.org', 'kotlinlang.org', 'jellyfin.org',
            'snaptubeapp.zendesk.com', 'blogs.opera.com', 'www.dropbox.com', 'opensubtitles.tawk.help', 'utorrent-app.sourceforge.io', 'zenodo.org', 'archive.org', 'www.bittorrent.org',
            'docs.github.com', 'docs.aws.amazon.com', 'docs.cloud.google.com', 'learn.microsoft.com', 'developers.google.com', 'support.google.com', 'firefox-source-docs.mozilla.org',
            'support.mozilla.org', 'developer.amazon.com', 'android-developers.googleblog.com', 'blog.google'}
PLATFORM_DOC = {'developer.android.com', 'source.android.com', 'www.rfc-editor.org', 'datatracker.ietf.org', 'developer.mozilla.org', 'developer.samsung.com', 'mimesniff.spec.whatwg.org',
                'www.w3.org', 'chromium.googlesource.com', 'gerrit.googlesource.com'}
STORE = {'play.google.com', 'f-droid.org', 'addons.mozilla.org', 'flathub.org', 'android.izzysoft.de', 'cafebazaar.ir', 'central.sonatype.com'}
FORUM = {'forum.f-droid.org', 'community.brave.app', 'lemmy.world', 'www.reddit.com', 'reddit.com', 'www.xda-developers.com', 'bugs.launchpad.net', 'www.androidtablets.net'}
MIRROR = {'www.apkmirror.com', 'apkmirror.com', 'advanced-download-manager.en.uptodown.com', 'atorrent.en.uptodown.com', 'adm.en.aptoide.com', 'www.appsapk.com', 'pdalife.com',
          'getmodpc.net', 'www.rockmods.net', 'advanced-download-manager.apk.cafe', 'advanced-download-manager.soft112.com', 'download-manager-for-android.fileplanet.com',
          'advanced-download-manager-torrent-downloader.en.softonic.com', 'www.softpedia.com', 'mobile.softpedia.com', 'malavida.com', 'newreleases.io', 'sourceforge.net', 'appdoze.net'}
ENCYC = {'en.wikipedia.org', 'zh.wikipedia.org', 'grokipedia.com', 'alternativeto.net'}

def host(u):
    return re.sub(r'^https?://([^/]+).*', r'\1', u).lower()

def classify_url(u):
    """return (source_type, reliability_tier, proposed_class_letter, publisher)"""
    h = host(u)
    path = u.split(h, 1)[-1] if h in u.lower() else ''
    if h in ('github.com', 'codeberg.org', 'gitlab.com'):
        parts = [x for x in path.split('/') if x]
        owner = parts[0] if parts else UNK
        pub = 'Repository owner: %s (%s)' % (owner, h)
        if len(parts) >= 3 and parts[2] in ('issues', 'discussions', 'pull', 'pulls'):
            return ('Developer discussion (issue tracker)', '4', 'D', pub)
        if len(parts) >= 3 and parts[2] in ('blob', 'tree', 'raw', 'commit'):
            return ('Source code repository (file)', '1', 'C', pub)
        if len(parts) >= 3 and parts[2] in ('releases', 'wiki'):
            return ('Official repository (releases / wiki)', '1', 'A', pub)
        return ('Official repository (README / repository page)', '1', 'A', pub)
    if h == 'raw.githubusercontent.com':
        parts = [x for x in path.split('/') if x]
        return ('Source code repository (raw file)', '1', 'C', 'Repository owner: %s (GitHub)' % (parts[0] if parts else UNK))
    if h in ('chromium.googlesource.com', 'gerrit.googlesource.com'):
        return ('Source code repository', '1', 'C', 'Google (googlesource)')
    if h in PLATFORM_DOC:
        pub = {'developer.android.com': 'Google (Android Developers)', 'source.android.com': 'Google (Android Open Source Project)', 'www.rfc-editor.org': 'RFC Editor (IETF)',
               'datatracker.ietf.org': 'IETF', 'developer.mozilla.org': 'Mozilla (MDN)', 'developer.samsung.com': 'Samsung'}.get(h, UNK)
        return ('Platform documentation or protocol specification', '2', 'A', pub)
    if h in STORE:
        pub = {'play.google.com': 'Google Play (listing text by the app developer)', 'f-droid.org': 'F-Droid', 'addons.mozilla.org': 'Mozilla Add-ons', 'flathub.org': 'Flathub',
               'android.izzysoft.de': 'IzzyOnDroid', 'central.sonatype.com': 'Maven Central'}.get(h, UNK)
        return ('Store or package listing', '1', 'A', pub)
    if h in OFFICIAL:
        return ('Official site or official documentation', '1', 'A', UNK)
    if h in FORUM:
        return ('Forum or developer discussion', '4', 'D', UNK)
    if h in MIRROR:
        return ('APK mirror or download portal listing', UNK, 'D', UNK)
    if h in ENCYC:
        return ('Encyclopedia or directory', UNK, 'D', {'en.wikipedia.org': 'Wikipedia', 'zh.wikipedia.org': 'Wikipedia', 'alternativeto.net': 'AlternativeTo'}.get(h, UNK))
    return ('Web page (article, review or other)', UNK, 'D', UNK)

url_src = {}
for u in sorted(url_files, key=lambda x: (host(x), x)):
    st, tier, cls, pub = classify_url(u)
    note = 'Cited in our research files: %s (%d occurrence%s).' % (', '.join(sorted(url_files[u])), url_count[u], '' if url_count[u] == 1 else 's')
    if host(u) in ARTEFACT:
        note += ' Probably an artefact rather than a cited source (string found inside an APK, example URL, search-engine default or service endpoint); registered so nothing is dropped.'
    url_src[u] = add_src('url:' + u, url_or_path=u, title=url_title.get(u, UNK), source_type=st, publisher=pub, reliability_tier=tier,
                         notes=note + ' Page content was read by the pre-Phase-1 research (WebFetch summaries or repository clones), not re-read for this import.')

# document-name sources (found_in names that are documents): link per row to the URLs in that row's notes
doc_src = {}      # hint -> list of SRC ids (all rows)
doc_row_urls = {}  # (row id, hint) -> [urls]
for r in master:
    for n in [x.strip() for x in r['found_in'].split(';')]:
        kind, tgt = C.NAMEMAP.get(n, ('?', ''))
        if kind != 'S':
            continue
        hints = C.DOCSRC[tgt][1]
        us = [clean_url(u) for u in URLRX.findall(r['notes'] + ' ' + r['description_en'])]
        us = [u for u in us if u in url_src and any(h in u.lower() for h in hints)]
        doc_row_urls[(r['id'], tgt)] = us
        for u in us:
            doc_src.setdefault(tgt, [])
            if url_src[u] not in doc_src[tgt]:
                doc_src[tgt].append(url_src[u])
doc_named = {}
for hint, (title, hints) in C.DOCSRC.items():
    if any(not doc_row_urls.get((r['id'], hint), [True]) for r in master if (r['id'], hint) in doc_row_urls):
        doc_named[hint] = add_src('doc:' + hint, url_or_path='UNKNOWN (document named in baseline found_in; URL not recorded in the citing row)', title=title,
                      source_type='Documentation or specification (named only)', notes='Named as a found_in value in baseline_master.csv; at least one citing row records no URL for it.')
        doc_src.setdefault(hint, []).append(doc_named[hint])

# ------------------------------------------------------------------ applications (step 1)
APPH = hdr('PROJECT_CONTROL/APPLICATION_REGISTRY.csv')
seed_rows = {r['app_id']: r for r in rcsv(os.path.join(TGT, 'PROJECT_CONTROL/APPLICATION_REGISTRY.csv'))}
pid = {}
counters = {'AND': 7, 'DSK': 9, 'BRW': 10, 'ADJ': 0}
prod = {}
for p in C.PRODUCTS:
    if p['seed']:
        assert p['seed'] in seed_rows, p['seed']
        pid[p['key']] = p['seed']
    else:
        counters[p['prefix']] += 1
        pid[p['key']] = '%s-%03d' % (p['prefix'], counters[p['prefix']])
    prod[p['key']] = p
idprod = {pid[k]: prod[k] for k in prod}

def resolve_app(s):
    """'@key...' -> id"""
    return re.sub(r'@([a-z0-9_]+)', lambda m: pid[m.group(1)], s)

def verify_ref(p, fn):
    path = os.path.join(RES, fn)
    if not os.path.exists(path):
        WARN.append('missing ref file %s for %s' % (fn, p['name']))
        return False
    t = open(path, encoding='utf-8-sig').read().lower()
    base = re.split(r' \(|/', p['name'])[0].strip().lower()
    toks = [base] + [x.strip().lower() for x in re.findall(r'\(([^)]*)\)', p['name'])]
    return any(tk and tk in t for tk in toks)

def app_sources(p):
    ids = []
    for fn, sec in p['refs']:
        if fn in rec_src and rec_src[fn] not in ids:
            ids.append(rec_src[fn])
    for key, *_ in APKS:
        if key == p['key']:
            ids.append(apk_src[key])
    for h in p['hints']:
        for u in sorted([u for u in url_src if h.lower() in u.lower()], key=len)[:2]:
            if url_src[u] not in ids:
                ids.append(url_src[u])
    return ids

def official_url(p):
    for h in p['hints']:
        if 'play.google.com' in h or 'flathub' in h:
            continue
        c = sorted([u for u in url_src if h.lower() in u.lower()], key=len)
        if c:
            return c[0]
    return UNK

app_rows = []
for p in C.PRODUCTS:
    i = pid[p['key']]
    refs_txt = []
    for fn, sec in p['refs']:
        ok = verify_ref(p, fn)
        refs_txt.append('%s (%s)%s' % (fn, sec, '' if ok else ' [name not found verbatim in file - check]'))
        if not ok:
            WARN.append('ref check: %s not found verbatim in %s' % (p['name'], fn))
    srcs = app_sources(p)
    ourl = official_url(p)
    base_note = ('Pre-Phase-1 import (research of 2026-11-18, before Phase 1 authorisation); not verified under Research_Standards. Facts copied from: %s. '
                 'Section labels are topic pointers into the stored report. ' % '; '.join(refs_txt))
    if p['seed']:
        s = seed_rows[p['seed']]
        row = {k: '' for k in APPH}
        row.update(app_id=i, name=s['name'], developer=p['developer'], current_version=p['version'], official_url=ourl, licence=p['licence'],
                   pricing=p['pricing'], maintenance_status=p['maint'], audit_status=AUDIT, source_ids='; '.join(srcs),
                   notes='UPDATE of seed row %s: only developer, current_version, official_url, licence, pricing, maintenance_status are proposed (UNKNOWN = our research did not establish it); '
                         'blank fields = keep the live value. audit_status set to "%s". %s%s' % (i, AUDIT, base_note, p['notes']))
    else:
        team = {'AND': 'TBD (proposed A)', 'DSK': 'TBD (proposed B)', 'BRW': 'TBD (proposed C)', 'ADJ': 'TBD'}[p['prefix']]
        row = dict(app_id=i, name=p['name'], developer=p['developer'], platform=p['platform'], category=p['category'], team=team, audit_tier='TBD',
                   discovery_status=IMPORTED, audit_status=AUDIT, current_version=p['version'], version_date=UNK, official_url=ourl, licence=p['licence'],
                   pricing=p['pricing'], maintenance_status=p['maint'],
                   relevance_note='Named in our feature baseline as having one or more features (see FEATURE_REGISTRY_import.csv source_app_ids)',
                   source_ids='; '.join(srcs), added_date=DATE,
                   notes=('ADJ prefix chosen by judgement: adjacent tool, service or library-like product rather than a download manager or browser. ' if p['prefix'] == 'ADJ' else '')
                         + base_note + p['notes'])
    app_rows.append(row)
wcsv('PROJECT_CONTROL/APPLICATION_REGISTRY_import.csv', APPH, app_rows)

# ------------------------------------------------------------------ technologies (step 3)
TECH = hdr('PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv')
tid = {}
tech_rows = []
techd = {}
for n, t in enumerate(C.TECHS, 1):
    tid[t['key']] = 'TEC-%03d' % n
    techd[t['key']] = t
for t in C.TECHS:
    srcs = []
    for fn, sec in t['refs']:
        if fn in rec_src and rec_src[fn] not in srcs:
            srcs.append(rec_src[fn])
    apkkeys = set(re.findall(r'@([a-z0-9_]+)', ' '.join(t['used_by'])))
    used = [resolve_app(x) for x in t['used_by']]
    for k, *_ in APKS:
        if pid[k] in ' '.join(used) and '(APK)' in ' '.join(u for u in used if pid[k] in u):
            if apk_src[k] not in srcs:
                srcs.append(apk_src[k])
    ourl = UNK
    for h in t['hints']:
        c = sorted([u for u in url_src if h.lower() in u.lower()], key=len)
        if c:
            ourl = c[0]
            if url_src[c[0]] not in srcs:
                srcs.append(url_src[c[0]])
            break
    lic_known = not t['licence'].startswith('UNKNOWN') and t['licence'] != UNK
    row = dict(tech_id=tid[t['key']], name=t['name'], type=t['type'], maintainer_or_standards_body=t['maintainer'], category=t['category'], team='TBD',
               licence=t['licence'], commercial_use_permissions=UNK, redistribution_conditions=UNK, modification_rights=UNK, attribution_requirements=UNK,
               copyleft_obligations=t['copyleft'], business_model_compatibility=t['bmc'], maintenance_status=t['maint'],
               security_status='UNKNOWN (no maintainer-published status recorded in our research; D-063)', current_version=t['version'], version_date=UNK,
               official_url=ourl, used_by_app_ids='; '.join(used), audit_tier='TBD', discovery_status=IMPORTED, audit_status=AUDIT,
               source_ids='; '.join(srcs), added_date=DATE,
               notes=('Licence fact as recorded in board_B_review.md section 5 (read from the licence file on 2026-11-18); commercial-use, redistribution, modification and attribution facts not extracted - UNKNOWN until read under §13. ' if 'Board B' in t['licence'] else
                      'Licence not verified in our research. ' if not lic_known else 'Licence as stated in our research; not Board-verified. ')
                     + ('APK findings (static reading, nothing executed) give used_by versions. ' if '(APK)' in ' '.join(used) else '')
                     + 'Pre-Phase-1 import; not verified under Research_Standards. ' + t['notes'])
    tech_rows.append(row)
wcsv('PROJECT_CONTROL/TECHNOLOGY_REGISTRY_import.csv', TECH, tech_rows)

# ------------------------------------------------------------------ name map
fi_names = collections.Counter()
for r in master:
    for n in r['found_in'].split(';'):
        fi_names[n.strip()] += 1
unmapped = [n for n in fi_names if n not in C.NAMEMAP]
assert not unmapped, unmapped
map_rows = []
def target_of(n):
    kind, tgt = C.NAMEMAP[n]
    if kind == 'P':
        return pid[tgt]
    if kind == 'T':
        return tid[tgt]
    return 'none'
for n in sorted(fi_names, key=str.lower):
    kind, tgt = C.NAMEMAP[n]
    if kind == 'P':
        p = prod[tgt]
        k = 'application (seed %s)' % p['seed'] if p['seed'] else 'application (new %s)' % p['prefix']
        if tgt in ('aria2', 'ytdlp', 'rclone'):
            k += '; also technology %s' % tid[tgt]
        reason = 'Normalised to "%s" [%s]. Used in %d baseline rows.' % (p['name'], p['platform'], fi_names[n])
        if n in ('DAP', 'Gopeed', 'AB DM', 'AB Download Manager', 'Chrome', 'Brave', 'Tor Browser', 'Xunlei', 'FDM'):
            reason += ' Platform not stated in the raw name; mapping is a judgement call (see the application row notes).'
        if re.search(r'\(APK\)|14\.0\.38|20\.0|6\.36\.0|8\.05|1\.8\.3', n):
            reason += ' Versioned/APK name: evidence is the static APK reading.'
        if re.search(r'man page|manual|docs', n):
            reason += ' The raw name cites the product through its documentation; that document is in the source registry.'
    elif kind == 'T':
        k = 'technology'
        reason = 'Library, engine, protocol, platform component or service API, not an application: registered as %s "%s". Used in %d baseline rows.' % (tid[tgt], techd[tgt]['name'], fi_names[n])
    elif kind == 'S':
        k = 'source document or standard'
        reason = 'Document or standard, not an application: registered in the source registry and linked per row (%s). Used in %d baseline rows.' % ('; '.join(doc_src[tgt]), fi_names[n])
    else:
        k = 'placeholder'
        reason = tgt[0].upper() + tgt[1:] + '. Used in %d baseline rows.' % fi_names[n]
    map_rows.append([n, target_of(n), k, reason])
for key, fname, pkg, ver, label, rep, delta, extra in APKS:
    map_rows.append([fname, pid[key], 'APK file name (application %s)' % ('seed ' + prod[key]['seed'] if prod[key]['seed'] else 'new'),
                     'Sponsor-supplied APK file (%s %s); static reading only; source %s.%s' % (pkg, ver, apk_src[key], ' Repackaged third-party copy.' if key == '1dm' else '')])
names_seen = [r[0] for r in map_rows]
assert len(names_seen) == len(set(names_seen))
wcsv('PROJECT_CONTROL/app_name_map.csv', ['raw_name', 'app_id_or_tech_id_or_none', 'kind', 'reason'], map_rows)

# ------------------------------------------------------------------ category -> domain (step 2)
CATMAP = [  # (category, subcategory or '*', domain, rule)
    ('A1 Download engine', '*', 'ENG', 'engine'),
    ('A2 Protocols and sources', '*', 'PRO', 'protocols'),
    ('A3 Network', '*', 'NET', 'network'),
    ('A4 Torrent/P2P', '*', 'PRO', 'torrent and P2P are protocol work'),
    ('A5 Cloud, hosters, debrid, remote control and sync', 'Cross-device', 'SYN', 'cross-device sync'),
    ('A5 Cloud, hosters, debrid, remote control and sync', 'Reconnect', 'NET', 'router reconnect is network work'),
    ('A5 Cloud, hosters, debrid, remote control and sync', '*', 'CLD', 'cloud, hosters, debrid, remote control'),
    ('A6 Queues and concurrency', '*', 'ENG', 'queues are engine work'),
    ('B1 Link capture and adding downloads', '*', 'BRW', 'link capture and browser integration'),
    ('B2 Built-in browser', '*', 'BRW', 'built-in browser'),
    ('B3 Media and stream download', '*', 'MED', 'media and streams'),
    ('B4 Site and content capture', 'Comics and e-books', 'DOC', 'documents and e-books'),
    ('B4 Site and content capture', 'Galleries and social', 'MED', 'media galleries'),
    ('B4 Site and content capture', 'Podcasts', 'MED', 'media'),
    ('B4 Site and content capture', '*', 'BRW', 'site capture is browser-side work'),
    ('B5 Post-download processing', 'Archive extraction', 'ARC', 'archive work'),
    ('B5 Post-download processing', 'File joining', 'ARC', 'split-archive joining'),
    ('B5 Post-download processing', 'Virus scan', 'MSC', 'malware scanning: security research DEFERRED'),
    ('B5 Post-download processing', 'Install', 'AOS', 'package install is platform integration'),
    ('B5 Post-download processing', 'Conversion', 'MED', 'media conversion'),
    ('B5 Post-download processing', 'Converter dialogs', 'MED', 'media conversion'),
    ('B5 Post-download processing', 'Player and viewer', 'MED', 'media playback'),
    ('B5 Post-download processing', 'Casting', 'MED', 'media casting'),
    ('B5 Post-download processing', 'Video+audio', 'MED', 'media'),
    ('B5 Post-download processing', 'ffmpeg', 'MED', 'media'),
    ('B5 Post-download processing', 'Media Library', 'MED', 'media'),
    ('B5 Post-download processing', 'Browser media', 'MED', 'media'),
    ('B5 Post-download processing', 'Tagging and library', 'MED', 'media tagging'),
    ('B5 Post-download processing', 'Thumbnails > Advanced', 'MED', 'media thumbnails'),
    ('B5 Post-download processing', '*', 'FIL', 'post-processing that is file work'),
    ('B6 Scheduling and automation', 'Extensions and plugins', 'PLG', 'plugins'),
    ('B6 Scheduling and automation', '*', 'AUT', 'scheduling and automation'),
    ('B7 Hoster/account and captcha features', 'Reconnect', 'NET', 'router reconnect'),
    ('B7 Hoster/account and captcha features', '*', 'CLD', 'hosters, debrid and accounts'),
    ('C1 Main interface and download list', '*', 'UIX', 'interface'),
    ('C2 Notifications, widgets, tiles, overlays and dialogs', '*', 'UIX', 'notifications and surfaces'),
    ('C3 Appearance and personalisation', '*', 'UIX', 'appearance'),
    ('C4 File management and storage', '*', 'FIL', 'files and storage'),
    ('C5 Settings and profiles', '*', 'CFG', 'settings, profiles, backup'),
    ('C6 Security and privacy', 'Virus scanning', 'MSC', 'malware scanning: security research DEFERRED (§25)'),
    ('C6 Security and privacy', '*', 'SEC/CFG', 'SEC only when the row matches one of the six §24 essential considerations; otherwise CFG with scope DEFERRED: security where the feature belongs to dedicated security research'),
    ('C7 Statistics, logs and diagnostics', 'Analytics', 'MSC', 'telemetry/analytics'),
    ('C7 Statistics, logs and diagnostics', '*', 'UIX', 'statistics, logs and error display'),
    ('C8 Platform integration and accessibility', '*', 'AOS', 'platform integration and accessibility'),
    ('C9 Monetisation and distribution', 'Distribution', 'MSC', 'distribution channels (in scope per §12; not payment)'),
    ('C9 Monetisation and distribution', 'Rating', 'MSC', 'store rating prompt (not payment)'),
    ('C9 Monetisation and distribution', '*', 'MSC', 'monetisation: scope OUT OF CURRENT SCOPE: payment (§25)'),
    ('NEW: Content detection and file identification', '*', 'FIL', 'content detection'),
    ('NEW: Research, education and open-data sources', '*', 'CLD', 'remote open-data sources'),
    ('NEW: Transfer modes and resumable upload', '*', 'ENG', 'transfer modes'),
    ('NEW: Enterprise and managed-device transfer', 'High-speed transfer protocols', 'PRO', 'protocols'),
    ('NEW: Enterprise and managed-device transfer', 'Managed devices', 'MSC', 'managed-device policy'),
    ('NEW: Enterprise and managed-device transfer', '*', 'ENG', 'managed transfer services'),
]
cats = set(r['category'] for r in master)
for c in cats:
    assert any(m[0] == c for m in CATMAP), c

ESS = [
    ('Secure credential storage', re.compile(r'password|credential|keystore|keychain|vault|saved login|stored token|token storage', re.I)),
    ('Safe network connections (TLS)', re.compile(r'\bTLS\b|\bSSL\b|certificate|cleartext|HTTPS[- ]only|HSTS', re.I)),
    ('Authentication compatibility', re.compile(r'authenticat|\bOAuth|\blogin\b|log-in|sign-in|\bNTLM\b|\bDigest\b|Basic auth|Kerberos|device flow|PIN flow|\b401\b', re.I)),
    ('Basic data protection', re.compile(r'\bpermission|app-private|private storage|encrypted storage|minimum permissions', re.I)),
    ('File integrity verification', re.compile(r'checksum|\bhash|\bMD5\b|SHA-?1\b|SHA-?256|SHA-?512|integrity|\bCRC', re.I)),
    ('Safe archive extraction', re.compile(r'zip slip|path traversal|zip bomb|archive bomb|extraction limit', re.I)),
]
DEFER_RX = re.compile(r'virus|malware|phishing|malicious|sandbox|secure delet|app lock|panic|antivirus|VirusTotal|reputation|Mark-of-the-Web|mark of the web', re.I)

def essentials(r):
    t = ' '.join([r['subcategory'], r['feature_en'], r['description_en']])
    out = [n for n, rx in ESS if rx.search(t)]
    if r['subcategory'] in ('Permissions', 'Website permissions') and 'Basic data protection' not in out and r['category'].startswith(('C6', 'C8')):
        out.append('Basic data protection')
    return out

def domain(r):
    c, s = r['category'], r['subcategory']
    for mc, ms, d, rule in CATMAP:
        if mc == c and (ms == s or ms == '*'):
            if d == 'SEC/CFG':
                return ('SEC' if essentials(r) and not DEFER_RX.search(r['feature_en'] + ' ' + r['subcategory']) else 'CFG'), rule
            return d, rule
    raise KeyError(c)

PAY_EXEMPT = {'Distribution', 'Rating'}

# ------------------------------------------------------------------ APK cross references
deltas = {}
for fn, pre in [('adm_apk_delta.csv', 'ADM'), ('onedm_apk_delta.csv', 'ODM'), ('fdm_apk_delta.csv', 'FDM'), ('turbodm_apk_delta.csv', 'TDM'), ('torrent_apps_delta.csv', 'FLDTTL')]:
    for d in rcsv(os.path.join(RES, fn)):
        deltas[d['id']] = dict(d, _file=fn)
rev = collections.defaultdict(list)  # baseline id -> apk ids (MATCH)
for fn, col in [('adm_merge_map.csv', 'adm_id'), ('onedm_merge_map.csv', 'odm_id'), ('fdm_merge_map.csv', 'fdm_id'), ('turbodm_merge_map.csv', 'tdm_id'), ('torrent_apps_merge_map.csv', 'app_id')]:
    for m in rcsv(os.path.join(RES, fn)):
        if m['decision'] == 'MATCH' or m['decision'].startswith('DUP'):
            for b in re.split(r'[;,\s]+', m['baseline_ids']):
                if b:
                    rev[b].append(m[col])
APK_PREFIX = {'ADM': 'adm', 'ODM': '1dm', 'FDM': 'fdm_and', 'TDM': 'tdm', 'FLD': 'flud', 'TTL': 'ttorrent'}
APK_NAMES = {'ADM 14.0.38': 'adm', '1DM+ 20.0': '1dm', '1DM+ 20.0 (APK)': '1dm', 'FDM Android 6.36.0': 'fdm_and', 'FDM Android 6.36.0 (APK)': 'fdm_and',
             'Turbo Download Manager 8.05': 'tdm', 'Turbo Download Manager 8.05 (APK)': 'tdm', 'Flud 1.8.3.1': 'flud', 'Flud 1.8.3.1 (APK)': 'flud',
             'tTorrent Lite 1.8.3': 'ttorrent', 'tTorrent Lite 1.8.3 (APK)': 'ttorrent'}
APK_VER = {k: v for k, _, _, v, *_ in APKS}
REVIEWED = {'1dm': 'The 1DM+ merge map was reviewed row by row (165 of 691 matches, 24%, were wrong or partial before review and were corrected).',
            'adm': 'ADM matches come from the ADM merge map (not part of the 1DM+ row-by-row review).',
            'fdm_and': 'FDM merge map was reviewed in the four-app merge review (09:25; 17 of 288 decisions changed); about 4% of the four apps\' decisions were wrong before review, so residual errors are possible.',
            'tdm': 'Turbo DM merge map was reviewed in the four-app merge review (09:25; 12 of 241 decisions changed); about 4% of the four apps\' decisions were wrong before review, so residual errors are possible.',
            'flud': 'Flud/tTorrent merge map was reviewed in the four-app merge review (09:25; 6 of 274 decisions changed); about 4% of the four apps\' decisions were wrong before review, so residual errors are possible.',
            'ttorrent': 'Flud/tTorrent merge map was reviewed in the four-app merge review (09:25; 6 of 274 decisions changed); about 4% of the four apps\' decisions were wrong before review, so residual errors are possible.'}

def apk_ids_for(r, key):
    ids = []
    pre = re.match(r'([A-Z]+)-', r['id']).group(1)
    if APK_PREFIX.get(pre) == key:
        ids.append(r['id'])
    for i in rev.get(r['id'], []):
        if APK_PREFIX.get(i.split('-')[0]) == key and i not in ids:
            ids.append(i)
    if key == 'adm':
        for i in re.findall(r'ADM-\d{4}', r['adm_evidence']):
            if i not in ids:
                ids.append(i)
    return ids

def part_file(rid):
    pre = rid.split('-')[0]
    return {'A': 'baseline_A.csv', 'B': 'baseline_B.csv', 'C': 'baseline_C.csv', 'X': 'baseline_additions.csv', 'R': 'requirements_additions.csv',
            'ODM': 'onedm_apk_delta.csv', 'ADM': 'adm_apk_delta.csv', 'FDM': 'fdm_apk_delta.csv', 'TDM': 'turbodm_apk_delta.csv',
            'FLD': 'torrent_apps_delta.csv', 'TTL': 'torrent_apps_delta.csv'}[pre]

# manifest ids for stored files are assigned after traceability; keep a placeholder map
manifest_id = {}

# ------------------------------------------------------------------ features + evidence (steps 2 and 5)
FEATH = hdr('PROJECT_CONTROL/FEATURE_REGISTRY.csv')
TRH = hdr('04_MASTER_FEATURE_DATABASE/Feature_Traceability.csv')
dom_count = collections.Counter()
fid = {}
_fp = {x['our_id']: x['feature_id'] for x in rcsv(FPRIO) if re.fullmatch(r'F-[A-Z]{3}-\d{4}', x['feature_id'])}
_old_extra = rcsv(os.path.join(OLD, 'PROJECT_CONTROL/FEATURE_REGISTRY_import_extra.csv'))
_old_fid = {x['our_id']: x['feature_id'] for x in _old_extra}
_maxn = collections.Counter()
for v in list(_fp.values()) + list(_old_fid.values()):
    _d, _num = v.rsplit('-', 1)
    _maxn[_d[2:]] = max(_maxn[_d[2:]], int(_num))
FID_STATS = collections.defaultdict(list)
for r in master:
    d, _ = domain(r)
    dom_count[d] += 1
    if r['id'] in _fp:
        fid[r['id']] = _fp[r['id']]
        if _old_fid.get(r['id']) == _fp[r['id']]:
            FID_STATS['reused_same_our_id'].append(r['id'])
        else:
            FID_STATS['reused_from_Feature_Prioritization_carried_from_retired_row'].append(r['id'])
        if fid[r['id']].split('-')[1] != d:
            FID_STATS['prefix_differs_from_computed_domain'].append('%s %s (computed %s)' % (r['id'], fid[r['id']], d))
    else:
        assert r['id'] not in _old_fid
        _maxn[d] += 1
        fid[r['id']] = 'F-%s-%04d' % (d, _maxn[d])
        FID_STATS['new'].append(r['id'])
assert len(set(fid.values())) == len(fid)
RETIRED = {o: f for o, f in _old_fid.items() if o not in mid}

ev_rows = []
feat_rows = []
extra_rows = []
evn = [0]
def new_ev():
    evn[0] += 1
    return 'TMPEV-%06d' % evn[0]

STATUS_NOTE = {'confirmed': 'Our status: confirmed ("confirmed" = read from a document, source code or an APK; nothing was run or tested).',
               'likely': 'Our status: likely (third-party or indirect source, or inferred from code strings).',
               'unverified': 'Our status: unverified (recollection, weak source or hypothesis).'}

def cls_text(letter, status, why):
    if status == 'likely':
        letter = 'E'
    elif status == 'unverified':
        letter = 'F'
    return '%s (proposed%s)' % (letter, '; ' + why if why else '')

def short_platform(p):
    return p['platform'].split(' (')[0].split(' —')[0]

unmapped_rows = []
for r in master:
    f = fid[r['id']]
    d, rule = domain(r)
    names = [n.strip() for n in r['found_in'].split(';') if n.strip()]
    ents = []  # (kind, target, rawname)
    for n in names:
        kind, tgt = C.NAMEMAP[n]
        ents.append((kind, tgt, n))
    apps = []
    for kind, tgt, n in ents:
        if kind == 'P' and pid[tgt] not in apps:
            apps.append(pid[tgt])
    techs_in = []
    for kind, tgt, n in ents:
        if kind == 'T' and tid[tgt] not in techs_in:
            techs_in.append(tid[tgt])
    if not apps and not techs_in:
        unmapped_rows.append(r['id'])
    # APK-evidenced apps
    apk_keys = []
    for kind, tgt, n in ents:
        if n in APK_NAMES and APK_NAMES[n] not in apk_keys:
            apk_keys.append(APK_NAMES[n])
    if r['adm_evidence'].strip() and 'adm' not in apk_keys:
        apk_keys.append('adm')
    status = r['status']
    recs = []
    for key in apk_keys:
        ids = apk_ids_for(r, key)
        refs = []
        dst = []
        for i in ids[:6]:
            dd = deltas.get(i)
            if dd:
                refs.append('%s %s: %s' % (dd['_file'], i, (dd['notes'] or dd['description_en'])[:220]))
                dst.append(dd['status'])
        if len(ids) > 6:
            refs.append('... and %d more ids (%s)' % (len(ids) - 6, ', '.join(ids[6:])))
        if not refs:
            refs.append('APK named in found_in; no delta id linked by our merge maps (see %s)' % [a[5] for a in APKS if a[0] == key][0])
        apk_status = status
        if dst and all(x != 'confirmed' for x in dst):
            apk_status = 'likely' if any(x == 'likely' for x in dst) else apk_status
        conf = {'confirmed': 'High', 'likely': 'Medium', 'unverified': 'Low'}[apk_status]
        matched = r['id'].split('-')[0] not in APK_PREFIX or APK_PREFIX[r['id'].split('-')[0]] != key
        recs.append(dict(app_id=pid[key], application_name=prod[key]['name'], application_version=APK_VER[key], platform_os='Android',
                         evidence_class=cls_text('D', apk_status, 'static APK reading; how static APK inspection is classed is for the sponsor/Board to define'),
                         source_id=apk_src[key], source_url='', source_type='Application package (static reading)',
                         doc_section_or_screenshot_ref='; '.join(refs) + ' [stored: RESEARCH_RECORDS/%s, manifest %%MAN:%s%%]' % ([a[6] for a in APKS if a[0] == key][0], [a[6] for a in APKS if a[0] == key][0]),
                         confidence=conf,
                         notes_and_limitations=STATUS_NOTE[apk_status] + ' Static reading of a sponsor-supplied APK; nothing was executed or tested.'
                         + (' This 1DM+ copy was repackaged by a third party.' if key == '1dm' else '')
                         + (' Linked to this feature row by our merge map. ' + REVIEWED[key] if matched else '')))
    # URLs in the row
    urls = []
    for u in URLRX.findall(r['notes'] + ' ' + r['description_en']):
        u = clean_url(u)
        if u in url_src and u not in urls:
            urls.append(u)
    nonapk_apps = [a for a in apps if not any(pid[k] == a for k in apk_keys)]
    for u in urls:
        st, tier, letter, pub = classify_url(u)
        h = host(u)
        owner_apps = [pid[p['key']] for p in C.PRODUCTS if any(hh.lower() in u.lower() for hh in p['hints']) and pid[p['key']] in apps]
        tgt_apps = owner_apps or nonapk_apps or apps
        tgt_label = '; '.join(tgt_apps + techs_in) if (tgt_apps or techs_in) else 'none (document or standard)'
        conf = 'High' if (status == 'confirmed' and letter == 'C') else ('Medium' if status in ('confirmed', 'likely') else 'Low')
        recs.append(dict(app_id=tgt_label, application_name='; '.join(idprod[a]['name'] for a in tgt_apps) or ('; '.join(techd[k]['name'] for k in techd if tid[k] in techs_in) or 'n/a'),
                         application_version=UNK, platform_os='; '.join(sorted(set(short_platform(idprod[a]) for a in tgt_apps))) or 'n/a',
                         evidence_class=cls_text(letter, status, ''), source_id=url_src[u], source_url=u, source_type=st,
                         doc_section_or_screenshot_ref='URL cited in our row %s (notes/description) [row in RESEARCH_RECORDS/%s, manifest %%MAN:%s%%]' % (r['id'], part_file(r['id']), part_file(r['id'])),
                         confidence=conf,
                         notes_and_limitations=STATUS_NOTE[status] + ' Page read by the pre-Phase-1 research (often through an automated summariser), not re-read for this import.'
                         + ('' if owner_apps or len(tgt_apps) <= 1 else ' Which of the listed applications this URL supports is not recorded per app.')))
    # documents named in found_in
    for kind, tgt, n in ents:
        if kind == 'S':
            us = doc_row_urls.get((r['id'], tgt), [])
            if us:
                continue  # already an evidence record from the row URL
            sid = doc_named[tgt]
            recs.append(dict(app_id='none (document or standard)', application_name='n/a', application_version=UNK, platform_os='n/a',
                             evidence_class=cls_text('A', status, 'official documentation or standard named in found_in; URL not recorded'), source_id=sid, source_url='',
                             source_type='Documentation or specification', doc_section_or_screenshot_ref='found_in names "%s" [row %s in RESEARCH_RECORDS/%s, manifest %%MAN:%s%%]' % (n, r['id'], part_file(r['id']), part_file(r['id'])),
                             confidence='Low',
                             notes_and_limitations=STATUS_NOTE[status] + ' The document URL was not recorded in our row.'))
    # report-level record for the remaining entities
    rest_apps = [a for a in nonapk_apps if not any(a in rr['app_id'].split('; ') for rr in recs)]
    rest_techs = [t for t in techs_in if not any(t in rr['app_id'].split('; ') for rr in recs)]
    placeholders = [n for kind, tgt, n in ents if kind == 'N']
    if rest_apps or rest_techs or not recs:
        reps = []
        for a in rest_apps:
            p = idprod[a]
            reps += ['%s (%s)' % (fn, sec) for fn, sec in p['refs']]
        reps = list(dict.fromkeys(reps))
        pf = part_file(r['id'])
        label = '; '.join(rest_apps + rest_techs) or 'none'
        recs.append(dict(app_id=label, application_name='; '.join([idprod[a]['name'] for a in rest_apps] + [techd[k]['name'] for k in techd if tid[k] in rest_techs]) or 'n/a',
                         application_version=UNK, platform_os='; '.join(sorted(set(short_platform(idprod[a]) for a in rest_apps))) or 'n/a',
                         evidence_class=cls_text('D', status, 'provisional: the per-row external source is not linked; underlying reports cite their URLs per product'),
                         source_id=rec_src[pf], source_url='', source_type='Pre-Phase-1 research record (consolidated baseline row)',
                         doc_section_or_screenshot_ref='RESEARCH_RECORDS/%s row %s (manifest %%MAN:%s%%)%s' % (pf, r['id'], pf, ('; underlying reports: ' + '; '.join(reps[:8])) if reps else ''),
                         confidence={'confirmed': 'Medium', 'likely': 'Low', 'unverified': 'Low'}[status],
                         notes_and_limitations=STATUS_NOTE[status] + ' No per-row source URL in our baseline; evidence is the consolidated report row.'
                         + (' found_in also names: %s (placeholder, no product).' % '; '.join(placeholders) if placeholders else '')))
    evids = []
    for rr in recs:
        e = new_ev()
        evids.append(e)
        row = {k: '' for k in TRH}
        row.update(rr)
        row.update(evidence_id=e, feature_id=f, exact_feature_description=r['description_en'] or r['feature_en'], access_date=DATE,
                   verification_status='Pre-Phase-1 import — not independently verified', verified_by='')
        ev_rows.append(row)
    classes = list(dict.fromkeys(rr['evidence_class'].split(' (')[0] for rr in recs))
    scope = 'IMPORTED — PENDING REVIEW'
    ess = essentials(r)
    if r['category'].startswith('C9') and r['subcategory'] not in PAY_EXEMPT:
        scope += '; OUT OF CURRENT SCOPE: payment'
    elif DEFER_RX.search(r['feature_en'] + ' ' + r['subcategory']) or (d == 'MSC' and 'DEFERRED' in rule):
        scope += '; DEFERRED: security'
    elif r['category'].startswith('C6') and d != 'SEC':
        scope += '; DEFERRED: security (proposed — reviewer to confirm whether this privacy/security feature belongs to the deferred area)'
    sec = ('Essential safety consideration (§24): %s. Not investigated beyond our feature row.' % '; '.join(ess)) if ess else NI
    dups = re.findall(r'merged duplicates? ((?:[A-Z]+-\d{4}[;, ]*(?:and )?)+)', r['notes'])
    dupids = []
    for g in dups:
        dupids += re.findall(r'[A-Z]+-\d{4}', g)
    dup_txt = '; '.join(('%s' % fid[x]) if x in fid else '%s (our id, merged into this row; no separate row)' % x for x in dict.fromkeys(dupids))
    rel = []
    m = re.search(r'split from umbrella row ([A-Z0-9;\-]+)', r['origin'])
    if m:
        rel = [fid[x] for x in m.group(1).split(';') if x in fid]
    platforms = sorted(set(short_platform(idprod[a]) for a in apps))
    feat = {k: '' for k in FEATH}
    feat.update(feature_id=f, standardized_feature_name=r['feature_en'], detailed_description=r['description_en'], functional_category=r['category'],
                subcategory=r['subcategory'], source_app_ids='; '.join(apps + techs_in), source_platform='; '.join(platforms) if platforms else 'n/a (no application named)',
                evidence_ids='; '.join(evids),
                verification_status='Pre-Phase-1 import — not verified under Research_Standards (our status: %s)' % status,
                evidence_class='; '.join(c + ' (proposed)' for c in classes), android_feasibility=r['android_feasibility'], implementation_class='',
                technical_dependencies=NI, legal_restrictions=NI, channel_restrictions=NI, scope_status=scope, security_implications=sec,
                performance_implications=NI, development_complexity=NI, priority='', implementation_considerations='', acceptance_criteria=NI,
                testing_requirements=NI, related_feature_ids='; '.join(rel), duplicate_or_overlap_feature_ids=dup_txt, date_added=DATE, last_updated=DATE)
    feat_rows.append(feat)
    imp_note = []
    if any(n in ('DAP', 'Gopeed', 'AB DM', 'AB Download Manager', 'Chrome', 'Brave') for n in names):
        imp_note.append('platform of a cross-platform product name not recorded; mapped by judgement (see app_name_map.csv)')
    if placeholders:
        imp_note.append('found_in placeholders: ' + '; '.join(placeholders))
    if r['id'] in FID_STATS['reused_from_Feature_Prioritization_carried_from_retired_row']:
        _ret = [o for o, fv in RETIRED.items() if fv == f]
        imp_note.append('feature_id %s taken from 08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv; it was the previous import ID of retired row %s, merged into this row at the 10:39 rebuild' % (f, '; '.join(_ret) or 'UNKNOWN'))
    if f.split('-')[1] != d:
        imp_note.append('feature_id prefix %s differs from the domain this import would compute (%s); kept for ID stability with Phase 8' % (f.split('-')[1], d))
    extra_rows.append([f, r['id'], r['description_ar'], r['tier'], status, r['origin'],
                       r['notes'] + ((' | [import: ' + '; '.join(imp_note) + ']') if imp_note else '') + ((' | adm_evidence: ' + r['adm_evidence']) if r['adm_evidence'] else '')])

assert len(feat_rows) == 2727

# ------------------------------------------------------------------ evidence manifest (stored files)
MANH = hdr('PROJECT_CONTROL/EVIDENCE_STORE/Evidence_Manifest.csv')
man_rows = []
for s, dd in store:
    e = new_ev()
    fn = os.path.basename(dd)
    manifest_id[fn] = e
    appt = ''
    for key, fname, pkg, ver, label, rep, delta, extra in APKS:
        if fn in (rep, delta) or fn.startswith({'adm': 'adm_', '1dm': 'onedm_', 'fdm_and': 'fdm_', 'tdm': 'turbodm_', 'flud': 'torrent_apps', 'ttorrent': 'torrent_apps'}[key]):
            appt = (appt + '; ' if appt else '') + pid[key]
    if fn == 'team1_adm_android.md':
        appt = pid['adm']
    man_rows.append(dict(evidence_id=e, source_id=rec_src[fn], app_or_tech_id=appt,
                         evidence_type='Pre-Phase-1 research record (internal report or dataset, 2026-11-18)', stored_file=dd, sha256_of_stored_file=sha(os.path.join(PKG, dd)),
                         sha256_of_full_fetched_text='n/a (internal file, not fetched from the web)', url_or_identifier=s.replace('/home/claude/', 'original path: /home/claude/'),
                         access_datetime=DATE, archive_snapshot_url='NONE', commit_hash_or_version='n/a', location_in_source='whole file',
                         copies_held='BEYOND_ADM/IMPORT_PRE_PHASE1/ (single copy in the project folder)',
                         copyright_handling='Internal work product; contains paraphrased findings and short excerpts of third-party pages and APK strings, with their URLs or resource names',
                         captured_by=ACC, last_hash_check=DATE,
                         notes='Pre-Phase-1 material; to be reviewed, never treated as verified or approved.'
                               + (' Original version of the build plan (still contains payment and security sections removed at the client\'s request).' if fn == 'build_plan.md' else '')
                               + (' Build plan with payment, business-model and security-review sections removed (copied from out/build_plan.md).' if fn == 'build_plan_no_payment_security.md' else '')))
# ---- stable evidence ids: reuse by natural key (manifest: stored_file; traceability: feature_id+source_id+app_id)
_old_man = rcsv(os.path.join(OLD, 'PROJECT_CONTROL/EVIDENCE_STORE/Evidence_Manifest_import.csv'))
_old_tr = rcsv(os.path.join(OLD, '04_MASTER_FEATURE_DATABASE/Feature_Traceability_import.csv'))
_evmax = [max(int(x['evidence_id'][3:]) for x in _old_man + _old_tr)]
EV_STATS = collections.Counter()
def _next_ev():
    _evmax[0] += 1
    return 'EV-%05d' % _evmax[0]
_om = {x['stored_file']: x for x in _old_man}
tmpmap = {}
for row in man_rows:
    o = _om.get(row['stored_file'])
    tmp = row['evidence_id']
    if o:
        row['evidence_id'] = o['evidence_id']
        EV_STATS['manifest_reused_' + ('unchanged' if o['sha256_of_stored_file'] == row['sha256_of_stored_file'] else 'file_changed')] += 1
    else:
        row['evidence_id'] = _next_ev(); EV_STATS['manifest_new'] += 1
    tmpmap[tmp] = row['evidence_id']
for k in list(manifest_id):
    manifest_id[k] = tmpmap[manifest_id[k]]
for row in ev_rows:
    row['doc_section_or_screenshot_ref'] = re.sub(r'%MAN:([^%]+)%', lambda m: manifest_id[m.group(1)], row['doc_section_or_screenshot_ref'])
_ot = {(x['feature_id'], x['source_id'], x['app_id']): x for x in _old_tr}
_cmp_cols = [c for c in TRH if c != 'evidence_id']
for row in ev_rows:
    tmp = row['evidence_id']
    o = _ot.get((row['feature_id'], row['source_id'], row['app_id']))
    if o:
        row['evidence_id'] = o['evidence_id']
        EV_STATS['trace_reused_' + ('unchanged' if all(o[c] == row[c] for c in _cmp_cols) else 'content_changed')] += 1
    else:
        row['evidence_id'] = _next_ev(); EV_STATS['trace_new'] += 1
    tmpmap[tmp] = row['evidence_id']
for fe in feat_rows:
    fe['evidence_ids'] = '; '.join(tmpmap[x] for x in fe['evidence_ids'].split('; ') if x)
EV_STATS['trace_old_ids_retired'] = len(set(x['evidence_id'] for x in _old_tr) - set(r['evidence_id'] for r in ev_rows))
man_rows.sort(key=lambda x: x['evidence_id']); ev_rows.sort(key=lambda x: x['evidence_id'])
wcsv('PROJECT_CONTROL/EVIDENCE_STORE/Evidence_Manifest_import.csv', MANH, man_rows)
wcsv('04_MASTER_FEATURE_DATABASE/Feature_Traceability_import.csv', TRH, ev_rows)
wcsv('PROJECT_CONTROL/FEATURE_REGISTRY_import.csv', FEATH, feat_rows)
wcsv('PROJECT_CONTROL/FEATURE_REGISTRY_import_extra.csv', ['feature_id', 'our_id', 'description_ar', 'our_tier', 'our_status', 'our_origin', 'our_notes'], extra_rows)
wcsv('PROJECT_CONTROL/category_domain_map.csv', ['our_category', 'our_subcategory', 'target_domain', 'rule', 'rows'],
     [[c, s, dmn, rule, sum(1 for r in master if r['category'] == c and domain(r)[1] == rule and (s == '*' or r['subcategory'] == s))] for c, s, dmn, rule in CATMAP])

# ------------------------------------------------------------------ sources file
SRCH = hdr('PROJECT_CONTROL/SOURCE_REGISTRY.csv')
# app_ids for URL sources by hint
for p in C.PRODUCTS:
    for h in p['hints']:
        for u, sid in url_src.items():
            if h.lower() in u.lower():
                row = src_by_key['url:' + u]
                ids = [x for x in row['app_ids'].split('; ') if x]
                if pid[p['key']] not in ids:
                    ids.append(pid[p['key']])
                row['app_ids'] = '; '.join(ids)
for key, *_ in APKS:
    src_by_key['apk:' + key]['app_ids'] = pid[key]
SRC.sort(key=lambda x: x['source_id'])
wcsv('PROJECT_CONTROL/SOURCE_REGISTRY_import.csv', SRCH, SRC)

# ------------------------------------------------------------------ innovations (step 6)
inn = rcsv(os.path.join(RES, 'innovations.csv'))
INNH = ['our_id', 'name_en', 'name_ar', 'angle', 'problem_solved', 'existing_market_alternatives', 'what_is_missing_from_existing_solutions', 'technical_concept',
        'android_feasibility', 'required_infrastructure', 'security_and_privacy_implications', 'development_complexity', 'user_value', 'acceptance_criteria',
        'prior_art_search_status', 'our_phase', 'description_ar', 'import_status']
inn_rows = []
for x in inn:
    inn_rows.append(dict(our_id=x['id'], name_en=x['name_en'], name_ar=x['name_ar'], angle=x['angle'],
        problem_solved='NOT RECORDED as a separate field in our research (closest: user_value and technical_concept)',
        existing_market_alternatives=x['closest_existing'],
        what_is_missing_from_existing_solutions=x['novelty'], technical_concept=x['description_en'], android_feasibility=x['feasibility'],
        required_infrastructure=NI, security_and_privacy_implications=(x['risks'] + ' | Security research DEFERRED (§25): this field records our risk notes only.') if x['risks'] else 'NOT INVESTIGATED (security research DEFERRED, §25)',
        development_complexity='%s (our T-shirt estimate S/M/L/XL; no method recorded)' % x['effort'], user_value=x['user_value'], acceptance_criteria=NI,
        prior_art_search_status='THIN: our novelty check compared only the apps and reports examined on 2026-11-18 (no app was run or tested; no documented prior-art search). No idea may be called unprecedented (§9b).',
        our_phase='%s (phase of OUR build plan, not a target project phase)' % x['phase'], description_ar=x['description_ar'],
        import_status='Pre-Phase-1 import; innovation work is Phase 6 in the target project; not reviewed under Research_Standards'))
wcsv('06_INNOVATION/Innovation_Proposals_import.csv', INNH, inn_rows)

# ------------------------------------------------------------------ Universal Acquisition candidates (step 8)
PRTH = hdr('03_TECHNICAL_RESEARCH/Universal_Acquisition/Protocol_Transfer_Matrix.csv')
FMTH = hdr('03_TECHNICAL_RESEARCH/Universal_Acquisition/File_Format_Registry.csv')
fr_by_id = {fe['feature_id']: fe for fe in feat_rows}
PROTO_A4 = {'Peer discovery', 'Transport and connectivity', 'Trackers', 'Sources and metadata'}
prt_rows, fmt_rows = [], []
tech_by_id = {tr['tech_id']: tr for tr in tech_rows}
def tech_mentions(r):
    t = r['found_in'] + ' ' + r['description_en'] + ' ' + r['notes']
    out = []
    for tk in C.TECHS:
        nm = tk['name'].split(' (')[0]
        if len(nm) >= 4 and re.search(r'(?<![\w-])' + re.escape(nm) + r'(?![\w-])', t):
            out.append(tid[tk['key']])
    return list(dict.fromkeys(out))
for r in master:
    f = fid[r['id']]
    fe = fr_by_id[f]
    evs = fe['evidence_ids']
    srcids = sorted(set(e['source_id'] for e in ev_rows if e['feature_id'] == f))
    conf = {'confirmed': 'Medium', 'likely': 'Low', 'unverified': 'Low'}[r['status']]
    tm = tech_mentions(r)
    libs = '; '.join('%s %s' % (x, tech_by_id[x]['name']) for x in tm) or NI
    lics = '; '.join('%s: %s' % (x, tech_by_id[x]['licence']) for x in tm) or NI
    common = dict(evidence_class=fe['evidence_class'], source_ids='; '.join(srcids), access_date=DATE,
                  verification_status='Pre-Phase-1 import — candidate only; not verified', confidence=conf)
    if r['category'].startswith('A2') or (r['category'].startswith('A4') and r['subcategory'] in PROTO_A4) or r['subcategory'] == 'High-speed transfer protocols':
        row = {k: '' for k in PRTH}
        row.update(common)
        row.update(protocol_id='', protocol_or_method=r['feature_en'], specification=NI, android_native_support=NI,
                   implementation_options='Found in (our research): ' + r['found_in'], candidate_libraries=libs, library_licences=lics,
                   authentication_methods=NI, resume_support=NI, parallel_transfer_support=NI, performance_notes=NI, security_notes=NI,
                   limitations=r['description_en'], requires_external_service=NI,
                   notes='CANDIDATE: PRT- ID is assigned in Phase 2 when the matrix row is created (§20). From %s (our id %s, %s / %s). Feasibility (ours): %s. Our notes: %s'
                         % (f, r['id'], r['category'], r['subcategory'], r['android_feasibility'], r['notes'][:400]))
        prt_rows.append(row)
    if r['category'].startswith('NEW: Content detection'):
        row = {k: '' for k in FMTH}
        row.update(common)
        urls = [clean_url(u) for u in URLRX.findall(r['notes'] + ' ' + r['description_en'])]
        row.update(format_id='', format_name=r['feature_en'], family=r['subcategory'], extensions=NI, mime_types=NI, magic_bytes_signature=NI, signature_offset=NI,
                   container_or_base_format=NI, specification_source='; '.join(urls) if urls else ('Named in found_in: ' + r['found_in']),
                   identification_method=r['description_en'], common_mismatches=NI, android_handling_options=NI, candidate_libraries=libs, library_licences=lics,
                   preview_feasible=NI, conversion_targets=NI, security_notes=NI,
                   notes='CANDIDATE: FMT- ID is assigned in Phase 2 (§4, §20). From %s (our id %s). Feasibility (ours): %s. Our notes: %s' % (f, r['id'], r['android_feasibility'], r['notes'][:400]))
        fmt_rows.append(row)
wcsv('03_TECHNICAL_RESEARCH/Universal_Acquisition/Protocol_Transfer_Matrix_candidates_import.csv', PRTH, prt_rows)
wcsv('03_TECHNICAL_RESEARCH/Universal_Acquisition/File_Format_Registry_candidates_import.csv', FMTH, fmt_rows)

stats = dict(features=len(feat_rows), evidence=len(ev_rows), sources=len(SRC), url_sources=len(url_src), apps=len(app_rows),
             seed_updates=sum(1 for p in C.PRODUCTS if p['seed']), new_by_prefix=dict(collections.Counter(p['prefix'] for p in C.PRODUCTS if not p['seed'])),
             seed_by_prefix=dict(collections.Counter(p['prefix'] for p in C.PRODUCTS if p['seed'])),
             techs=len(tech_rows), names=len(map_rows), found_in_names=len(fi_names), innovations=len(inn_rows), prt=len(prt_rows), fmt=len(fmt_rows),
             manifest=len(man_rows), domains=dict(dom_count), unmapped_rows=unmapped_rows, ev_first=ev_rows[0]['evidence_id'], ev_last=ev_rows[-1]['evidence_id'],
             man_first=man_rows[0]['evidence_id'], man_last=man_rows[-1]['evidence_id'], src_first=SRC[0]['source_id'], src_last=SRC[-1]['source_id'],
             docsrc_named_only=len(doc_named),
             scope=dict(collections.Counter(fe['scope_status'] for fe in feat_rows)), sec_rows=sum(1 for fe in feat_rows if fe['security_implications'] != NI),
             warnings=WARN)
stats.update(fid_stats={k: (len(v), v if k != 'reused_same_our_id' else '') for k, v in FID_STATS.items()}, retired_fids=RETIRED, src_stats=dict(SRC_STATS), ev_stats=dict(EV_STATS))
json.dump(stats, open('/home/claude/merge_tools2/stats.json', 'w'), indent=1, ensure_ascii=False)
print(json.dumps(stats, indent=1, ensure_ascii=False))
