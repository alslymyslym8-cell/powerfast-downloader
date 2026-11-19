# -*- coding: utf-8 -*-
"""Gap analysis (every Directive requirement numbered), proposed staging rows, proposed test cases,
proposed release changes (D-105 (c)). Run after build_registries.py; re-run after the docs/xlsx exist
so that research-deliverable verdicts see the produced files."""
import re, os, sys, json, collections
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import *
import directive_items, gap_map, data_tests

ITEMS = directive_items.items()
REG = {n: rcsv(M + n) for n in ['MASTER_FORMAT_REGISTRY.csv', 'MASTER_VIDEO_CODEC_REGISTRY.csv', 'MASTER_AUDIO_CODEC_REGISTRY.csv', 'MASTER_PROTOCOL_REGISTRY.csv',
                                'MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv', 'MASTER_DRM_REGISTRY.csv', 'MASTER_ENCRYPTION_REGISTRY.csv', 'MASTER_SPECIALIZED_FORMAT_REGISTRY.csv',
                                'MASTER_MEDIA_SEGMENT_REGISTRY.csv', 'MASTER_BROWSER_RESOURCE_REGISTRY.csv']}

# ---------------- proposals → S-IDs ----------------
FREG = rcsv(P + 'PROJECT_CONTROL/FEATURE_REGISTRY.csv')
mx = collections.defaultdict(int)
for r in FP + FREG:
    fid = r.get('feature_id', '')
    m = re.match(r'(F-[A-Z]+)-(\d+)$', fid)
    if m:
        mx[m.group(1)] = max(mx[m.group(1)], int(m.group(2)))
acc = rcsv('/home/claude/work/accepted_staging_rows.csv')
for r in acc:
    m = re.match(r'(F-[A-Z]+)-(\d+)$', r['feature_id'])
    if m:
        mx[m.group(1)] = max(mx[m.group(1)], int(m.group(2)))
s_max = max(int(r['our_id'][2:]) for r in FP if r['our_id'].startswith('S-'))
s_max = max(s_max, max(int(r['id'][2:]) for r in acc))
DOM = {'NEW: Content detection and file identification': 'F-FIL', 'INNOVATION 04 Universality & plugins': 'F-PLG', 'B2 Built-in browser': 'F-BRW', 'B3 Media and stream download': 'F-MED',
       'B5 Post-download processing': 'F-MED', 'C7 Statistics, logs and diagnostics': 'F-UIX', 'NEW: Research, education and open-data sources': 'F-CLD',
       'A5 Cloud, hosters, debrid, remote control and sync': 'F-CLD', 'A2 Protocols and sources': 'F-PRO', 'A3 Network': 'F-NET', 'A4 Torrent/P2P': 'F-PRO', 'A1 Download engine': 'F-ENG',
       'C6 Security and privacy': 'F-SEC', 'C1 Main interface and download list': 'F-UIX', 'C8 Platform integration and accessibility': 'F-AOS', 'C9 Monetisation and distribution': 'F-MSC',
       'B1 Link capture and adding downloads': 'F-BRW', 'B4 Site and content capture': 'F-BRW'}
SAFETY = {'P_SSRF': 'Safe network connections (TLS).', 'P_LOG_REDACTION': 'Secure credential storage.', 'P_DNS_LEAK': 'Safe network connections (TLS).',
          'P_MALICIOUS_PRECAUTION': 'Basic data protection.', 'P_RESOURCE_LIMITS': 'Basic data protection.', 'P_SEGMENT_VALIDATE': 'File integrity verification.', 'P_PRESERVATION': 'File integrity verification.'}
IMPL = {'P_JS_HOOKS': 'Requires native Android integration', 'P_SERVICE_WORKER': 'Requires native Android integration', 'P_DRM_LAB': 'Requires native Android integration',
        'P_DRM_VENDOR': 'Requires third-party service', 'P_CLOUD_WEBDAV': 'Requires third-party service', 'P_ONVIF': 'Requires native Android integration', 'P_MEDIA_INSPECT': 'Requires native Android integration',
        'P_NET_DIAGNOSTICS': 'Requires native Android integration', 'P_BENCHMARK': 'Requires native Android integration'}
FEAS = {'P_DRM_VENDOR': 'low', 'P_SERVICE_WORKER': 'medium', 'P_JS_HOOKS': 'medium', 'P_PLAYER_CONFIG': 'medium', 'P_ONVIF': 'medium', 'P_NVR': 'low', 'P_BROADCAST': 'medium', 'P_CDN_IDENT': 'medium', 'P_COURSE': 'medium', 'P_SUB_SYNC': 'medium'}
SID = {}; prop_rows = []
for k, (cat, sub, fen, far, tier, pri, rel, why) in gap_map.PROPOSALS.items():
    s_max += 1; sid = 'S-%04d' % s_max; SID[k] = sid
    dom = DOM[cat]; mx[dom] += 1
    prop_rows.append({'id': sid, 'category': cat, 'subcategory': sub, 'feature_en': fen, 'description_ar': far, 'description_en': fen,
                      'found_in': 'none (sponsor requirement: Universal Acquisition Master Directive / Additional Requirements, 2026-11-19; D-105)', 'tier': tier,
                      'android_feasibility': FEAS.get(k, 'high'), 'status': 'proposed (not yet accepted; Board ruling needed)',
                      'notes': 'D-105 (c) gap analysis proposal %s; requirement source read verbatim (00_GOVERNANCE/Directives/); tier T4 = sponsor-requirement gap outside download managers (Feature_Prioritization.md rule 6); no competitor or platform evidence claimed; rationale: %s; addresses gap items listed in Directive_Gap_Analysis.csv (proposal_id %s)' % (k, why, sid),
                      'adm_evidence': '', 'origin': 'D-105 (c) Directive gap analysis proposal (STG-D105-%s)' % k[2:], 'staging_id': 'STG-D105-%s' % k[2:], 'feature_id': '%s-%04d' % (dom, mx[dom]),
                      'evidence_class': 'F', 'priority': pri, 'release': rel, 'scope': 'IN SCOPE', 'impl': IMPL.get(k, 'Android-native'), 'safety': SAFETY.get(k, '')})
