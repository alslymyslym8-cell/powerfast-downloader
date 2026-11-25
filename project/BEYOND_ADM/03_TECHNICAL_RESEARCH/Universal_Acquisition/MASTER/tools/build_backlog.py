# -*- coding: utf-8 -*-
"""Implementation_Backlog_D105.csv — every capability from the registries and the proposals (Directive §23).
Rows are never deleted: a capability that cannot be implemented keeps a row with the six §23 answers."""
import re, os, sys, collections
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import *

def R(n): return rcsv(M + n)
props = R('proposed_staging_rows_D105.csv')
gap = R('Directive_Gap_Analysis.csv')
gap_by_prop = collections.defaultdict(list)
for g in gap:
    if g['proposal_id']:
        gap_by_prop[g['proposal_id']].append(g['req_id'])

def relc(s):
    s = (s or '').strip()
    for k in ('R1a', 'R1b', 'R2a', 'R2b', 'R3', 'R4', 'R5'):
        if s.startswith(k):
            return k
    if s.startswith('R2'):
        return 'R2a'
    return 'Unscheduled'

SIX = {
 'drm': ('Commercial DRM protects the content; downloading it would require the content key, which only a licensed CDM receives', 'Law and project rules: NFR-LEG-01, NFR-LEG-03, Circumvention_Exclusions §3 (B-0428, B-0429 EXCLUDED), D-105 (d)', 'Yes — system ID, PSSH, KIDs and scheme are detected and the source is classified "DRM protected / Requires license"', 'No legitimate library downloads DRM content; licensed player SDKs only play it under a rights-holder agreement (B-0430)', 'Open the content in the service\'s own app or use the service\'s licensed offline mode', 'Only through a licensed integration agreed with the rights holder; never by decryption'),
 'ebookdrm': ('The publication is DRM-protected (ADEPT, LCP, Kindle, Audible)', 'NFR-LEG-01; Circumvention_Exclusions §3', 'Yes — protection markers (encryption.xml, license.lcpl, adrm atom, DRM flag) are detected', 'None for decryption; licensed reader SDKs (e.g. Readium LCP with a licence) only open it for reading', 'Hand the file to the user\'s licensed reader app', 'Only as a hand-off to a licensed reader'),
 'disc': ('Disc protection (CSS, AACS/BD+) is an access control', 'NFR-LEG-03; Research_Standards §8', 'Yes — protected structure is detected', 'None legitimate', 'Use the publisher\'s digital copy service', 'No'),
 'excluded': ('Recorded as circumvention (class (a)) by the project', 'Circumvention_Exclusions.md §3; D-082 (2)', 'Yes — detected and refused', 'None', 'Use the unprotected variant the service offers to the same session, if any (B-0426 boundary)', 'No'),
 'hardware': ('Needs hardware that Android phones do not have (PTP clock, 10/25 GbE multicast NIC)', 'Requires Specialized Hardware (§22)', 'Yes — SDP / URL identification', 'No Android library; broadcast SDKs are desktop/server only [K]', 'A broadcast gateway converts the feed to SRT or HLS, which the app can record', 'Only on specialised Android TV / industrial devices'),
 'proprietary': ('Proprietary protocol available only through a licensed vendor SDK', 'Requires External Dependency (§22); licence terms not read', 'Yes — URL scheme / mDNS service type identification', 'Vendor SDK if licensed (Android availability NOT INVESTIGATED)', 'Vendor gateway that re-publishes as SRT/RTMP/HLS', 'Yes, if a licence and an Android SDK are obtained'),
 'transport_codec': ('Bluetooth transport codec, never stored inside downloaded files', 'Not an acquisition capability (N/A)', 'Not applicable — files carry the source codec, not aptX/LDAC', 'n/a', 'n/a', 'n/a (recorded so the directive item is not silently dropped)'),
 'unsafe': ('No memory-safe decoder; the reference decoder had a remote-code-execution flaw (unacev2 CVE-2018-20250 [K])', '§16 malicious-file precautions', 'Yes — signature **ACE** identified', 'None verified safe', 'User extracts on a desktop tool of their choice', 'If a maintained, memory-safe decoder appears'),
 'webrtc': ('WebRTC media uses per-session DTLS-SRTP keys inside the page; there is no file or URL to acquire', '§4.5 last rule (real-time ≠ file download)', 'Yes — RTCPeerConnection use is detectable by script hook', 'A WebRTC stack (libwebrtc via GetStream/webrtc-android, Apache-2.0) only for the app\'s own sessions', 'WHEP egress endpoints published by the stream owner can be recorded (R4+)', 'Only for own/authorised WHEP sessions'),
 'nolib': ('No maintained Android/JVM client library was verified', 'Missing dependency (§22 Requires External Dependency)', 'Yes — URL scheme / port identification', 'see registry candidate column', 'Use another protocol offered by the same server (SMB, SFTP, HTTP)', 'Yes if a maintained client appears or is written'),
 'gpl': ('The only implementations are GPL, which the closed core cannot link (SA DR7, D-076)', 'Licence (NFR-COMP-08)', 'Yes', 'A clean-room permissive implementation would be needed', 'Use SFTP / HTTP alternatives or the separate GPL pack model (ADR-009) after counsel', 'Yes with a clean-room implementation'),
 'nodecoder': ('Downloading and remuxing work for any codec, but conversion/playback needs a decoder that Android does not provide', 'No platform decoder on the AND page (SRC-01007)', 'Yes — codec identified from CODECS strings / sample entries', 'LGPL FFmpeg decoders where FFmpeg has one (ADR-011) [K]', 'Keep the original stream; remux only', 'Yes when a decoder is integrated (R2a LGPL FFmpeg module)'),
 'nosig': ('Headerless data: no signature exists', 'Format design', 'Partly — only by context (companion files, manifest, size heuristics), confidence Low', 'n/a', 'Ask the user to confirm the type', 'No signature will appear; context rules only'),
 'legacy': ('Legacy, low-value technology without a maintained Android path', 'Value vs maintenance (§23 factors 1, 7)', 'Yes', 'LGPL FFmpeg demuxers for some legacy containers [K]', 'Convert on a desktop tool', 'Feasible later if demand appears'),
 'external_node': ('Needs a full network node or a non-JVM runtime', 'Requires External Dependency', 'Yes — key/URL scheme identification', 'Gateway services where they exist', 'Use an HTTP gateway', 'Possible later'),
}

