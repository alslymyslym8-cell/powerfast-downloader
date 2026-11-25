# -*- coding: utf-8 -*-
"""Applies align.py evidence to registry rows just before they are written (called from build_registries.out)."""
import align as A, evidence as EV
import json, csv, os, re
_T = os.path.dirname(os.path.abspath(__file__)) + '/'
P_ = 'Partially Supported'
# --- review D105 H-1: primary-source backing of :discovery rules ---
SIGSRC = json.load(open(_T + '_sig_sourcing.json'))['fmt']          # discovery format id -> set of rule source_check values
SIGROWS = {r['discovery_signature_id']: r for r in csv.DictReader(open(_T + '../DISCOVERY_SIGNATURE_SOURCING_D105.csv', encoding='utf-8'))}
_MD = json.load(open(_T + 'src_snapshots/mime-db.json')); _TK = json.load(open(_T + 'src_snapshots/tika.json'))
EXT_BACKED = set()
for _m, _v in _MD.items():
    EXT_BACKED.update(e.lower() for e in _v.get('extensions', []))
for _m, _v in _TK.items():
    EXT_BACKED.update(g[2:].lower() for g in _v['globs'] if g.startswith('*.') and '*' not in g[2:] and '[' not in g)
MIME_BACKED = {m.lower() for m in _MD} | {m.lower() for m in _TK} | {a.lower() for v in _TK.values() for a in v['aliases']}
FORCE_UNSUP = {'Raw YUV video': 'raw YUV has no header or signature; identification would rest on the extension alone, which no source maps to a single format (review D105 H-1)'}
def fmt_backing(d, exts):
    """returns (ok, how) for a :discovery format row"""
    m = d['detection_methods']; src = set(SIGSRC.get(d['id'], []))
    if 'SOURCED' in src:
        return True, 'at least one :discovery signature rule for %s verified against Tika/libmagic (DISCOVERY_SIGNATURE_SOURCING_D105.csv)' % d['id']
    if 'structural' in m or 'text-sniff' in m:
        return True, ':discovery %s detector (%s) tested in CI' % (d['id'], m.split('|')[0])
    if 'magic-bytes' in m:
        return False, ':discovery signature rule(s) for %s are %s against Tika/libmagic — no primary source; listed for the :discovery owner in DISCOVERY_SIGNATURE_SOURCING_D105.csv' % (d['id'], '/'.join(sorted(src)) or 'unchecked')
    bk = [e for e in exts if e.lower() in EXT_BACKED]
    if bk:
        return True, 'extension/MIME lookup only; extension(s) %s present in Tika globs or mime-db' % ' '.join(bk)
    return False, 'extension/MIME lookup only and the extension is in neither Tika nor mime-db — no primary source'
# --- review D105 H-2: only what the cited tests exercise ---
TESTED_SCHEMES = {'http', 'https', 'ftp', 'ftps', 'sftp', 'smb', 'dav', 'davs', 'webdav', 'magnet', 'ed2k', 'ipfs', 'ipns', 'rtmp', 'rtmps', 'rtsp', 'srt',
                  'data', 'blob', 'rist', 'mms', 'news', 'nntp', 'file', 'content', 'udp', 'udp-mpegts'}
TESTED_CODEC_ROWS = {'VCD-001', 'VCD-006', 'ACD-001', 'ACD-008', 'ACD-009', 'ACD-014'}   # avc1, vp9, mp4a.40.2, opus, vorbis, ac-3 in SelectionAndJournalTest.outputContainerFollowsCodecs
H2_DOWN = []   # (registry, id, name, was, now, reason) -> STATUS_RECONCILIATION
H1_DOWN = []
DM_LIST = [x['mime_type'] for x in A.rd('mime_types.csv')]
def te(cap, extra=''):
    return EV.test_evidence(cap) + (' | ' + extra if extra else '')
def up(r, col, val):
    if col in r and r[col] not in ('N/A',) and not str(r[col]).startswith('N/A'):
        r[col] = val