# review D105 L-7: master vocabulary at merge — status as in accepted_staging_rows.csv (confirmed = requirement read verbatim in the sponsor directive);
# release strings exactly as Feature_Prioritization.csv release_phase values; the R2a/R2b split is kept in notes
_FP_REL = {'R2a': 'R2 (build plan Phase 2: Android-market parity)', 'R2b': 'R2 (build plan Phase 2: Android-market parity)'}
_FP_ALL = {r['release_phase'] for r in FP}
for p in prop_rows:
    p['notes'] = 'PROPOSED row (D-107 (3): enters the master as PROPOSED after review; Board acceptance pending); ' + p['notes']
    p['status'] = 'confirmed'
    code = p['release'][:3]
    if code in _FP_REL:
        p['notes'] += '; D-105 release placement %s (Development_Roadmap §3 R2a/R2b split), recorded here because Feature_Prioritization.csv has one R2 phase' % code
        p['release'] = _FP_REL[code]
    assert p['release'] in _FP_ALL, p['release']
PCOLS = ['id', 'category', 'subcategory', 'feature_en', 'description_ar', 'description_en', 'found_in', 'tier', 'android_feasibility', 'status', 'notes', 'adm_evidence', 'origin', 'staging_id', 'feature_id', 'evidence_class', 'priority', 'release', 'scope', 'impl', 'safety']
wcsv(M + 'proposed_staging_rows_D105.csv', prop_rows, PCOLS)

# ---------------- proposed test cases ----------------
tc_max = max(int(t['test_case_id'][3:]) for t in TC)
REMAP = {'§19.7-11': '§19.7-R1', '§19.7-12': 'AR-04', '§19.7-13': 'AR-10', '§19.7-14': 'AR-09', '§19.7-15': '§16-04'}
TC_FOR = collections.defaultdict(list); tc_rows = []
def sub_keys(s):
    return re.sub(r'\bP_[A-Z0-9_]+\b', lambda m: SID.get(m.group(0), m.group(0)), s)
for i, t in enumerate(data_tests.TC, 1):
    item, dom, rel_ids, scen, pre, steps, exp, fail, env, pri, kw = t
    tid = 'TC-%05d' % (tc_max + i)
    item_id = REMAP.get(item, item)
    over = sorted({x['test_case_id'] for x in TC if x['status'] != 'RETIRED' and re.search(re.escape(kw), x['scenario'], re.I)})[:6]
    tc_rows.append({'test_case_id': tid, 'related_feature_ids': sub_keys(rel_ids), 'domain': dom, 'scenario': scen, 'preconditions': pre, 'steps': steps, 'expected_result': exp,
                    'failure_mode_covered': fail, 'environment_required': env, 'priority': pri,
                    'origin_source_ids': '00_GOVERNANCE/Directives/Universal_Acquisition_Master_Directive_2026-11-19.txt %s; Decision_Log D-105 (c)' % item_id,
                    'status': 'PLANNED', 'notes': 'PROPOSED by D-105 (c) (UA research lead, %s); not yet merged into Test_Case_Inventory_staging.csv; design only, nothing run.%s' % (TODAY, (' Complements existing cases: ' + ', '.join(over)) if over else '')})
    TC_FOR[item_id].append(tid)
# review D105 M-6: environment codes exactly as Testing_QA_Plan §7 (E2 CI includes emulators API 26/36; E4 = physical device lab)
def _env(e):
    e = e.replace('E4 emulators (packet capture)', 'E4 Device lab (packet capture)')
    e = e.replace('E4 emulators', 'E2 CI (emulator API 26/36)')
    e = e.replace('E1 JVM tests', 'E1 Developer JVM').replace('E3 rig lab', 'E3 Rig lab')
    e = e.replace('E2 CI and E2 CI (emulator API 26/36)', 'E2 CI (incl. emulator API 26/36)').replace('E2 CI (registry lint)', 'E2 CI (registry lint, JVM)')
    return e
# review D105 L-8: steps follow the inventory standard (numbered steps, measurement, threshold)
def _steps(t):
    st = t['steps'].strip()
    if len(st) >= 40:
        return st
    body = re.sub(r'^\d+\.\s*', '', st)
    parts = [x.strip().rstrip('.') for x in re.split(r'\s*\d+\.\s*', body) if x.strip()]
    out = ['Prepare the preconditions (%s)' % t['preconditions'][:160].rstrip('.')] + parts + ['Measure against the expected result (%s)' % t['expected_result'][:200].rstrip('.'),
                                                                                                'Record pass/fail, build ID, environment and redacted logs in the run sheet']
    return ' '.join('%d. %s.' % (i, x) for i, x in enumerate(out, 1))
for t in tc_rows:
    t['environment_required'] = _env(t['environment_required'])
    t['steps'] = _steps(t)
TCOLS = ['test_case_id', 'related_feature_ids', 'domain', 'scenario', 'preconditions', 'steps', 'expected_result', 'failure_mode_covered', 'environment_required', 'priority', 'origin_source_ids', 'status', 'notes']
wcsv(M + 'proposed_test_cases_D105.csv', tc_rows, TCOLS)