def six_for(name, status, workflow='', note='', cat=''):
    n = name.lower()
    if 'aptx' in n or 'ldac' in n:
        return SIX['transport_codec']
    if 'rtmpe' in n:
        return SIX['excluded']
    if any(k in n for k in ('adept', 'readium lcp', 'kindle', 'audible', 'fairplay (itunes')):
        return SIX['ebookdrm']
    if 'css' in n or 'aacs' in n:
        return SIX['disc']
    if status == 'Protected / Not Downloadable' or cat == 'drm':
        return SIX['drm']
    if 'smpte st 2110' in n or status == 'Requires Specialized Hardware':
        return SIX['hardware']
    if 'zixi' in n or n.startswith('ndi'):
        return SIX['proprietary']
    if n.startswith('ace'):
        return SIX['unsafe']
    if n.startswith('webrtc') or 'whip' in n:
        return SIX['webrtc']
    if any(k in n for k in ('afp', 'nfs')):
        return SIX['nolib']
    if 'rsync' in n or 'par2' in n:
        return SIX['gpl']
    if 'hyphanet' in n or 'hypercore' in n or 'syncthing' in n:
        return SIX['external_node']
    if 'raw yuv' in n or 'brotli' in n or 'lzma2' in n:
        return SIX['nosig']
    return None