def apply(name, rows):
    n = 0
    if name == 'MASTER_FORMAT_REGISTRY.csv':
        for r in rows:
            d = A.fmt_for_exts(r['extensions'].split())
            if d and EV.green('r1a-discovery'):
                ok, how = fmt_backing(d, r['extensions'].split())
                if r['name'] in FORCE_UNSUP:
                    ok, how = False, FORCE_UNSUP[r['name']]
                if ok:
                    up(r, 'detection_support', P_)
                    if d['analysis_support'] in ('Partially Supported', 'Fully Supported'):
                        up(r, 'analysis_support', P_)
                    r['overall_status'] = P_
                    r['test_status'] = 'JVM tests passed in CI — %s; functional (real-file) tests not run' % d['test_status']
                    r['test_evidence'] = te('discovery', ':discovery format id %s (self-reported support_status %s, detection %s); %s' % (d['id'], d['support_status'], d['detection_support'], how))
                    r['evidence_class'] = 'detection: %s; ' % ('C (shipped rule bytes verified verbatim in Tika SRC-01001 / libmagic SRC-01076)' if 'verified against' in how else ('test evidence of own detector (C own code); format facts per columns' if 'detector' in how else 'C (extension in Tika/mime-db)')) + r['evidence_class']
                    if r['signature_source'].startswith('curated'):
                        r['notes'] = (r['notes'] + ' | ' if r['notes'] else '') + 'the curated file_signatures text in this row is F [K] and is NOT what backs the detection status (review D105 H-1)'
                else:
                    was = r['overall_status']
                    r['detection_support'] = 'Unsupported'; r['overall_status'] = 'Unsupported'
                    r['test_status'] = 'JVM test passes against a rule without a primary source — not accepted as evidence (review D105 H-1)'
                    r['test_evidence'] = te('discovery', ':discovery format id %s; %s' % (d['id'], how))
                    r['evidence_class'] = 'F (detection rule not traceable to a primary source)'
                    H1_DOWN.append(('MASTER_FORMAT_REGISTRY', r['format_id'], r['name'], was, 'Unsupported', how))
                n += 1
    elif name == 'MASTER_EXTENSION_REGISTRY.csv':
        for r in rows:
            e = r['extension'].lstrip('.').lower()
            if e in A.DEXT and EV.green('r1a-discovery'):
                d = A.DFMT.get(A.DEXT[e]); fok = fmt_backing(d, [e])[0] if d else False
                if e in EXT_BACKED and fok:
                    r['detection_support'] = P_; r['overall_status'] = P_; r['test_status'] = EV.test_status('discovery')
                    r['test_evidence'] = te('discovery', ':discovery extensions.csv default reading %s; extension present in Tika globs or mime-db. Basis: table presence in a source plus RegistryConsistencyTest (registry loads, every extension maps to a format) — not a per-extension test' % A.DEXT[e])
                else:
                    if r['overall_status'] != 'Unsupported':
                        H1_DOWN.append(('MASTER_EXTENSION_REGISTRY', r['extension_id'], r['extension'], r['overall_status'], 'Unsupported', 'mapping without primary source'))
                    r['detection_support'] = 'Unsupported'; r['overall_status'] = 'Unsupported'
                    r['test_status'] = 'not accepted as evidence (review D105 H-1)'
                    r['test_evidence'] = te('discovery', ':discovery extensions.csv maps .%s to %s, but %s' % (e, A.DEXT[e], 'the extension is in neither Tika nor mime-db' if e not in EXT_BACKED else 'the format\'s detection rule has no primary source'))
                    r['evidence_class'] = 'F (mapping not traceable to a primary source)'
                n += 1
    elif name == 'MASTER_MIME_TYPE_REGISTRY.csv':
        dm = set(DM_LIST)
        for r in rows:
            if r['mime_type'] in dm and EV.green('r1a-discovery'):
                if r['mime_type'].lower() in MIME_BACKED:
                    r['detection_support'] = P_; r['overall_status'] = P_
                    r['notes'] = (r['notes'] + ' | ' if r['notes'] else '') + 'detection evidence: :discovery mime_types.csv, RegistryConsistencyTest — %s; type present in Tika or mime-db' % EV.ci_ref('r1a-discovery')
                else:
                    r['notes'] = (r['notes'] + ' | ' if r['notes'] else '') + 'listed by :discovery but in neither Tika nor mime-db: not accepted as evidence (review D105 H-1)'
                n += 1
    elif name == 'MASTER_FILE_SIGNATURE_REGISTRY.csv':
        k = len(rows)
        for x in A.rd('signatures.csv'):
            k += 1
            sc = SIGROWS.get(x['id'], {}); ok = sc.get('source_check') == 'SOURCED' and EV.green('r1a-discovery')
            rows.append({'signature_id': 'SIG-%05d' % k, 'mime_type': '', 'format_ids': ':discovery ' + x['format_id'], 'rule_type': 'discovery clause (OFFSET:HEX, & = all)', 'offset': ';'.join(c.split(':')[0] for c in x['clauses'].split(' & ')), 'value': x['clauses'],
                         'priority': x['confidence'], 'description': x['note'], 'detection_support': P_ if ok else 'Unsupported', 'overall_status': P_ if ok else 'Unsupported',
                         'test_status': (EV.test_status('discovery') + ' (SignatureCoverageTest: rule matches synthesised bytes, refuses truncated input) — ' + EV.ci_ref('r1a-discovery')) if ok else 'SignatureCoverageTest passes, but the rule is %s against Tika/libmagic: a test of an unsourced rule is not evidence (review D105 H-1)' % sc.get('source_check', 'unchecked'),
                         'release': 'R1a', 'implementation_priority': 'P0',
                         'feature_db_ids': 'R-0082; R-0083', 'fr_ids': 'FR-305; FR-306',
                         'evidence_class': ('C (rule bytes found verbatim in %s)' % sc.get('matched_sources')) if ok else 'F (no primary source for all clauses; %s)' % sc.get('source_check', 'unchecked'),
                         'source_ids': 'SRC-01013; SRC-01001; SRC-01076' if ok else 'SRC-01013', 'licence_of_candidate_library': 'own code', 'last_verification_date': '2026-11-19', 'directive_ref': '§2.1',
                         'notes': ':discovery signature id %s; source check %s%s' % (x['id'], sc.get('source_check', 'unchecked'), '' if ok else ' — action for :discovery owner: ' + sc.get('action_for_discovery_owner', ''))})
            n += 1
    elif name == 'MASTER_PROTOCOL_REGISTRY.csv':
        for r in rows:
            did = A.PRT_MAP.get(r['protocol_id'])
            if did and did not in TESTED_SCHEMES:
                _d = A.DPRO.get(did, {})
                H2_DOWN.append(('MASTER_PROTOCOL_REGISTRY', r['protocol_id'], r['name'], ':discovery %s: detection %s, status %s (D-105 previously Detection Only on UrlResolverTest)' % (did, _d.get('detection_support', '—'), _d.get('support_status', '—')), r['overall_status'] if r['overall_status'] not in ('Detection Only', 'Analysis Only') else 'Unsupported',
                                'scheme %s is in :discovery protocols.csv but neither UrlResolverTest nor RegistryConsistencyTest exercises it' % did))
                r['detection_support'] = 'Unsupported' if r['detection_support'] != 'N/A' else 'N/A'
                if r['overall_status'] in ('Detection Only', 'Analysis Only'):
                    r['overall_status'] = 'Unsupported'
                r['test_status'] = 'Not tested (no test exercises scheme %s)' % did
                r['test_evidence'] = ':discovery protocols.csv self-reports detection %s for %s; self-report not evidenced by a test (review D105 H-2)' % (A.DPRO.get(did, {}).get('detection_support', '?'), did)
                did = None
            if did and did in A.DPRO and EV.green('r1a-discovery'):
                d = A.DPRO[did]
                up(r, 'detection_support', A.dstat(d['detection_support']))
                if r['download_support'] in ('Unsupported',):
                    r['overall_status'] = 'Analysis Only' if d['support_status'] == 'Analysis Only' else ('Detection Only' if r['detection_support'] == P_ else r['overall_status'])
                    if d['support_status'] == 'Requires Authorized Authentication':
                        r['overall_status'] = 'Requires Authorized Authentication'
                    if d['support_status'] == 'Requires External Dependency':
                        r['overall_status'] = 'Requires External Dependency'
                if 'test_evidence' in r and not r['test_evidence']:
                    r['test_evidence'] = te('discovery', 'UrlResolverTest scheme recognition; :discovery protocol id %s self-reports detection %s, download %s, status %s' % (did, d['detection_support'], d['download_support'], d['support_status']))
                    r['test_status'] = EV.test_status('discovery')
                if r['detection_support'] == P_:
                    r['evidence_class'] = 'detection: test evidence (own UrlResolverTest/RegistryConsistencyTest names scheme %s, %s); ' % (did, EV.ci_ref('r1a-discovery')) + r['evidence_class']
                n += 1
            if r['protocol_id'] in ('PRT-079', 'PRT-025', 'PRT-026') and EV.green('r1b-torrent'):
                up(r, 'analysis_support', P_)
                r['test_evidence'] = (r.get('test_evidence') or '') + ' || ' + te('torrent', 'TorrentLogicTest "parses v2 and hybrid links" (l.53; in main run 44467087826 the same cases run as MagnetLinkTest)' if r['protocol_id'] != 'PRT-025' else '')
                r['test_status'] = EV.test_status('torrent')
                if r['overall_status'] in ('Unsupported', 'Detection Only'):
                    r['overall_status'] = 'Analysis Only'
    elif name == 'MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv':
        for r in rows:
            nm = r['name']
            if nm in A.STREAMS_DOWNLOAD and EV.green('r1b-streams'):
                for c in ('detection_support', 'analysis_support', 'download_support', 'resume_support'):
                    up(r, c, P_)
                r['overall_status'] = P_; r['test_status'] = EV.test_status('streams_download'); r['test_evidence'] = te('streams_parsers') + ' || ' + te('streams_download') + ' || ' + te('discovery'); n += 1
            elif nm in A.STREAMS_DETECT and EV.green(EV.CAP[A.STREAMS_DETECT[nm][0]][0]):
                cap, cite, dcite = A.STREAMS_DETECT[nm]
                up(r, 'detection_support', P_); up(r, 'analysis_support', P_)
                if r['overall_status'] == 'Unsupported':
                    r['overall_status'] = 'Analysis Only'
                r['test_status'] = EV.test_status(cap); r['test_evidence'] = te(cap, cite) + ((' || ' + te('discovery', dcite[11:])) if dcite else ''); n += 1
            elif nm in A.STR_MAP and A.STR_MAP[nm] not in TESTED_SCHEMES:
                H2_DOWN.append(('MASTER_STREAMING_TECHNOLOGY_REGISTRY', r['streaming_id'], nm, ':discovery %s self-report (D-105 previously Detection Only on UrlResolverTest)' % A.STR_MAP[nm], 'Unsupported' if r['overall_status'] in ('Detection Only', 'Analysis Only') else r['overall_status'], 'scheme %s not exercised by any test' % A.STR_MAP[nm]))
                if r['overall_status'] in ('Detection Only', 'Analysis Only'):
                    r['overall_status'] = 'Unsupported'
                if r['detection_support'] == P_:
                    r['detection_support'] = 'Unsupported'
                r['test_status'] = 'Not tested (no test exercises scheme %s)' % A.STR_MAP[nm]
                r['test_evidence'] = ':discovery self-report only (id %s); not evidenced by a test (review D105 H-2)' % A.STR_MAP[nm]
            elif nm in A.STR_MAP and EV.green('r1a-discovery'):
                up(r, 'detection_support', P_)
                if r['overall_status'] == 'Unsupported':
                    r['overall_status'] = 'Detection Only'
                r['test_status'] = EV.test_status('discovery'); r['test_evidence'] = te('discovery', 'UrlResolverTest.realTimeAndOtherSchemes (scheme recognition only; :discovery id %s)' % A.STR_MAP[nm]); n += 1
    elif name == 'MASTER_MANIFEST_REGISTRY.csv':
        for r in rows:
            nm = r['name']
            if nm in ('M3U8 / HLS playlist', 'DASH MPD') and EV.green('r1b-streams'):
                up(r, 'detection_support', P_); up(r, 'analysis_support', P_); r['overall_status'] = P_
                r['test_status'] = EV.test_status('streams_parsers'); r['test_evidence'] = te('streams_parsers') + ' || ' + te('discovery', 'ManifestInspectionTest'); n += 1
            elif nm in ('Smooth Streaming client manifest', 'Adobe HDS manifest (F4M)'):
                up(r, 'detection_support', P_); up(r, 'analysis_support', P_); r['overall_status'] = 'Analysis Only'; r['test_status'] = EV.test_status('discovery'); r['test_evidence'] = te('discovery', 'ManifestInspectionTest.smoothStreaming / hdsF4m'); n += 1
            elif nm in ('Smooth Streaming server manifest', 'M3U playlist', 'PLS playlist', 'XSPF playlist', 'Advanced Stream Redirector', 'SMIL presentation', 'RealAudio metadata', 'QuickTime link (QTL)'):
                up(r, 'detection_support', P_); r['overall_status'] = 'Detection Only'; r['test_status'] = EV.test_status('discovery'); r['test_evidence'] = te('discovery', ':discovery manifests.csv Detection Only'); n += 1
            elif nm == 'BitTorrent metainfo' and EV.green('r1b-torrent'):
                up(r, 'detection_support', P_)
    elif name == 'MASTER_MEDIA_SEGMENT_REGISTRY.csv':
        for r in rows:
            t = A.SEG_TESTED.get(r['name'])
            if t:
                if r['name'].startswith('Sample-encrypted'):
                    up(r, 'detection_support', P_); r['overall_status'] = 'Protected / Not Downloadable'
                elif r['name'].startswith('LL-HLS'):
                    up(r, 'detection_support', P_); r['overall_status'] = 'Detection Only'
                else:
                    for c in ('detection_support', 'analysis_support', 'download_support', 'resume_support'):
                        up(r, c, P_)
                    if r['name'].startswith('Encrypted segment'):
                        up(r, 'processing_support', P_)
                    r['overall_status'] = P_
                r['test_status'] = EV.test_status('streams_download'); r.setdefault('notes', ''); r['notes'] = (r['notes'] + ' | ' if r['notes'] else '') + 'tests: ' + t + ' (' + EV.ci_ref('r1b-streams') + ')'; n += 1
    elif name == 'MASTER_BROWSER_RESOURCE_REGISTRY.csv':
        for r in rows:
            t = A.BROWSER_TESTED.get(r['name'])
            if t:
                br = 'r1a-discovery' if t.startswith(':discovery') else 'r1b-browser'
                if EV.green(br):
                    up(r, 'detection_support', P_)
                    if r['overall_status'] not in ('Protected / Not Downloadable',):
                        r['overall_status'] = P_
                    r['test_status'] = EV.test_status('browser_classifier' if br == 'r1b-browser' else 'discovery')
                    r['test_evidence'] = te('browser_classifier' if br == 'r1b-browser' else 'discovery', t); n += 1
    elif name == 'MASTER_ENCRYPTION_REGISTRY.csv':
        for r in rows:
            did = A.ENC_MAP.get(r['name'])
            if did and did in A.DENC:
                up(r, 'detection_support', A.dstat(A.DENC[did]['detection_support']))
                r['test_status'] = EV.test_status('discovery') + (' (registry-presence assertion only)' if did in ('cens', 'cbc1') else ''); n += 1
                if r['name'].startswith('AES-128') and EV.green('r1b-streams'):
                    up(r, 'processing_support', P_); r['overall_status'] = P_
                    r['test_status'] = EV.test_status('streams_download') + '; decryption referred to counsel (FR-149)'
                elif r['overall_status'] == 'Unsupported':
                    r['overall_status'] = 'Detection Only'
    elif name == 'MASTER_DRM_REGISTRY.csv':
        for r in rows:
            ids = [u.strip().lower() for u in r['system_id_uuid'].split(';')]
            hit = [A.DDRM[u] for u in ids if u in A.DDRM]
            if hit and EV.green('r1a-discovery'):
                up(r, 'detection_support', P_)
                r['test_status'] = EV.test_status('discovery')
                r['test_evidence'] = te('discovery', 'ProtectionTest; RegistryConsistencyTest.drmSystemIdsAreTheVerifiedDashIfValues; :discovery id %s ("%s")' % (hit[0]['id'], hit[0]['name'])) + (' || ' + te('browser_classifier') if 'Widevine' in r['name'] or 'PlayReady' in r['name'] or 'Clear Key (W3C' in r['name'] else '')
                n += 1
    elif name in ('MASTER_VIDEO_CODEC_REGISTRY.csv', 'MASTER_AUDIO_CODEC_REGISTRY.csv'):
        for r in rows:
            rid = r[list(r)[0]]
            if rid not in TESTED_CODEC_ROWS and r.get('codec_identifiers') and r['overall_status'] != 'N/A' and 'Bluetooth' not in r.get('notes', ''):
                if rid in ('VCD-002', 'VCD-003', 'VCD-004', 'VCD-005', 'VCD-009', 'VCD-022', 'VCD-023', 'ACD-002', 'ACD-003', 'ACD-004', 'ACD-005', 'ACD-006', 'ACD-007', 'ACD-010', 'ACD-011', 'ACD-015', 'ACD-016', 'ACD-018', 'ACD-019'):
                    H2_DOWN.append((name[:-4], rid, r['name'], 'Detection Only (D-105 v1, on SelectionAndJournalTest.outputContainerFollowsCodecs)', 'Unsupported', 'the test names only avc1, vp9, mp4a.40.2, ac-3, opus, vorbis; mp4a prefix does not distinguish AAC profiles; dtsh/dtsl and lhvC are not in the code prefix lists'))
                    r['test_status'] = 'Not tested (identifier not exercised by any test; review D105 H-2)'
            if rid in TESTED_CODEC_ROWS and EV.green('r1b-streams'):
                up(r, 'detection_support', P_); r['overall_status'] = 'Detection Only'
                TOKEN = {'VCD-001': 'avc1', 'VCD-006': 'vp9', 'ACD-001': 'mp4a.40.2', 'ACD-008': 'opus', 'ACD-009': 'vorbis', 'ACD-014': 'ac-3'}[rid]
                r['test_status'] = EV.test_status('streams_parsers')
                r['test_evidence'] = te('streams_parsers', 'SelectionAndJournalTest.outputContainerFollowsCodecs names the CODECS token "%s"; no other identifier listed in this row is tested%s' % (TOKEN, ' (avc3 is not)' if rid == 'VCD-001' else ''))
                r['known_limitations'] = (r.get('known_limitations') or '') + ' identification from CODECS strings only; only the token "%s" is exercised by a test' % TOKEN; n += 1
    elif name == 'MASTER_ADAPTER_REGISTRY.csv':
        for r in rows:
            nm = r['name']
            cap = None
            if nm.startswith('Discovery:') or nm.startswith('DRM / protection'):
                cap = 'discovery'
            elif nm.startswith('HLS/DASH segment'):
                cap = 'streams_download'
            elif nm.startswith('Browser media sniffer'):
                cap = 'browser_classifier'
            if cap and EV.green(EV.CAP[cap][0]):
                for c in ('detection_capability', 'analysis_capability', 'download_capability', 'resume_capability', 'processing_capability', 'validation_capability'):
                    if r[c] != 'N/A':
                        r[c] = P_
                r['overall_status'] = P_; r['test_status'] = EV.test_status(cap); r['test_coverage'] = te(cap); r['code_state'] = 'implemented on branch, JVM-tested in CI'; n += 1
            if nm.startswith('Torrent session engine') and EV.green('r1b-torrent'):
                r['detection_capability'] = P_; r['analysis_capability'] = P_; r['overall_status'] = 'Analysis Only'; r['test_status'] = EV.test_status('torrent'); r['test_coverage'] = te('torrent')
                r['code_state'] = 'logic + Compose UI on branch; libtorrent4j 2.1.0-38 chosen (S3 answer doc); no transfer test yet'; n += 1
    return n