# ---------------- mapping helpers ----------------
KEYS = sorted(gap_map.M.keys(), key=len, reverse=True)
def lookup(text, sec):
    t = text.lower().rstrip('.').strip()
    q = sec + '|' + t
    if q in gap_map.M:
        return q, gap_map.M[q]
    for k in KEYS:
        if '|' in k:
            continue
        if t == k or t.startswith(k + ' ') or t.startswith(k + ',') or t.startswith(k + '.') or t.startswith(k + ':') or (k.endswith(':') and t.startswith(k)) or (len(k) > 25 and t.startswith(k)):
            return k, gap_map.M[k]
    return None, None

def by_name(reg, col, text, extra_cols=()):
    t = text.lower().strip().rstrip('.')
    best = None
    for r in REG[reg]:
        names = [r[col].lower()] + [r.get(c, '').lower() for c in extra_cols]
        for n in names:
            if not n:
                continue
            if t == n or n.startswith(t + ' ') or n.startswith(t + '/') or (' ' + t + ' ') in (' ' + n + ' ') or n.replace('-', '') == t.replace('-', ''):
                return r
    return best

def fmt_by_ext(text):
    t = text.lower().strip().rstrip('.')
    t = re.sub(r'^(android|apple|windows|linux|java): ', '', t)
    t = {'snap packages': 'snap', 'appimage': 'appimage', 'flatpak': 'flatpak', 'wave': 'wave'}.get(t, t)
    hits = [r for r in REG['MASTER_FORMAT_REGISTRY.csv'] if t in r['extensions'].split()]
    if not hits:
        hits = [r for r in REG['MASTER_FORMAT_REGISTRY.csv'] if r['name'].lower().startswith(t)]
    return hits

def specific_rows(ext_or_name):
    pat = re.compile(r'(?<![A-Za-z0-9])%s(?![A-Za-z0-9])' % re.escape(ext_or_name), re.I)
    return [r for r in FP if active(r) and pat.search(r['feature_en'])]

DELIV_DIR = M
ALLFILES = set()
for _root, _d, _f in os.walk(P):
    ALLFILES.update(_f)
def deliverable_state(refs):
    files = re.findall(r'\b([A-Za-z_0-9]+\.(?:csv|xlsx|md))\b', refs)
    if not files:
        return None
    have = [f for f in files if os.path.exists(DELIV_DIR + f) or f in ALLFILES]
    if not have and all(os.path.exists('/home/claude/pf-r1a-discovery/docs/' + f) for f in files):
        return 'PARTIAL', files, []
    return ('COVERED' if len(have) == len(files) else ('PARTIAL' if have else 'NEW')), have, [f for f in files if f not in have]

def status_of(ids):
    """COVERED if any id is active with FR and an active TC; PARTIAL if rows exist but lack FR/TC or are held/unscheduled."""
    full = []; part = []
    for i in ids:
        r = FPI.get(i)
        if not r:
            continue
        f, fr, tc, rel = expand([i])
        held = r['release_phase'].startswith(('Held', 'Not scheduled', 'Unscheduled'))
        if active(r) and fr and tc and not held:
            full.append(i)
        else:
            part.append(i)
    return full, part

ALIAS = {'smb/cifs': 'SMB / CIFS', 'nntp / usenet': 'Usenet NNTP', 'nzb': 'Usenet NNTP', 'https': 'HTTP/1.1 and HTTPS', 'http/1.1': 'HTTP/1.1 and HTTPS', 'quic': 'QUIC transport',
         'webdav': 'WebDAV', 'webdav over https': 'WebDAV over HTTPS', 'ftps': 'FTPS', 'ftp': 'FTP (passive', 'sftp': 'SFTP', 'scp': 'SCP', 'nfs': 'NFS', 'tftp': 'TFTP', 'rsync': 'rsync',
         'afp where relevant and feasible': 'AFP', 'bittorrent': 'BitTorrent v1', 'magnet uri': 'Magnet URI', 'dht': 'Mainline DHT', 'pex': 'Peer Exchange', 'local peer discovery': 'Local Service Discovery',
         'web seeds': 'Web seeds', 'trackerless torrents': 'Trackerless', 'ed2k': 'ed2k links', 'emule': 'eMule', 'ipfs': 'IPFS via HTTP gateway', 'ipns': 'IPNS', 'metalink': 'Metalink v3/v4',
         'multi-source http': 'Multi-source HTTP', 'mirror-based downloading': 'Mirror-based', 'distributed content delivery': 'Distributed content delivery', 'http/2': 'HTTP/2', 'http/3': 'HTTP/3 over QUIC',
         'hls': 'HLS (HTTP Live', 'mpeg-dash': 'MPEG-DASH', 'microsoft smooth streaming': 'Microsoft Smooth', 'adobe http dynamic streaming': 'Adobe HTTP Dynamic', 'cmaf': 'CMAF', 'low-latency hls': 'Low-Latency HLS',
         'low-latency dash': 'Low-Latency DASH', 'mpeg transport streams': 'MPEG Transport Stream', 'fragmented mp4': 'Fragmented MP4', 'rtmp': 'RTMP', 'rtmps': 'RTMPS', 'rtsp': 'RTSP', 'rtp': 'RTP', 'rtcp': 'RTCP',
         'srt': 'SRT (Secure', 'rist': 'RIST', 'webrtc': 'WebRTC', 'zixi': 'Zixi', 'icecast': 'Icecast', 'shoutcast': 'SHOUTcast', 'ndi': 'NDI', 'smpte st 2110': 'SMPTE ST 2110',
         'google widevine': 'Google Widevine', 'microsoft playready': 'Microsoft PlayReady', 'apple fairplay streaming': 'Apple FairPlay Streaming', 'marlin drm': 'Marlin', 'adobe primetime': 'Adobe Primetime',
         'common encryption': 'W3C Common PSSH', 'clear key': 'Clear Key (W3C', 'aes-128': 'AES-128', 'aes-256': 'AES-256', 'cbc': 'AES-CBC', 'ctr': 'AES-CTR', 'gcm': 'AES-GCM', 'sample-aes': 'SAMPLE-AES (HLS)',
         'cenc': "CENC 'cenc'", 'cens': 'CENS', 'cbc1': 'CBC1', 'cbcs': 'CBCS'}