rows = []
def add(cap, src, ctype, status, rel, pri, deps, blockers, fids, frs, tcs, dref, name_for_six, cat='', workflow=''):
    six = six_for(name_for_six, status, workflow, '', cat)
    impl = 'No (see §23 answers)' if six and six[0] and not six[0].startswith('Downloading and remuxing') and six is not SIX['transport_codec'] else ('Partly (see §23 answers)' if six else 'Yes (planned)')
    if six is SIX['transport_codec']:
        impl = 'Not applicable'
    if status.startswith('Partially'):
        impl = 'Yes (in progress; JVM-tested)'
    rows.append({'backlog_id': 'BL-%05d' % (len(rows) + 1), 'capability': cap, 'source_id': src, 'capability_type': ctype, 'current_status_s22': status, 'release': rel, 'priority': pri,
                 'priority_basis_s23': 'user value, feasibility, Android compatibility, security, stability, dependency complexity, maintenance, performance, testability — summarised in the priority (P0 highest); D-105 placement for release',
                 'dependencies': deps, 'blockers': blockers, 'implementable': impl,
                 'why_cannot_be_implemented': six[0] if six else '', 'what_prevents_it': six[1] if six else '', 'detection_still_possible': six[2] if six else '',
                 'alternative_library': six[3] if six else '', 'alternative_workflow': six[4] if six else '', 'future_feasible': six[5] if six else '',
                 'feature_db_ids': fids, 'fr_ids': frs, 'test_case_ids': tcs, 'directive_ref': dref, 'never_delete': 'yes (Directive §23)'})

BLOCK = {'R1b': 'spikes S3 (torrent wrapper) / S5 (WebView capture) per module; R1b CI green', 'R1a': ':discovery module (in development by another agent) and R1a exit tests', 'R2a': 'R1a/R1b shipped; S11 Media3 coverage for processing rows', 'R2b': 'R2a FR-305 done (Roadmap §3)',
         'R3': 'library choice ADRs (SA §11 L-18 archive library etc.)', 'R4': 'Extractor Pack S4/S12 (counsel) where relevant; app registrations for cloud APIs', 'R5': '—', 'Unscheduled': 'not scheduled; see §23 answers'}
# proposals first (they are the NEW capabilities)
for p in props:
    rel = relc(p['release'])
    add(p['feature_en'], p['id'] + ' (' + p['staging_id'] + ')', 'new capability (proposed row)', 'Unsupported', rel, p['priority'], p['impl'] + '; ' + (p['safety'] or ''), BLOCK.get(rel, '') + '; Board acceptance of the proposed row',
        '', '', '', ', '.join(gap_by_prop.get(p['id'], [])[:15]) + (' …' if len(gap_by_prop.get(p['id'], [])) > 15 else ''), p['feature_en'], workflow='')
# registries
def reg(name, idc, ctype_fn, namecol='name', cat=''):
    for r in R(name):
        st = r.get('overall_status') or r.get('detection_support') or 'Unsupported'
        rel = relc(r.get('release', ''))
        deps = r.get('required_dependencies') or r.get('licence_of_candidate_library') or ''
        add(ctype_fn(r), r[idc], name.replace('MASTER_', '').replace('.csv', '').lower(), st, rel, r.get('implementation_priority', ''), deps[:300], BLOCK.get(rel, ''),
            r.get('feature_db_ids', ''), r.get('fr_ids', ''), r.get('test_case_ids', '')[:200], r.get('directive_ref', ''), r[namecol], cat=cat, workflow=r.get('acquisition_workflow', ''))