# ---------------------------------------------------------------- post-processing (review D105 fixes, after the test columns exist)
EXCL_A = {'A-0428', 'A-0431', 'A-0439', 'B-0709'}          # Circumvention_Exclusions class (a), D-082 (2)
LEGAL_C = {'A-0429', 'A-0430', 'A-0432', 'A-0436', 'A-0438'}  # class (c), legal review
CLAIM = ('Partially Supported', 'Detection Only', 'Analysis Only')
def claimed(r):
    return any(str(r.get(c, '')) == P_ for c in ('detection_support', 'analysis_support', 'download_support', 'resume_support', 'processing_support', 'validation_support',
                                                'detection_capability', 'analysis_capability', 'download_capability', 'resume_capability', 'processing_capability', 'validation_capability')) \
        or r.get('overall_status') in CLAIM
UNCITED = {}
def post(name, rows):
    if name == 'MASTER_PROTOCOL_REGISTRY.csv':
        for r in rows:
            if r['protocol_id'] == 'PRT-062':
                r['implementation_priority'] = 'EXCLUDED (access-control circumvention) for A-0428, A-0431, A-0439, B-0709; Not scheduled — legal review required before scheduling for A-0429, A-0430, A-0432, A-0436, A-0438'
                r['release'] = 'Not scheduled'
                r['overall_status'] = 'Unsupported'
                r['notes'] = (r['notes'] + ' | ' if r['notes'] else '') + 'review D105 H-3: split in Implementation_Backlog_D105 into an EXCLUDED row (class (a), never product functionality, D-082 (2)) and a legal-review row (class (c)); no debrid adapter is planned'
    if name == 'MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv':
        for r in rows:
            if r['detection_support'].startswith('Detection Only (planned'):
                r['notes'] = (r['notes'] + ' | ' if r['notes'] else '') + 'plan: detect and refuse (no code or test yet); was written in detection_support as "%s" (review 2 R2-L1)' % r['detection_support']
                r['detection_support'] = 'Unsupported'
            if r['name'] == 'CMAF (Common Media Application Format)':
                H2_DOWN.append((name[:-4], r['streaming_id'], r['name'], 'Analysis Only (D-105 fix 1, on ProtectionTest.detectorSmoothHdsLowLatency)', r['overall_status'], 'review 2 R2-M2: no test at a92a856 or 92ad0de names CMAF or the cmfc/cmf2 brands'))
            if r['name'] == 'Low-Latency DASH (chunked CMAF)':
                H2_DOWN.append((name[:-4], r['streaming_id'], r['name'], 'Analysis Only on ProtectionTest.detectorSmoothHdsLowLatency (wrong test)', r['overall_status'], 'review 2 R2-M2: citation replaced by the test that exercises it, :discovery ManifestInspectionTest.dashDynamicAndLowLatency (manifest-level signal only)'))
    if name == 'MASTER_FORMAT_REGISTRY.csv':
        for r in rows:
            if r['overall_status'] == P_ and not r['evidence_class'].startswith('detection:'):
                tested = [e for e in r['extensions'].split() if e in A.BROWSER_EXT_TESTED]
                r['evidence_class'] = 'detection: test evidence (r1b-browser MediaClassifierTest names .%s; URL-extension classification only, no content check); ' % ', .'.join(tested) + r['evidence_class']
    if name == 'MASTER_ARCHIVE_REGISTRY.csv':
        for r in rows:
            if r['detection_support'] == P_:
                r['test_status'] = 'detection: JVM tests passed in CI (:discovery); extraction/validation: Not run'
            else:
                r['overall_status'] = 'Unsupported' if r['overall_status'] == 'Detection Only' else r['overall_status']
                r['test_status'] = 'Not run'
    if name == 'MASTER_MIME_TYPE_REGISTRY.csv':
        BRMIME = ('application/vnd.apple.mpegurl', 'application/x-mpegurl', 'application/dash+xml', 'video/mp2t', 'text/vtt', 'application/ttml+xml', 'application/x-subrip')
        groups = {}
        for r in rows:
            groups.setdefault(r['mime_type'].lower(), []).append(r)
        for lc, g in groups.items():
            if len(g) > 1:
                best = next((x for x in g if x['detection_support'] == P_), None)
                for x in g:
                    others = ', '.join(y['mime_id'] + ' ' + y['mime_type'] for y in g if y is not x)
                    x['notes'] = (x['notes'] + ' | ' if x['notes'] else '') + 'same type as %s (MIME types are case-insensitive); status aligned (review D105 L-3)' % others
                    if best is not None:
                        x['detection_support'] = P_; x['overall_status'] = best['overall_status'] if best['overall_status'] != 'Unsupported' else x['overall_status']
        IANA_TOP = {'application', 'audio', 'example', 'font', 'haptics', 'image', 'message', 'model', 'multipart', 'text', 'video'}
        for r in rows:
            if r['top_level_type'].lower() not in IANA_TOP:
                r['registration_status'] = 'alias, not registrable (top-level type "%s" is not an IANA top-level type)' % r['top_level_type']
            if r['detection_support'] == P_:
                ev = []
                if r['mime_type'].lower() in BRMIME and EV.green('r1b-browser'):
                    ev.append(te('browser_classifier', 'MediaClassifierTest (MIME classification of observed requests)'))
                if r['overall_status'] == P_ or r['mime_type'].lower() in {m.lower() for m in DM_LIST}:
                    ev.append(te('discovery', 'RegistryConsistencyTest (mime_types.csv loads; every MIME maps to a format). Basis: table presence in Tika or mime-db plus the registry-load test — not a per-type test'))
                r['test_status'] = EV.test_status('discovery') if r['overall_status'] == P_ else EV.test_status('browser_classifier')
                r['test_evidence'] = ' || '.join(ev) or te('discovery')
    if name == 'MASTER_FILE_SIGNATURE_REGISTRY.csv':
        for r in rows:
            if r['detection_support'] == P_ and r['rule_type'].startswith('discovery'):
                r['test_evidence'] = te('discovery', 'SignatureCoverageTest.everyRuleMatchesItsSynthesisedBytes (matcher test); rule bytes source-checked in DISCOVERY_SIGNATURE_SOURCING_D105.csv')
    if name == 'MASTER_MEDIA_SEGMENT_REGISTRY.csv':
        for r in rows:
            t = A.SEG_TESTED.get(r['name'])
            if t:
                br = 'r1a-discovery' if t.startswith(':discovery') else 'r1b-streams'
                r['test_evidence'] = '%s — %s' % (EV.ci_ref(br), t)
    if name == 'MASTER_ENCRYPTION_REGISTRY.csv':
        for r in rows:
            if r['name'].startswith('WinZip AES'):
                H2_DOWN.append((name[:-4], r['encryption_id'], r['name'], ':discovery zip-aes detection Fully Supported (D-105 fix 1: Detection Only on ProtectionTest)', r['overall_status'], 'review 2 R2-M2: ProtectionTest flips ZIP general-purpose bit 0 (ZipCrypto) only; nothing tests the AES extra field 0x9901 and zip-aes is not in the RegistryConsistencyTest list'))
                r['test_status'] = 'Not tested (no test exercises the WinZip AES extra field; review 2 R2-M2)'
            if r['name'].startswith('TLS') and r['overall_status'] == P_:
                r['test_evidence'] = te('http2_policy', 'OT1ConnectionsPerSegmentTest.a_http11ForcedTowardHttp2CapableServer runs the engine over HTTPS (MockWebServer with a HeldCertificate trusted by the client); certificate-rejection rules not tested')
            did = A.ENC_MAP.get(r['name'])
            if did and did in A.DENC:
                r['test_evidence'] = te('discovery', '%s (:discovery id %s)' % (A.ENC_EVID.get(did, 'RegistryConsistencyTest.encryptionSchemesNeverClaimDecryption'), did))
                if r['name'].startswith('AES-128'):
                    r['test_evidence'] += ' || ' + EV.ci_ref('r1b-streams') + ' — StreamDownloaderTest.clearKeyAes128DecryptsWithKeyFromPlaylistKeyUri; ProtectionTest.clearKeyPolicySwitch'
                    r['release'] = 'R1b'
                    r['notes'] = (r['notes'] + ' | ' if r['notes'] else '') + 'release R1b per D-106 / D-107 (1): plain AES-128 HLS behind the policy flag ships in 0.2.0-r1b.1; counsel flag (FR-149) stays open'
    if name == 'MASTER_DRM_REGISTRY.csv':
        for r in rows:
            r['system_id_uuid'] = r['system_id_uuid'].lower()
            if r['detection_support'] == P_ and r['overall_status'] == 'Unsupported':
                H1_DOWN.append(('MASTER_DRM_REGISTRY', r['drm_id'], r['name'], 'Unsupported', 'Detection Only', 'L-2: detection evidenced (:discovery ProtectionTest); overall aligned to :discovery Detection Only'))
                r['overall_status'] = 'Detection Only'
    # generic M-1 check: a claimed status needs a CI run citation in its own row
    bad = []
    for r in rows:
        if claimed(r):
            txt = ' '.join(str(v) for v in r.values())
            if not re.search(r'run 44\d{9}', txt):
                bad.append(r[list(r)[0]])
    UNCITED[name] = bad