REGSEC = {'4.': ('MASTER_PROTOCOL_REGISTRY.csv', 'protocol_id'), '5.1': ('MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv', 'streaming_id'), '5.2': ('MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv', 'streaming_id'),
          '7.1': ('MASTER_DRM_REGISTRY.csv', 'drm_id'), '7.2': ('MASTER_ENCRYPTION_REGISTRY.csv', 'encryption_id'), '8.1': ('MASTER_PROTOCOL_REGISTRY.csv', 'protocol_id'), '8.2': ('MASTER_PROTOCOL_REGISTRY.csv', 'protocol_id')}
def reg_lookup(sec, text):
    key = next((k for k in REGSEC if sec.startswith(k)), None)
    if not key:
        return None
    reg, idc = REGSEC[key]
    t = text.lower().rstrip('.').strip()
    a = ALIAS.get(t, text.rstrip('.')).lower()
    for r in REG[reg]:
        if r['name'].lower().startswith(a):
            return r, idc
    for r in REG[reg]:
        if a in r['name'].lower():
            return r, idc
    return None
CODE = {'P_DISCOVERY_ENGINE': ':discovery (r1a-discovery 92ad0de, CI green): IdentificationPipelineTest', 'P_RULEPACK_CORE': ':discovery signatures.csv 470 rules, SignatureCoverageTest (synthetic bytes; 335 rules source-checked against Tika/libmagic, DISCOVERY_SIGNATURE_SOURCING_D105.csv)',
        'P_UNKNOWN_REPORT': ':discovery DiagnosticReportTest', 'P_CONFIDENCE': ':discovery IdentificationPipelineTest (scoring, conflicts)', 'P_CAP_SEPARATION': ':discovery capabilityAssessmentKeepsCapabilitiesSeparate',
        'P_ADAPTER_INTERFACE': ':discovery AdapterRegistryTest', 'P_PROTOCOL_IDENT': ':discovery UrlResolverTest.realTimeAndOtherSchemes', 'P_PIPELINE': ':discovery IdentificationPipelineTest (engine selection)',
        'P_LOG_REDACTION': ':discovery RedactionTest; r1b-browser CorrelationTest.redaction; r1a-engine downloads/DownloadsLogicTest.secretHeadersAreRecognised', 'P_CDN_IDENT': ':discovery UrlResolverTest.cdnRecognition',
        'P_DRM_7CLASS': ':discovery ProtectionTest (7 classes); r1b-browser CorrelationTest.sevenClasses; DrmClassificationTest; r1b-streams ProtectionTest', 'P_DRM_SYSTEM_IDS': ':discovery RegistryConsistencyTest.drmSystemIdsAreTheVerifiedDashIfValues',
        'P_ENC_SCHEMES': ':discovery encryption_schemes.csv; ProtectionTest', 'P_MANIFEST_ANALYSIS': 'r1b-streams HlsParserTest / DashParserTest; :discovery ManifestInspectionTest',
        'P_MANIFEST_VALIDATE': 'r1b-streams SelectionAndJournalTest.manifestValidationFindings', 'P_QUALITY_SELECT': 'r1b-streams SelectionAndJournalTest.qualityModes', 'P_OUTPUT_CONTAINER': 'r1b-streams outputContainerFollowsCodecs',
        'P_SUBTITLE_TRACKS': 'r1b-streams audioAndSubtitleSelection; hlsSubtitleSideFileJoined', 'P_SEGMENT_VALIDATE': 'r1b-streams transientErrorsRetriedAndMissingPartFailsNotSkipped (partial)',
        'P_CORRELATION': 'r1b-browser CorrelationTest', 'P_SEED_DEFAULTS': 'r1b-torrent TorrentLogicTest (metered network stops seeding by default)', 'P_DNS_LEAK': 'r1a-engine OT3ProxyBypassTest (0 local DNS); r1b-torrent proxy rules (partial)',
        'P_DISCOVERY_PANEL': 'r1b-browser Compose media panel (commit 66ff4f9) — UI, no test read', 'P_JS_HOOKS': 'r1b-browser CorrelationTest.sourceBufferCodecsAndFilters (logic only)'}