reg('MASTER_FORMAT_REGISTRY.csv', 'format_id', lambda r: 'Identify (signature/extension/MIME) and validate: ' + r['name'])
reg('MASTER_MEDIA_CONTAINER_REGISTRY.csv', 'container_id', lambda r: 'Inspect and remux container: ' + r['name'])
reg('MASTER_VIDEO_CODEC_REGISTRY.csv', 'video_codec_id', lambda r: 'Identify codec and keep/remux (transcode only with decoder): ' + r['name'])
reg('MASTER_AUDIO_CODEC_REGISTRY.csv', 'audio_codec_id', lambda r: 'Identify codec and keep/remux (transcode only with decoder): ' + r['name'])
reg('MASTER_PROTOCOL_REGISTRY.csv', 'protocol_id', lambda r: 'Transfer protocol adapter: ' + r['name'])
reg('MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv', 'streaming_id', lambda r: ('Record (real-time workflow): ' if 'recording' in r['acquisition_workflow'] else 'Detect, analyse and retrieve: ') + r['name'])
reg('MASTER_MANIFEST_REGISTRY.csv', 'manifest_id', lambda r: 'Parse and analyse manifest: ' + r['name'])
reg('MASTER_MEDIA_SEGMENT_REGISTRY.csv', 'segment_id', lambda r: 'Handle segment representation: ' + r['name'])
reg('MASTER_BROWSER_RESOURCE_REGISTRY.csv', 'browser_resource_id', lambda r: 'Detect and correlate browser resource: ' + r['name'])
reg('MASTER_ENCRYPTION_REGISTRY.csv', 'encryption_id', lambda r: 'Identify and classify encryption: ' + r['name'])
reg('MASTER_DRM_REGISTRY.csv', 'drm_id', lambda r: 'Detect and classify DRM system (no circumvention): ' + r['name'], cat='drm')
reg('MASTER_ARCHIVE_REGISTRY.csv', 'archive_id', lambda r: 'Identify and safely extract archive: ' + r['name'])
reg('MASTER_SPECIALIZED_FORMAT_REGISTRY.csv', 'specialized_id', lambda r: 'Specialised adapter: ' + r['name'])
reg('MASTER_ADAPTER_REGISTRY.csv', 'adapter_id', lambda r: 'Build adapter / engine: ' + r['name'])
# DRM: Clear Key rows are lab items, not protected
for r in rows:
    if r['source_id'].startswith('DRM-') and 'Clear Key' in r['capability']:
        for k in ('why_cannot_be_implemented', 'what_prevents_it', 'detection_still_possible', 'alternative_library', 'alternative_workflow', 'future_feasible'):
            r[k] = ''
        r['implementable'] = 'Yes (authorized lab only, R4; product build classifies only)'
vrows = {r['video_codec_id']: r for r in R('MASTER_VIDEO_CODEC_REGISTRY.csv')}
arows = {r['audio_codec_id']: r for r in R('MASTER_AUDIO_CODEC_REGISTRY.csv')}
for r in rows:
    src = vrows.get(r['source_id']) or arows.get(r['source_id'])
    if src and ('Not listed' in src.get('android_decoder_encoder', '') or not src.get('android_decoder_encoder')) and r['implementable'].startswith('Yes'):
        six = SIX['nodecoder']
        for k, v in zip(('why_cannot_be_implemented', 'what_prevents_it', 'detection_still_possible', 'alternative_library', 'alternative_workflow', 'future_feasible'), six):
            r[k] = v
        r['implementable'] = 'Partly (download/remux yes; conversion needs a decoder)'