rows = []
CNT = collections.Counter()
for it in ITEMS:
    sec, text, rid = it['section'], it['text'], it['req_id']
    k, spec = lookup(text, sec)
    typ, refs, rel, prop, note = (spec if spec else (None, '', '', '', ''))
    reg_ref = ''; ids = []
    # list items and named technologies → registries
    if not spec or typ in ('FEAT',) and sec[:2] in ('4.', '5.', '7.'):
        if sec.startswith('3.') and sec not in ('3.7', '3.18') or (sec == '3.7' and it['kind'] == 'L'):
            if sec == '3.3':
                r = by_name('MASTER_VIDEO_CODEC_REGISTRY.csv', 'name', {'MJPEG.': 'Motion JPEG', 'JPEG 2000.': 'JPEG 2000 (motion)', 'DNxHD.': 'Avid DNxHD', 'DNxHR.': 'Avid DNxHR', 'ProRes.': 'Apple ProRes', 'MPEG-4 Part 2.': 'MPEG-4 Part 2 (Visual)', 'VC-1.': 'VC-1 / WMV9', 'MPEG-1.': 'MPEG-1 video', 'MPEG-2.': 'MPEG-2 video'}.get(text, text.split(' / ')[0]), ('codec_identifiers',))
                reg_ref = r['video_codec_id'] if r else ''
                ids = (r['feature_db_ids'].split('; ') if r and r['feature_db_ids'] else [])
            elif sec == '3.4':
                r = by_name('MASTER_AUDIO_CODEC_REGISTRY.csv', 'name', {'AAC': 'AAC-LC', 'MP3': 'MP3 (MPEG-1/2 Layer III)', 'PCM': 'PCM (linear)', 'AC-3': 'AC-3 (Dolby Digital)', 'E-AC-3': 'E-AC-3 (Dolby Digital Plus)', 'DTS': 'DTS (Coherent Acoustics)', 'DTS-HD': 'DTS-HD (MA / HRA / Express)', 'TrueHD': 'Dolby TrueHD', 'WMA': 'WMA (v1/v2/Pro/Lossless)', 'ATRAC': 'ATRAC / ATRAC3 / ATRAC9', 'aptX': 'aptX / aptX HD', 'HE-AAC': 'HE-AAC v1 (AAC+)'}.get(text, text))
                reg_ref = r['audio_codec_id'] if r else ''
                ids = (r['feature_db_ids'].split('; ') if r and r['feature_db_ids'] else [])
            elif sec == '3.6' and not fmt_by_ext(text):
                r = by_name('MASTER_MEDIA_SEGMENT_REGISTRY.csv', 'name', {'investigate fragmented mp4': 'fMP4 media segment (styp/moof/mdat)', 'mpeg transport streams': 'MPEG-TS segment', 'initialization segments': 'Initialization segment (ftyp+moov)', 'cmaf fragments': 'CMAF chunk (low latency)', 'byte-range segments': 'Byte-range segment (EXT-X-BYTERANGE / SegmentBase indexRange)', 'other segment representations': 'DASH SegmentTemplate ($Number$ / $Time$)'}.get(text.lower(), text))
                reg_ref = r['segment_id'] if r else ''
                ids = (r['feature_db_ids'].split('; ') if r and r['feature_db_ids'] else [])
            else:
                hits = fmt_by_ext(text)
                reg_ref = '; '.join(h['format_id'] for h in hits)
                for h in hits:
                    ids += [x for x in h['feature_db_ids'].split('; ') if x]
            spec_rows = specific_rows(re.sub(r'^(Android|Apple|Windows|Linux|Java): ', '', text).replace(' packages', ''))
            spec_ids = [r['our_id'] for r in spec_rows]
            typ = 'LIST'
            refs = '; '.join(sorted(set(spec_ids))) or ''
            rel = rel or ('R1a' if sec in ('3.1', '3.2', '3.5', '3.6', '3.8', '3.10', '3.12', '3.13') else ('R1b' if sec in ('3.3', '3.4') else 'R3'))
            prop = prop or ('P_RULEPACK_CORE' if sec in ('3.1', '3.2', '3.5', '3.6', '3.8', '3.10', '3.12', '3.13') else ('' if sec in ('3.3', '3.4') else 'P_RULEPACK_SPEC'))
            if sec in ('3.3', '3.4'):
                prop = 'P_MANIFEST_ANALYSIS'
            note = 'generic identification rows only (R-0083 etc.); D-105 registry row is the per-item record' if not spec_ids else 'item named in feature rows'
        elif False and sec[:2] in ('4.',) and not spec:
            r = None
            for rr in REG['MASTER_PROTOCOL_REGISTRY.csv']:
                if text.lower().rstrip('.') in rr['name'].lower() or rr['name'].lower().startswith(text.lower().split(' ')[0]):
                    r = rr; break
            reg_ref = r['protocol_id'] if r else ''
            ids = r['feature_db_ids'].split('; ') if r and r['feature_db_ids'] else []
            typ = 'FEAT'; refs = '; '.join(ids); rel = (r['release'] if r else 'Unscheduled'); note = 'via MASTER_PROTOCOL_REGISTRY'
        elif False and sec[:2] in ('5.',) and not spec:
            r = None
            for rr in REG['MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv']:
                if rr['name'].lower().startswith(text.lower().rstrip('.').split(' (')[0]) or text.lower().rstrip('.') in rr['name'].lower():
                    r = rr; break
            reg_ref = r['streaming_id'] if r else ''
            ids = r['feature_db_ids'].split('; ') if r and r['feature_db_ids'] else []
            typ = 'FEAT'; refs = '; '.join(ids); rel = (r['release'] if r else 'Unscheduled'); note = 'via MASTER_STREAMING_TECHNOLOGY_REGISTRY'
            if r and r['overall_status'] in ('Requires Specialized Hardware', 'Requires External Dependency', 'Protected / Not Downloadable'):
                note += '; status ' + r['overall_status']
            if r and 'recording' in r['acquisition_workflow']:
                prop = 'P_RECORDING_WORKFLOW'
    rl = reg_lookup(sec, text)
    if rl:
        rr, idc = rl
        reg_ref = reg_ref or rr[idc]
        ids = ids + [x for x in rr.get('feature_db_ids', '').split('; ') if x]
        if typ == 'FEAT' and not refs:
            refs = '; '.join(ids)
        if 'recording' in rr.get('acquisition_workflow', '') and not prop:
            prop = 'P_RECORDING_WORKFLOW'
        if rr.get('overall_status') in ('Requires Specialized Hardware', 'Requires External Dependency', 'Protected / Not Downloadable') and rr['overall_status'] not in note:
            note = (note + '; ' if note else '') + 'registry status ' + rr['overall_status']
    if typ is None:
        # defaults by section
        if sec.startswith('19'):
            typ = 'TEST'
        elif sec in ('20', '20.1', '20.2', '20.3', '21'):
            typ = 'RES'; refs = refs or 'MASTER/ deliverables'
        elif sec in ('17',):
            typ = 'RES'; refs = refs or 'MASTER_DEPENDENCY_AND_LICENSE_REPORT.xlsx; SOURCE_REGISTRY_staging_D105.csv'
        elif sec in ('24', '25', 'F', '22', '23'):
            typ = 'PROC'; refs = refs or 'IMPLEMENTATION_STATUS_REPORT.md; Implementation_Backlog_D105.csv'
        elif sec in ('12.1',):
            typ = 'RES'
        else:
            typ = 'FEAT'
    # §12.1 registries / §20 deliverables → file names
    if sec == '12.1':
        regmap = ['MASTER_FORMAT_REGISTRY.csv', 'MASTER_EXTENSION_REGISTRY.csv', 'MASTER_MIME_TYPE_REGISTRY.csv', 'MASTER_FILE_SIGNATURE_REGISTRY.csv', 'MASTER_MEDIA_CONTAINER_REGISTRY.csv',
                  'MASTER_VIDEO_CODEC_REGISTRY.csv', 'MASTER_AUDIO_CODEC_REGISTRY.csv', 'MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv', 'MASTER_PROTOCOL_REGISTRY.csv', 'MASTER_MANIFEST_REGISTRY.csv',
                  'MASTER_MEDIA_SEGMENT_REGISTRY.csv', 'MASTER_BROWSER_RESOURCE_REGISTRY.csv', 'MASTER_ENCRYPTION_REGISTRY.csv', 'MASTER_DRM_REGISTRY.csv', 'MASTER_ARCHIVE_REGISTRY.csv',
                  'MASTER_SPECIALIZED_FORMAT_REGISTRY.csv', 'MASTER_ADAPTER_REGISTRY.csv', 'MASTER_ADAPTER_REGISTRY.csv']
        n = int(rid.split('-')[1]) - 1
        if 0 <= n < 18:
            typ = 'RES'; refs = regmap[n] + (' (engine_type = Download engine)' if n == 16 else (' (engine_type = Processing engine)' if n == 17 else ''))
            rel = 'R1a'
    if sec in ('20.1', '20.2', '20.3'):
        typ = 'RES'; refs = text.split(' ')[0] if text.split(' ')[0].endswith(('.csv', '.xlsx', '.md')) else refs
    if sec == '21':
        typ = 'RES'; refs = refs if refs and 'MASTER' in refs else 'MASTER_*.csv column sets (see Directive_Gap_Analysis.md §3)'
    # verdict
    fids = [x for x in re.findall(r'\b(?:A|B|C|N|R|S|X|ADM|ODM|TDM|FDM|FLD|TTL)-\d{4}\b', refs + ' ' + '; '.join(ids)) if x in FPI]
    rules = re.findall(r'\b(?:NFR-[A-Z]+-\d+|X-\d)\b', refs)
    full, part = status_of(fids)
    tcs = TC_FOR.get(rid, [])
    if typ in ('FEAT', 'LIST'):
        if full and not prop:
            v = 'COVERED'
        elif full or part or rules:
            v = 'PARTIAL'
        else:
            v = 'NEW'
        if typ == 'LIST' and not full and (part or ids):
            v = 'PARTIAL'
    elif typ == 'RULE':
        v = 'COVERED' if (rules or (refs and not prop)) else ('PARTIAL' if refs else 'NEW')
        if prop and not (rules or fids):
            v = 'PARTIAL' if refs else 'NEW'
    elif typ == 'RES':
        ds = deliverable_state(refs)
        v = ds[0] if ds else ('COVERED' if refs else 'NEW')
        if ds and ds[0] == 'PARTIAL' and not ds[2] and not any(os.path.exists(DELIV_DIR + f) for f in ds[1]):
            note = 'exists in the code repository (branch r1a-discovery, docs/) written by the :discovery agent; not yet copied into the project records'
    elif typ == 'PROC':
        v = 'COVERED' if refs and not prop else ('PARTIAL' if refs else 'NEW')
        if prop:
            v = 'PARTIAL'
    elif typ == 'TEST':
        ex = sorted({c for tid in tcs for c in re.findall(r'TC-\d{5}', next(x['notes'] for x in tc_rows if x['test_case_id'] == tid))})
        v = 'PARTIAL' if ex else ('COVERED' if (refs and not tcs) else 'NEW')
        refs = refs or ('related existing cases: ' + ', '.join(ex[:6]) if ex else 'no existing case found by keyword; proposed case(s) only')
    else:
        v = 'COVERED'
    if typ == 'CTX':
        v = 'COVERED'
    CNT[v] += 1
    exp = expand(sorted(set(fids))) if fids else ([], [], [], [])
    rows.append({'req_id': rid, 'section': sec, 'section_title': it['section_title'], 'group': it['group'], 'requirement_text': text, 'requirement_type': typ,
                 'verdict': v, 'feature_db_ids': '; '.join(exp[0]), 'fully_covering_rows': '; '.join(full), 'partial_rows': '; '.join(part), 'fr_ids': '; '.join(exp[1]),
                 'test_case_ids_existing': '; '.join(exp[2][:12]) + (' …' if len(exp[2]) > 12 else ''), 'test_case_ids_proposed': '; '.join(tcs),
                 'rules_or_deliverables': refs if typ in ('RULE', 'RES', 'PROC', 'CTX') or rules else '; '.join(rules), 'registry_ids': reg_ref,
                 'proposal_id': SID.get(prop, ''), 'proposal_key': prop, 'code_state_on_branches': CODE.get(prop, ''), 'release_existing': '; '.join(exp[3]), 'release_d105': rel or '',
                 'gap_note': note})
# ---- review D105 M-7: registry_ids for list items whose registry rows exist
def _norm(x):
    return re.sub(r'[^a-z0-9 ]', ' ', x.lower().replace('.torrent', 'torrent')).split()
def _idof(r):
    return r[next(iter(r))]
def _find(regs, text, manual=None):
    t = text.strip().rstrip('.')
    if manual and t in manual:
        return manual[t]
    tw = _norm(t)
    best = []
    for reg in regs:
        for r in REG.get(reg, []):
            nw = _norm(r['name'])
            if not nw or not tw:
                continue
            if nw[:len(tw)] == tw or tw[:len(nw)] == nw or ' '.join(tw) in ' '.join(nw):
                best.append(_idof(r))
        if best:
            return '; '.join(best[:4])
    return ''
M7 = {'6.': (['MASTER_BROWSER_RESOURCE_REGISTRY.csv'], {'HTML5 video elements': 'BRR-001; BRR-003', 'HTML5 audio elements': 'BRR-002; BRR-003', 'Dynamic player configurations': 'BRR-004; BRR-017'}),
      '3.16': (['MASTER_FORMAT_REGISTRY.csv', 'MASTER_SPECIALIZED_FORMAT_REGISTRY.csv'], {}),
      '11.': (['MASTER_FORMAT_REGISTRY.csv', 'MASTER_SPECIALIZED_FORMAT_REGISTRY.csv'], {'Image sequences': 'FMT-0432; SPC-021', 'RAW camera files': 'SPC-021', 'Digital image formats': 'SPC-021',
              'Vector graphics': 'SPC-021', 'Design files': 'SPC-007; SPC-021', 'Scientific arrays and datasets': 'SPC-008'}),
      '8.': (['MASTER_PROTOCOL_REGISTRY.csv', 'MASTER_MANIFEST_REGISTRY.csv'], {'Hybrid torrents': 'PRT-026', 'Magnet links': 'PRT-079', '.torrent files': 'PRT-025; MAN (BitTorrent metainfo)', 'Multi-file torrents': 'PRT-025'}),
      '7.3': ([], {}),
      '5.': (['MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv', 'MASTER_MANIFEST_REGISTRY.csv', 'MASTER_MEDIA_SEGMENT_REGISTRY.csv'], {}),
      '3.': (['MASTER_FORMAT_REGISTRY.csv', 'MASTER_MEDIA_SEGMENT_REGISTRY.csv', 'MASTER_ARCHIVE_REGISTRY.csv'], {})}