# ---- review D105 H-3: class (a) circumvention IDs never sit in a planned row (D-082 (2); Circumvention_Exclusions.md l.51-54, l.81-90)
EXCL_A = ['A-0428', 'A-0431', 'A-0439', 'B-0709']
LEGAL_C = ['A-0429', 'A-0430', 'A-0432', 'A-0433', 'A-0434', 'A-0435', 'A-0436', 'A-0437', 'A-0438', 'B-0710']
NOT_SCHED_LEGAL = 'Not scheduled — legal review required before scheduling'
for r in list(rows):
    ids = [x for x in r['feature_db_ids'].split('; ') if x]
    a = [x for x in ids if x in EXCL_A]
    if not a:
        continue
    rest = [x for x in ids if x not in EXCL_A]
    ex = dict(r)
    ex.update({'backlog_id': 'BL-%05d' % (len(rows) + 1), 'capability': r['capability'] + ' — class (a) parts (%s): EXCLUDED, never product functionality' % ', '.join(a),
               'current_status_s22': 'Unsupported', 'release': 'Not scheduled', 'priority': 'EXCLUDED (access-control circumvention)', 'implementable': 'No (see §23 answers)',
               'why_cannot_be_implemented': 'Unlocking hoster links through a debrid service, or decrypting link containers through a provider, defeats the hoster\'s access control (class (a))',
               'what_prevents_it': 'Circumvention_Exclusions.md §3 (l.51-54); D-082 (2): class (a) can never be product functionality',
               'detection_still_possible': 'Yes — classify and refuse (the link is identified as a hoster/debrid link and the refusal is explained)',
               'alternative_library': 'None', 'alternative_workflow': 'Download from the hoster with the user\'s own account through the normal HTTP engine, within the hoster\'s terms',
               'future_feasible': 'No', 'feature_db_ids': '; '.join(a), 'fr_ids': r['fr_ids'], 'blockers': 'excluded by Board ruling', 'dependencies': 'none',
               'directive_ref': r['directive_ref'] + ' (split by review D105 H-3 from %s)' % r['backlog_id']})
    rows.append(ex)
    r['feature_db_ids'] = '; '.join(rest)
    r['capability'] = r['capability'] + ' — remaining parts (%s)' % ', '.join(rest) + ('; class (a) parts moved to %s' % ex['backlog_id'])
    if rest and all(x in LEGAL_C for x in rest):
        r['priority'] = NOT_SCHED_LEGAL; r['release'] = NOT_SCHED_LEGAL
        r['implementable'] = 'Not scheduled (class (c): legal review required before scheduling, D-082 (2) / D-091)'
        r['blockers'] = 'counsel review of each debrid service\'s terms and of the hoster-side effect; Board scheduling decision'
# review 2 R2-L4: every backlog row that carries a class (a) ID of Circumvention_Exclusions §3 uses the EXCLUDED pattern (B-0429 RTMPE: DRM circumvention)
for r in rows:
    if 'RTMPE' in r['capability'] and r['source_id'].startswith('STR-'):
        r['capability'] = 'Detect and refuse (EXCLUDED, never retrieved): RTMPE (encrypted RTMP)'
        r['priority'] = 'EXCLUDED (DRM circumvention)'; r['release'] = 'Not scheduled'; r['implementable'] = 'No (see §23 answers)'
        r['blockers'] = 'excluded by Board ruling (Circumvention_Exclusions §3 l.59, B-0429)'
# image sequences (review D105 M-7, §11.1-05)
_img = next((x for x in rows if x['capability'].endswith('Image sequence (numbered frames)')), None)
if _img:
    _img['directive_ref'] = (_img['directive_ref'] + '; ' if _img['directive_ref'] else '') + '§11.1-05 Image sequences'
BCOLS = ['backlog_id', 'capability', 'source_id', 'capability_type', 'current_status_s22', 'release', 'priority', 'priority_basis_s23', 'dependencies', 'blockers', 'implementable',
         'why_cannot_be_implemented', 'what_prevents_it', 'detection_still_possible', 'alternative_library', 'alternative_workflow', 'future_feasible',
         'feature_db_ids', 'fr_ids', 'test_case_ids', 'directive_ref', 'never_delete']
wcsv(M + 'Implementation_Backlog_D105.csv', rows, BCOLS)
c = collections.Counter(r['release'] for r in rows); s = collections.Counter(r['current_status_s22'] for r in rows); im = collections.Counter(r['implementable'].split(' (')[0] for r in rows)
print(len(rows), c, s, im)