if 'MASTER_BROWSER_RESOURCE_REGISTRY.csv' not in REG:
    REG['MASTER_BROWSER_RESOURCE_REGISTRY.csv'] = rcsv(M + 'MASTER_BROWSER_RESOURCE_REGISTRY.csv')
for _n in ('MASTER_SPECIALIZED_FORMAT_REGISTRY.csv', 'MASTER_MANIFEST_REGISTRY.csv', 'MASTER_MEDIA_SEGMENT_REGISTRY.csv', 'MASTER_ARCHIVE_REGISTRY.csv', 'MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv', 'MASTER_DRM_REGISTRY.csv', 'MASTER_ENCRYPTION_REGISTRY.csv'):
    REG.setdefault(_n, rcsv(M + _n))
_MAN_BT = next((r['manifest_id'] for r in REG['MASTER_MANIFEST_REGISTRY.csv'] if r['name'] == 'BitTorrent metainfo'), '')
M7[('8.')][1]['.torrent files'] = 'PRT-025; ' + _MAN_BT
_ALL_DRM = 'DRM-001…DRM-%03d (column metadata_signals)' % len(REG['MASTER_DRM_REGISTRY.csv'])
_ENC_ALL = 'ENC-001…ENC-%03d' % len(REG['MASTER_ENCRYPTION_REGISTRY.csv'])
M7['7.3'][1].update({'PSSH': _ALL_DRM, 'KID': _ENC_ALL + '; ' + _ALL_DRM, 'ContentProtection': _ALL_DRM + '; MAN (DASH MPD)', 'Initialization Data': _ALL_DRM, 'Encryption Scheme': _ENC_ALL,
                     'License Server Configuration': _ALL_DRM, 'License Request Metadata': _ALL_DRM, 'License Response Metadata': _ALL_DRM, 'Key Rotation Metadata': _ENC_ALL + '; ' + _ALL_DRM,
                     'DRM System Identifiers': _ALL_DRM + ' (column system_id_uuid)', 'Encryption Signaling': _ENC_ALL})
for r in rows:
    if r['registry_ids'] or r['requirement_type'] not in ('FEAT', 'LIST'):
        continue
    key = next((k for k in ('7.3', '3.16', '6.', '8.', '11.', '5.', '3.') if r['section'].startswith(k) or r['section'] == k.rstrip('.')), None)
    if not key:
        continue
    regs, man = M7[key]
    ids = _find(regs, r['requirement_text'], man)
    if ids:
        r['registry_ids'] = ids
        r['gap_note'] = (r['gap_note'] + ' | ' if r['gap_note'] else '') + 'registry_ids filled by review D105 M-7'
_PARTIAL_REPORTS = {'MASTER_DRM_TEST_REPORT.xlsx': 'produced JVM-ONLY (review D105 M-5); §19.6 lab rows NOT RUN until the R4 DRM lab exists',
                    'MASTER_REGRESSION_TEST_REPORT.xlsx': 'produced PARTIAL from main run 44467087826 (review D105 M-5); :discovery, emulator and device suites NOT RUN'}
for r in rows:
    for f, why in _PARTIAL_REPORTS.items():
        if r['rules_or_deliverables'].strip() == f and r['verdict'] == 'COVERED':
            CNT['COVERED'] -= 1; CNT['PARTIAL'] += 1
            r['verdict'] = 'PARTIAL'; r['gap_note'] = (r['gap_note'] + ' | ' if r['gap_note'] else '') + why
for r in rows:
    if r['req_id'] == '§11.1-05' and not r['proposal_id']:
        r['gap_note'] = (r['gap_note'] + ' | ' if r['gap_note'] else '') + 'backlog: row for the FMT "Image sequence (numbered frames)" in Implementation_Backlog_D105.csv (review D105 M-7)'
GCOLS = ['req_id', 'section', 'section_title', 'group', 'requirement_text', 'requirement_type', 'verdict', 'feature_db_ids', 'fully_covering_rows', 'partial_rows', 'fr_ids',
         'test_case_ids_existing', 'test_case_ids_proposed', 'rules_or_deliverables', 'registry_ids', 'proposal_id', 'proposal_key', 'code_state_on_branches', 'release_existing', 'release_d105', 'gap_note']
wcsv(M + 'Directive_Gap_Analysis.csv', rows, GCOLS)

# proposed release changes (existing rows whose release conflicts with D-105 placement)
CHG = [('R-0083', 'R1a', 'D-105 (a): identification independent of extension in R1a'), ('R-0082', 'R1a', 'D-105 (a): magic-byte engine core in R1a (long-tail rule packs stay R3 via proposal)'),
       ('R-0086', 'R1a', 'D-105 (a): MIME sniffing on first bytes is part of the R1a core'), ('R-0090', 'R1a', 'D-105 (a): MP4/WebM/MP3 container sniffing is part of the R1a core'),
       ('R-0087', 'R1a', 'D-105 (a); the R1a engine already has the HTML/captive-portal guard (JVM-tested)'), ('R-0018', 'R1a', 'D-105 (a): Content-Type analysis in R1a'),
       ('R-0015', 'R1a', 'D-105 (a): Content-Disposition parsing in R1a (implemented and JVM-tested in r1a-engine)'), ('B-0425', 'R1b', 'D-105 (b): 7-class DRM classification in R1b'),
       ('B-0301', 'R1b', 'D-105 (b): §5.3–§5.4 manifest analysis and quality selection in R1b'), ('B-0300', 'R1b', 'D-105 (b): quality / codec / container presets for stream capture'),
       ('B-0363', 'R1b', 'D-105 (b): Smooth Streaming detection in R1b (retrieval stays R3)'), ('B-0388', 'R1b', 'D-105 (b): HDS detection in R1b (retrieval stays unscheduled)'),
       ('B-0304', 'R1b', 'D-105 (b): output container chosen by codec'), ('B-0349', 'R2a', 'Media_Acquisition_Specification P-3: subtitle listing once HLS/DASH parsing exists'),
       ('B-0350', 'R2a', 'MAS P-3; Directive §3.7 language identification'), ('FDM-0155', 'R1a', 'SHA-512 already implemented in r1a-engine Checksums.kt (JVM-tested)')]
chg_rows = []
for i, new, why in CHG:
    r = FPI[i]
    chg_rows.append({'our_id': i, 'feature_en': r['feature_en'], 'fr_id': r['fr_id'], 'current_release_phase': r['release_phase'], 'current_priority': r['priority'], 'proposed_release': new, 'reason': why,
                     'note': 'proposal only; the Feature_Prioritization.csv owner (PR) applies it after a Board ruling; whole-FR moves must respect the R2a/R2b no-split rule (Development_Roadmap §3)'})
wcsv(M + 'proposed_release_changes_D105.csv', chg_rows, ['our_id', 'feature_en', 'fr_id', 'current_release_phase', 'current_priority', 'proposed_release', 'reason', 'note'])

json.dump({'verdicts': CNT, 'items': len(rows), 'proposals': len(prop_rows), 'tests': len(tc_rows), 'first_S': prop_rows[0]['id'], 'last_S': prop_rows[-1]['id'], 'first_TC': tc_rows[0]['test_case_id'], 'last_TC': tc_rows[-1]['test_case_id'],
           'by_type': collections.Counter((r['requirement_type'], r['verdict']) for r in rows).most_common()}, open(M + 'tools/_gap_state.json', 'w'), indent=1, default=str)
print(len(rows), CNT, len(prop_rows), len(tc_rows), prop_rows[0]['id'], prop_rows[-1]['id'], tc_rows[0]['test_case_id'], tc_rows[-1]['test_case_id'])
print(collections.Counter((r['requirement_type'], r['verdict']) for r in rows).most_common())
