# -*- coding: utf-8 -*-
"""Builds the 17 master registries of Directive §20.1 (D-105 placement (c)).
Run: python3 -I build_registries.py   (reads project files and tools/src_snapshots; writes ../MASTER_*.csv)"""
import json, re, sys, os, collections
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import *
import data_formats, data_media, data_net, data_adapters, evidence as EV, align_apply
import align as AL0

S = M + 'tools/src_snapshots/'
TIKA = json.load(open(S + 'tika.json'))
MDB = json.load(open(S + 'mime-db.json'))
TIKA_ALIAS = {a: t for t, v in TIKA.items() for a in v['aliases']}
MP4RA = {r['code']: r for r in rcsv(S + 'mp4ra_sample-entries.csv')}
M3X_TXT = open(S + 'media3_extract.txt').read()
M3X_MIME = set(re.findall(r'"([a-z]+/[^"]+)"', M3X_TXT)) | {b + s for b, s in re.findall(r'BASE_TYPE_([A-Z]+) \+ "(/[^"]+)"', M3X_TXT)}
M3X_MIME = {m if '/' in m and not m.startswith('/') else m for m in M3X_MIME}
M3X_MIME = {(b.lower() + s) if s.startswith('/') else b for b, s in [(x.split('/')[0], x) for x in M3X_MIME]}
M3X_MIME = set()
for b, s in re.findall(r'BASE_TYPE_([A-Z]+) \+ "(/[^"]+)"', M3X_TXT):
    M3X_MIME.add(b.lower() + s)

SRC = {'tika': 'SRC-01001', 'mdb': 'SRC-01002', 'mp4ra': 'SRC-01003', 'm3x': 'SRC-01004', 'shaka': 'SRC-01005',
       'dif': 'SRC-01006', 'and': 'SRC-01007', 'exo': 'SRC-01008', 'difrepo': 'SRC-01009', 'ci': 'SRC-01010',
       'engine_src': 'SRC-01011', 'browser_src': 'SRC-01012'}
PROJ = {'stg': 'PENDING-SRC: 03_TECHNICAL_RESEARCH/Universal_Acquisition/Protocol_Transfer_Matrix_staging.csv',
        'mas': 'PENDING-SRC: 03_TECHNICAL_RESEARCH/Media_Processing/Media_Acquisition_Specification.md',
        'bcd': 'PENDING-SRC: 03_TECHNICAL_RESEARCH/Universal_Acquisition/Browser_Content_Detection_Architecture.md',
        'sa': 'PENDING-SRC: 09_SYSTEM_ARCHITECTURE/System_Architecture.md',
        'ce': 'PENDING-SRC: 07_FEASIBILITY/Circumvention_Exclusions.md'}

# ---------- licence sources (one SRC per library, verbatim LICENSE read) ----------
LIBS = []
lic = {l.split('|')[0]: l.strip().split('|') for l in open(S + 'lic_results.txt')}
meta = {l.split('|')[0]: l.strip().split('|') for l in open(S + 'meta_results.txt')}
for i, line in enumerate(open(S + 'repos.txt')):
    n, r = line.split()
    LIBS.append({'key': n, 'repo': r, 'src': 'SRC-%05d' % (1020 + i), 'commit': (meta.get(n) or ['', ''])[1],
                 'last_commit': (meta.get(n) + ['', '', ''])[2] if meta.get(n) else '', 'licence_file': (lic.get(n) or ['', '', '', ''])[3],
                 'licence_head': (lic.get(n) or ['', '', '', '', ''])[4] if len(lic.get(n) or []) > 4 else ''})
# review D105 M-3: full licence texts re-read and kept in src_snapshots/licences/ with SHA-256 (SHA256SUMS)
_SUMS = {}
for _l in open(S + 'licences/SHA256SUMS'):
    _h, _f = _l.split(None, 1); _SUMS[_f.strip()] = _h
LIC_FIX = {'bento4': 'Documents/LICENSE.txt', 'smbj': 'LICENSE_HEADER'}   # files found at re-read after the repo-root LICENSE returned 404
for l in LIBS:
    if not l['licence_file'] and l['key'] in LIC_FIX and (l['key'] + '.txt') in _SUMS:
        l['licence_file'] = LIC_FIX[l['key']]
    extra = [f for f in _SUMS if f.startswith(l['key'] + '_')]
    if (l['key'] + '.txt') in _SUMS and l['licence_file']:
        l['local_copy'] = '; '.join(['MASTER/tools/src_snapshots/licences/%s.txt' % l['key']] + ['MASTER/tools/src_snapshots/licences/' + f for f in extra])
        l['licence_sha256'] = '; '.join([_SUMS[l['key'] + '.txt']] + [_SUMS[f] for f in extra])
        l['licence_sha_short'] = '; '.join(h[:16] + '…' for h in l['licence_sha256'].split('; '))
    else:
        l['local_copy'] = 'none (not read)'; l['licence_sha256'] = ''
LIBSRC = {l['key']: l['src'] for l in LIBS}
LIB_PAT = [('okhttp', r'OkHttp'), ('media3', r'Media3'), ('libtorrent', r'libtorrent\b(?!4j)'), ('jlibtorrent', r'jlibtorrent'),
           ('libtorrent4j', r'libtorrent4j'), ('ffmpeg', r'FFmpeg'), ('commons-net', r'Commons Net'), ('sshj', r'sshj'),
           ('smbj', r'smbj'), ('jcifs-ng', r'jcifs'), ('sardine-android', r'sardine'), ('adblock-rust', r'adblock-rust'),
           ('appauth', r'AppAuth'), ('zxing', r'ZXing'), ('conscrypt', r'Conscrypt'), ('tus-java-client', r'tus-java'),
           ('commons-compress', r'Commons Compress'), ('xz-java', r'xz-java'), ('zstd-jni', r'zstd-jni'), ('junrar', r'junrar'),
           ('7zipjbinding', r'7-Zip-JBinding'), ('libarchive', r'libarchive'), ('tika', r'\bTika\b'), ('mime-db', r'mime-db'),
           ('file', r'libmagic'), ('metadata-extractor', r'metadata-extractor'), ('juniversalchardet', r'juniversalchardet'),
           ('yt-dlp', r'yt-dlp'), ('aria2', r'\baria2\b'), ('bento4', r'Bento4'), ('gpac', r'GPAC'), ('gstreamer', r'GStreamer'),
           ('curl', r'libcurl|\bcurl\b'), ('rclone', r'rclone'), ('shaka-player', r'Shaka Player'), ('shaka-packager', r'Shaka Packager'),
           ('libsrt', r'libsrt'), ('quickjs-ng', r'QuickJS'), ('chaquopy', r'Chaquopy'), ('mockwebserver', r'MockWebServer'),
           ('jhdf', r'jHDF'), ('netcdf-java', r'netcdf-java'), ('nom-tam-fits', r'nom-tam-fits'), ('dcm4che', r'dcm4che'), ('icu4j', r'ICU4J'),
           ('streamlink', r'Streamlink'), ('mediainfolib', r'MediaInfo')]
def lib_sources(text):
    out = []
    for k, p in LIB_PAT:
        if re.search(p, text or '', re.I):
            out.append(LIBSRC[k])
    return out

# ---------- helpers ----------
def tika_entry(m):
    m = m.split(';')[0].strip()
    if m in TIKA:
        return m, TIKA[m]
    if m in TIKA_ALIAS:
        return TIKA_ALIAS[m], TIKA[TIKA_ALIAS[m]]
    return None, None

def fmt_rule(r, depth=0):
    v = r['value']
    s = '%s@%s=%s' % (r['type'], r['offset'], v)
    if r.get('mask'):
        s += ' mask ' + r['mask']
    if r.get('and'):
        s += ' AND (' + ' | '.join(fmt_rule(x, depth + 1) for x in r['and'][:3]) + (' | …' if len(r['and']) > 3 else '') + ')'
    return s

def tika_sigs(m):
    k, e = tika_entry(m)
    if not e:
        return []
    out = []
    for mg in e['magic']:
        for r in mg['rules']:
            out.append((k, mg['priority'], fmt_rule(r)))
    return out

def mime_source(m):
    m = m.split(';')[0].strip()
    srcs = []
    if m in MDB:
        srcs.append('mime-db:' + MDB[m].get('source', 'unknown-source'))
    if m in TIKA or m in TIKA_ALIAS:
        srcs.append('Tika')
    if m in M3X_MIME:
        srcs.append('Media3')
    return srcs

def rel_code(s):
    s = s.strip()
    for k in ('R1a', 'R1b', 'R2a', 'R2b', 'R3', 'R4', 'R5'):
        if s.startswith(k):
            return k
    if s.startswith('R2'):
        return 'R2a'
    if s.startswith(('Unscheduled', 'Not scheduled')):
        return 'Unscheduled'
    return 'Unscheduled'

FID_RX = re.compile(r'\b(?:A|B|C|N|R|S|X|ADM|ODM|TDM|FDM|FLD|TTL)-\d{4}\b')
def fids_in(text):
    return [i for i in FID_RX.findall(text or '') if i in FPI]

def fdb_cols(ids):
    f, fr, tc, rel = expand(sorted(set(ids)))
    return {'feature_db_ids': '; '.join(f), 'fr_ids': '; '.join(fr), 'test_case_ids': '; '.join(tc[:25]) + (' (+%d more)' % (len(tc) - 25) if len(tc) > 25 else ''),
            'feature_db_releases': '; '.join(rel)}

COMMON_TAIL = ['release', 'implementation_priority', 'feature_db_ids', 'fr_ids', 'test_case_ids', 'feature_db_releases', 'android_notes',
               'licence_of_candidate_library', 'evidence_class', 'source_ids', 'last_verification_date', 'directive_ref', 'notes']
STATUS_COLS = ['detection_support', 'analysis_support', 'download_support', 'resume_support', 'processing_support', 'validation_support', 'overall_status', 'test_status', 'test_evidence']

NA = 'N/A'
UNS = 'Unsupported'
written = {}
ALIGNED = {}
def out(name, rows, cols):
    ALIGNED[name] = align_apply.apply(name, rows)
    cols = list(cols)
    if 'overall_status' in cols:   # review D105 M-1: every registry carries test_status + test_evidence next to its status
        i = cols.index('overall_status') + 1
        for c in ('test_status', 'test_evidence'):
            if c not in cols:
                cols.insert(i, c)
            i = cols.index(c) + 1
    for r in rows:
        r.setdefault('test_status', 'Not run'); r.setdefault('test_evidence', 'none')
        if not r['test_evidence']:
            r['test_evidence'] = 'none'
    align_apply.post(name, rows)
    n = wcsv(M + name, rows, cols)
    written[name] = n
    return n

# =====================================================================
# 1. FORMAT REGISTRY
# =====================================================================
CAT = {
 'VC': ('Video container', ['R-0090', 'R-0083', 'R-0082', 'B-0526', 'R-0102'], 'Media3 extractors (Apache-2.0) for inspection; optional LGPL FFmpeg module for containers Media3 lacks (ADR-011)', 'MASTER_MEDIA_CONTAINER_REGISTRY'),
 'AF': ('Audio format', ['R-0090', 'R-0083', 'R-0082', 'B-0307', 'R-0102'], 'Media3 extractors; LGPL FFmpeg decoders for codecs without platform decoder (EXO FFmpeg extension)', 'MASTER_MEDIA_CONTAINER_REGISTRY'),
 'MAN': ('Streaming playlist / manifest', ['R-0083'], 'own parsers; Media3 HLS/DASH/SS parsers optional (Apache-2.0)', 'MASTER_MANIFEST_REGISTRY'),
 'SEG': ('Media segment / elementary stream', ['R-0083', 'B-0359'], 'Media3 FragmentedMp4/Ts extractors', 'MASTER_MEDIA_SEGMENT_REGISTRY'),
 'SUB': ('Subtitle / caption', ['B-0349', 'B-0353', 'R-0099'], 'own text parsers (MAS SB-2); Media3 subtitle parsers', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'IMG': ('Image', ['R-0090', 'R-0083', 'R-0082', 'B-0457', 'R-0102'], 'platform ImageDecoder / BitmapFactory (AND image table)', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'RAW': ('Camera RAW', ['R-0083', 'R-0102', 'R-0100'], 'metadata-extractor (Apache-2.0) for EXIF/embedded preview', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'DOC': ('Document / office / data', ['R-0097', 'R-0083', 'R-0101'], 'ZIP/OLE2 container peeks (R-0084); no document renderer planned', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'EBK': ('Ebook / publication', ['R-0096', 'R-0083'], 'ZIP/PDB container peeks', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'ARC': ('Archive / compression', ['R-0089', 'R-0084', 'R-0083', 'B-0520', 'B-0108', 'B-0086'], 'Apache Commons Compress / libarchive / 7-Zip-JBinding (see ARCHIVE registry)', 'MASTER_ARCHIVE_REGISTRY'),
 'PKG': ('Installer / application package', ['R-0098', 'R-0083'], 'ZIP/PE/ELF/ar/cpio header parsers (own code)', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'DSK': ('Disk image / virtualization', ['R-0100', 'R-0083'], 'libarchive / 7-Zip-JBinding for ISO listing', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 '3D': ('3D / CAD / design', ['R-0094', 'R-0083'], 'none chosen', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'SCI': ('Scientific / research / medical data', ['R-0091', 'R-0092', 'R-0093', 'R-0083'], 'jHDF (MIT), netcdf-java (BSD-3), nom-tam-fits (public domain), dcm4che (MPL-1.1 tri-licence)', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'GAM': ('Game / multimedia asset', ['R-0100', 'R-0083'], 'none chosen', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'DB': ('Database / backup', ['R-0095', 'R-0083'], 'platform SQLite (read-only)', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'FNT': ('Font', ['R-0088', 'R-0083'], 'platform Typeface', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'FW': ('Firmware', ['R-0100', 'R-0083'], 'none', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'ELN': ('e-learning package', ['R-0084', 'R-0100'], 'ZIP + XML', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'GIS': ('Geo-spatial / GIS', ['R-0100', 'R-0083'], 'none chosen', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'MED': ('Medical / health data', ['R-0093', 'R-0083'], 'dcm4che (MPL-1.1 tri-licence)', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'PRS': ('Digital preservation / web archive', ['R-0101', 'R-0083'], 'own code', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
 'NVR': ('Surveillance / NVR export', ['R-0100', 'R-0083'], 'none (proprietary)', 'MASTER_SPECIALIZED_FORMAT_REGISTRY'),
}
EXTRA_FDB = {'mkv': ['B-0368'], 'mka': ['B-0368'], 'webm': ['B-0368'], 'ts': ['B-0369'], 'apk': ['B-0587', 'B-0588', 'B-0589'], 'aab': ['B-0588'],
             'apks': ['B-0588', 'B-0589'], 'xapk': ['B-0588', 'B-0589'], 'apkm': ['B-0588', 'B-0589'], 'html': ['R-0087'], 'htm': ['R-0087'],
             'm3u8': ['A-0156', 'B-0197'], 'mpd': ['A-0157', 'B-0197'], 'ism': ['B-0363'], 'ismc': ['B-0363'], 'f4m': ['B-0388'], 'm3u': ['A-0158'],
             'pls': ['A-0158'], 'xspf': ['A-0158'], 'torrent': ['A-0293', 'A-0395'], 'meta4': ['A-0178'], 'metalink': ['A-0178'], 'nzb': ['A-0194'],
             'mht': ['B-0476'], 'mhtml': ['B-0476'], 'cbz': ['B-0489'], 'parquet': ['R-0092'], 'hdf5': ['R-0091'], 'h5': ['R-0091'], 'zip': ['B-0109'],
             'par2': ['A-0196'], 'srt': ['B-0353'], 'vtt': ['B-0353'], 'emulecollection': ['A-0185']}
ADM551 = FPI['ADM-0551']['feature_en'].lower()
BROWSER_EXT = set('m3u8 mpd mp4 m4v webm mkv mov 3gp 3g2 flv avi wmv ogv mpg mpeg mp3 m4a aac ogg oga opus wav flac wma weba amr mka ts m4s m4f cmfv cmfa vtt srt ttml dfxp ass ssa sbv jpg jpeg png gif webp avif bmp svg heic'.split())
ANDROID_FMT = {  # from AND (SRC-01007) container/file columns
 'mp4': 'Android extractor + MediaMuxer (MPEG-4) (AND)', 'm4a': 'Android extractor (AND)', '3gp': 'Android extractor + muxer (AND)', 'mkv': 'Android extractor (.mkv, AND)',
 'webm': 'Android extractor + muxer (AND)', 'ts': 'Android extractor, not seekable (AND)', 'aac': 'ADTS extractor (ADIF not supported) (AND)', 'flac': 'Android decoder 3.1+ (AND)',
 'mp3': 'Android extractor (AND)', 'ogg': 'Android extractor (Vorbis/Opus) (AND)', 'wav': 'Android extractor (PCM) (AND)', 'amr': 'Android extractor + muxer (AND)',
 'mid': 'Android MIDI decoder (Type 0/1) (AND)', 'midi': 'Android MIDI decoder (AND)', 'jpg': 'ImageDecoder JPEG (AND)', 'jpeg': 'ImageDecoder JPEG (AND)', 'png': 'ImageDecoder PNG (AND)',
 'gif': 'ImageDecoder GIF (AND)', 'bmp': 'ImageDecoder BMP (AND)', 'webp': 'ImageDecoder WebP 4.0+ (AND)', 'heic': 'HEIF decoder 9+, device optional (AND)', 'heif': 'HEIF decoder 9+ (AND)',
 'avif': 'AVIF decoder 12+ (8-bit) (AND)'}

fmt_rows = []; FMT_BY_NAME = {}; EXT_MAP = collections.defaultdict(list); MIME_MAP = collections.defaultdict(list); SIG_ROWS = []
for i, f in enumerate(data_formats.parse(), 1):
    fid = 'FMT-%04d' % i
    cat_name, fdb_def, deps, rel_reg = CAT[f['cat']]
    mimes_ok, mimes_bad, msrc = [], [], set()
    for m in f['mimes']:
        s = mime_source(m)
        if s:
            mimes_ok.append(m); msrc.update(s)
        else:
            mimes_bad.append(m)
    sigs = []
    for m in mimes_ok:
        sigs += tika_sigs(m)
    # also Tika entries matched by glob when the MIME gave none
    if not sigs:
        for e in f['exts']:
            for t, v in TIKA.items():
                if ('*.' + e) in [g.lower() for g in v['globs']] and v['magic']:
                    sigs += tika_sigs(t)
            if sigs:
                break
    sig_txt = ' ; '.join('%s [%s, prio %s]' % (s[2], s[0], s[1]) for s in sigs[:6])
    sig_src = 'Tika (SRC-01001, class C)' if sigs else ('curated [K] (class F, unverified)' if f['sig'] and 'none' not in f['sig'].lower()[:5] else 'none')
    fall = f['sig']
    ev = []
    ev.append('signature %s' % ('C' if sigs else ('F [K]' if fall else '—')))
    ev.append('MIME %s' % ('C' if mimes_ok else ('—' if not f['mimes'] else 'F [K]')))
    ev.append('category/description F [K]')
    srcs = []
    if sigs: srcs.append(SRC['tika'])
    if any('mime-db' in s for s in msrc): srcs.append(SRC['mdb'])
    if 'Tika' in msrc and SRC['tika'] not in srcs: srcs.append(SRC['tika'])
    if 'Media3' in msrc: srcs.append(SRC['m3x'])
    ids = list(fdb_def)
    for e in f['exts']:
        ids += EXTRA_FDB.get(e, [])
        if re.search(r'\b%s\b' % re.escape(e), ADM551):
            ids.append('ADM-0551')
    ids = [x for x in ids if x in FPI]
    fd = fdb_cols(ids)
    # statuses
    det = UNS; test_st = 'Not run'; test_ev = ''
    in_browser = [e for e in f['exts'] if e in BROWSER_EXT]
    in_tested = [e for e in in_browser if e in AL0.BROWSER_EXT_TESTED]   # review 2 R2-M2: only extensions MediaClassifierTest names
    if in_tested and EV.green('r1b-browser'):
        det = 'Partially Supported'; test_st = EV.test_status('browser_classifier'); test_ev = EV.test_evidence('browser_classifier') + ' | MediaClassifierTest names .' + ', .'.join(in_tested)
        if len(in_tested) < len(in_browser):
            test_ev += '; in the code list but in no test: .' + ', .'.join(e for e in in_browser if e not in in_tested)
    elif in_browser and EV.green('r1b-browser'):
        test_ev = 'Extension(s) .%s are in the r1b-browser MediaClassifier code list but no test names them — not counted (review 2 R2-M2)' % ', .'.join(in_browser)
    elif in_browser:
        test_ev = 'Extension(s) %s are in the R1b browser MediaClassifier (pf-r1b-browser, %s); not counted: %s' % (', '.join(in_browser), EV.CI['r1b-browser'][1], EV.ci_ref('r1b-browser'))
    rel = 'R1a' if (sigs or f['cat'] in ('MAN',)) and f['cat'] not in ('NVR',) else 'R2a'
    if f['cat'] in ('SUB',) and not sigs:
        rel = 'R1b' if any(e in BROWSER_EXT for e in f['exts']) else 'R2a'
    pri = 'P0' if rel == 'R1a' and f['cat'] in ('VC', 'AF', 'MAN', 'SEG', 'ARC', 'IMG', 'DOC', 'PKG') else ('P1' if rel in ('R1a', 'R1b', 'R2a') else 'P2')
    enc = {'VC': 'may carry CENC/CBCS sample encryption (MP4/WebM) or CSS (VOB) — see ENCRYPTION/DRM registries', 'AF': 'may be DRM-protected (e.g. AAX, M4P)', 'ARC': 'optional archive encryption (see ENCRYPTION registry)',
           'DOC': 'optional document encryption (PDF, OOXML)', 'EBK': 'often DRM-protected (Kindle, ADEPT, LCP)', 'MAN': 'may signal encryption (EXT-X-KEY, ContentProtection)', 'SEG': 'may be AES-128 or CENC encrypted'}.get(f['cat'], NA)
    row = {'format_id': fid, 'name': f['name'], 'category': cat_name, 'subcategory': f['sub'], 'extensions': ' '.join(f['exts']),
           'mime_types': ', '.join(mimes_ok), 'mime_sources': '; '.join(sorted(msrc)), 'file_signatures': sig_txt or ('(fallback) ' + fall if fall else ''),
           'signature_source': sig_src, 'technical_specification': '', 'detection_method': 'signature first, then extension, then declared type (R-0083 order); confidence recorded' + ('; text heuristics (no binary signature)' if not sigs and ('none' in fall.lower() or 'text' in fall.lower()) else ''),
           'required_dependencies': deps, 'android_compatibility': '; '.join(ANDROID_FMT[e] for e in f['exts'] if e in ANDROID_FMT) or 'not listed on the Android supported-formats page (AND); handled as bytes',
           'authentication_requirements': NA, 'encryption_characteristics': enc,
           'detection_support': det, 'analysis_support': UNS, 'download_support': 'N/A (format-agnostic transfer; status per protocol in MASTER_PROTOCOL_REGISTRY)', 'resume_support': NA,
           'processing_support': UNS if f['cat'] in ('VC', 'AF', 'SUB', 'ARC', 'IMG', 'SEG') else NA, 'validation_support': UNS,
           'overall_status': det if det != UNS else UNS, 'test_status': test_st, 'test_evidence': test_ev,
           'known_limitations': '; '.join(x for x in [('MIME label(s) %s not found in Tika, mime-db or Media3 — not used for identification' % ', '.join(mimes_bad)) if mimes_bad else '',
                                                     'extension collides with other formats' if any(w in f['note'] for w in ('collides',)) else '',
                                                     'no binary signature: identification by structure/heuristics only, confidence Low' if (not sigs and fall.lower().startswith('none')) else ''] if x),
           'documentation_references': '; '.join([x for x in [('Tika ' + ', '.join(sorted({s[0] for s in sigs}))) if sigs else '', rel_reg] if x]),
           'related_registry_ids': rel_reg, 'release': rel, 'implementation_priority': pri,
           'android_notes': 'detection is pure JVM (no Android dependency, DR5); processing in :media process (SA §6)',
           'licence_of_candidate_library': deps, 'evidence_class': '; '.join(ev), 'source_ids': '; '.join(srcs) or 'none (model knowledge [K])',
           'last_verification_date': TODAY, 'directive_ref': f['note'].split(';')[0] if f['note'].startswith('DIR') else 'Addition (§17–§18)',
           'notes': f['note'] + (' | fallback signature (class F [K]): ' + fall if fall and sigs else '')}
    row.update(fd)
    fmt_rows.append(row); FMT_BY_NAME[f['name']] = row
    for e in f['exts']:
        EXT_MAP[e].append(fid)
    for m in mimes_ok:
        MIME_MAP[m.split(';')[0].strip()].append(fid)
    for k, prio, txt in sigs:
        SIG_ROWS.append((fid, k, prio, txt, 'C', SRC['tika']))
    if not sigs and fall and not fall.lower().startswith('none'):
        SIG_ROWS.append((fid, '', '', fall, 'F [K]', 'none (model knowledge)'))
FMT_COLS = ['format_id', 'name', 'category', 'subcategory', 'extensions', 'mime_types', 'mime_sources', 'file_signatures', 'signature_source', 'detection_method',
            'required_dependencies', 'android_compatibility', 'authentication_requirements', 'encryption_characteristics'] + STATUS_COLS + ['known_limitations', 'documentation_references', 'related_registry_ids'] + COMMON_TAIL
out('MASTER_FORMAT_REGISTRY.csv', fmt_rows, FMT_COLS)

# =====================================================================
# 2. EXTENSION REGISTRY (curated formats + every Tika glob + every mime-db extension)
# =====================================================================
ext_src = collections.defaultdict(set); ext_mimes = collections.defaultdict(set)
for t, v in TIKA.items():
    for g in v['globs']:
        if g.startswith('*.') and '*' not in g[2:] and '[' not in g:
            e = g[2:].lower(); ext_src[e].add('Tika'); ext_mimes[e].add(t)
for t, v in MDB.items():
    for e in v.get('extensions', []):
        ext_src[e.lower()].add('mime-db:' + v.get('source', '?')); ext_mimes[e.lower()].add(t)
for e in EXT_MAP:
    ext_src[e].add('curated')
DIR_EXT = set()
for f in data_formats.parse():
    if f['note'].startswith('DIR'):
        DIR_EXT.update(f['exts'])
ext_rows = []
for i, e in enumerate(sorted(ext_src), 1):
    fids = EXT_MAP.get(e, [])
    names = [fmt_rows[int(x[4:]) - 1]['name'] for x in fids]
    ms = sorted(ext_mimes.get(e, set()) | {m for x in fids for m in fmt_rows[int(x[4:]) - 1]['mime_types'].split(', ') if m})
    coll = len(set(fids)) > 1 or len({m.split('/')[0] for m in ms}) > 1
    det = 'Partially Supported' if (e in AL0.BROWSER_EXT_TESTED and EV.green('r1b-browser')) else UNS   # review 2 R2-M2
    srcs = []
    if 'Tika' in ext_src[e]: srcs.append(SRC['tika'])
    if any(s.startswith('mime-db') for s in ext_src[e]): srcs.append(SRC['mdb'])
    ids = []
    for x in fids:
        ids += fmt_rows[int(x[4:]) - 1]['feature_db_ids'].split('; ')
    ids = [x for x in ids if x]
    fd = fdb_cols(ids) if ids else {'feature_db_ids': 'R-0083 (generic layered detection)', 'fr_ids': 'FR-305', 'test_case_ids': '; '.join(sorted(TC_BY_TOKEN.get('FR-305', ()))), 'feature_db_releases': 'R2'}
    ext_rows.append({'extension_id': 'EXT-%05d' % i, 'extension': '.' + e, 'format_ids': '; '.join(fids), 'format_names': '; '.join(names), 'mime_types': ', '.join(ms[:8]) + (' …' if len(ms) > 8 else ''),
                     'collision': 'YES — extension alone is ambiguous; confirm by signature' if coll else 'no known collision in sources read',
                     'in_directive_list': 'yes' if e in DIR_EXT else 'no (addition from sources)', 'extension_sources': '; '.join(sorted(ext_src[e])),
                     'detection_method': 'extension is a hint only (Directive §2: identification independent of extension); weight below signature (R-0083)',
                     'detection_support': det, 'overall_status': det, 'test_status': EV.test_status('browser_classifier') if det != UNS else 'Not run',
                     'test_evidence': EV.test_evidence('browser_classifier') if det != UNS else '', 'release': 'R1a', 'implementation_priority': 'P0' if fids else 'P2',
                     'android_notes': 'pure JVM table; Android MimeTypeMap is not used as the source of truth [K]', 'licence_of_candidate_library': 'data from Apache Tika (Apache-2.0) and mime-db (MIT) — attribution required',
                     'evidence_class': 'C (verbatim data files)' if srcs else 'F [K]', 'source_ids': '; '.join(srcs) or 'none (curated [K])', 'last_verification_date': TODAY,
                     'directive_ref': '§3 (extension listed)' if e in DIR_EXT else '§17–§18 addition', 'notes': ''})
    ext_rows[-1].update(fd)
EXT_COLS = ['extension_id', 'extension', 'format_ids', 'format_names', 'mime_types', 'collision', 'in_directive_list', 'extension_sources', 'detection_method', 'detection_support', 'overall_status', 'test_status', 'test_evidence'] + COMMON_TAIL
out('MASTER_EXTENSION_REGISTRY.csv', ext_rows, EXT_COLS)

# =====================================================================
# 3. MIME TYPE REGISTRY (mime-db + Tika + Media3 + curated)
# =====================================================================
all_m = set(MDB) | set(TIKA) | set(TIKA_ALIAS) | M3X_MIME | set(MIME_MAP)
GENERIC = {'application/octet-stream', 'binary/octet-stream', 'application/binary', 'application/force-download', 'application/unknown', 'text/plain', 'application/x-download'}
mime_rows = []
MDB_LC = {k.lower(): v for k, v in MDB.items()}   # review D105 L-3: MIME types compare case-insensitively
for i, m in enumerate(sorted(all_m), 1):
    reg = MDB_LC.get(m.lower(), {}).get('source', '')
    regtxt = {'iana': 'IANA-registered (per mime-db)', 'apache': 'Apache httpd mime.types (not IANA)', 'nginx': 'nginx mime.types (not IANA)'}.get(reg, 'in mime-db (no source field; not IANA per mime-db)' if m.lower() in MDB_LC else 'not in mime-db')
    srcs = []
    if m.lower() in MDB_LC: srcs.append(SRC['mdb'])
    if m in TIKA or m in TIKA_ALIAS: srcs.append(SRC['tika'])
    if m in M3X_MIME: srcs.append(SRC['m3x'])
    exts = sorted(set(MDB.get(m, {}).get('extensions', [])) | {g[2:] for g in TIKA.get(m, {}).get('globs', []) if g.startswith('*.')})
    fids = MIME_MAP.get(m, [])
    t = TIKA.get(m) or TIKA.get(TIKA_ALIAS.get(m, ''), {})
    mime_rows.append({'mime_id': 'MIME-%05d' % i, 'mime_type': m, 'top_level_type': m.split('/')[0], 'registration_status': regtxt,
                      'aliases': ', '.join((t or {}).get('aliases', [])) if m in TIKA else ('alias of ' + TIKA_ALIAS[m] if m in TIKA_ALIAS else ''),
                      'parent_types': ', '.join((t or {}).get('parents', [])), 'extensions': ' '.join(exts[:12]), 'format_ids': '; '.join(fids),
                      'has_tika_magic': 'yes' if (t or {}).get('magic') else 'no', 'media3_constant': 'yes' if m in M3X_MIME else 'no',
                      'identification_weight': 'non-identifying generic type (ignored, BCD GENERIC set)' if m in GENERIC else 'hint (confirm by signature)',
                      'detection_support': 'Partially Supported' if (EV.green('r1b-browser') and m in ('application/vnd.apple.mpegurl', 'application/x-mpegurl', 'application/dash+xml', 'video/mp2t', 'text/vtt', 'application/ttml+xml', 'application/x-subrip')) else UNS,
                      'overall_status': UNS, 'release': 'R1a' if (fids or m in M3X_MIME) else 'R2a', 'implementation_priority': 'P0' if fids else 'P2',
                      'feature_db_ids': 'R-0083; ADM-0551; R-0018; S-0004' if fids else 'R-0083', 'fr_ids': 'FR-305; FR-246; FR-306', 'test_case_ids': '', 'feature_db_releases': '',
                      'android_notes': 'Android MimeTypeMap differs per version [K]; registry is the source of truth', 'licence_of_candidate_library': 'mime-db MIT; Tika Apache-2.0 (data reuse needs attribution)',
                      'evidence_class': 'C (verbatim data files)', 'source_ids': '; '.join(srcs), 'last_verification_date': TODAY,
                      'directive_ref': '§2.1 MIME type detection; §12.1 item 3', 'notes': (t or {}).get('comment', '') if m in TIKA else ''})
MIME_COLS = ['mime_id', 'mime_type', 'top_level_type', 'registration_status', 'aliases', 'parent_types', 'extensions', 'format_ids', 'has_tika_magic', 'media3_constant', 'identification_weight', 'detection_support', 'overall_status'] + COMMON_TAIL
out('MASTER_MIME_TYPE_REGISTRY.csv', mime_rows, MIME_COLS)

# =====================================================================
# 4. FILE SIGNATURE REGISTRY (every Tika magic rule + curated fallbacks)
# =====================================================================
fmt_by_tika = collections.defaultdict(list)
for fid, k, prio, txt, cls, src in SIG_ROWS:
    if k:
        fmt_by_tika[k].append(fid)
sig_rows = []; n = 0
for t, v in sorted(TIKA.items()):
    for mg in v['magic']:
        for r in mg['rules']:
            n += 1
            sig_rows.append({'signature_id': 'SIG-%05d' % n, 'mime_type': t, 'format_ids': '; '.join(sorted(set(fmt_by_tika.get(t, [])))), 'rule_type': r['type'] or 'string (Tika default when type is omitted)', 'offset': r['offset'],
                             'value': r['value'], 'mask': r.get('mask') or '', 'nested_and_rules': ' | '.join(fmt_rule(x) for x in r.get('and', [])),
                             'priority': mg['priority'], 'max_read_bytes_needed': '', 'description': v.get('comment', ''),
                             'detection_support': UNS, 'overall_status': UNS, 'test_status': 'Not applicable: this Tika rule is not shipped (the product ships the :discovery rules, SIG-01288 onward); reference data only',
                             'release': 'R1a', 'implementation_priority': 'P0' if t in fmt_by_tika else 'P2', 'evidence_class': 'C (Tika rule read verbatim)', 'source_ids': SRC['tika'],
                             'licence_of_candidate_library': 'Apache Tika tika-mimetypes.xml, Apache-2.0 (reuse with NOTICE)', 'last_verification_date': TODAY,
                             'directive_ref': '§2.1 magic bytes / binary signature identification', 'notes': '', 'feature_db_ids': 'R-0082; R-0083; R-0086', 'fr_ids': 'FR-305; FR-306'})
for fid, k, prio, txt, cls, src in SIG_ROWS:
    if not k:
        n += 1
        sig_rows.append({'signature_id': 'SIG-%05d' % n, 'mime_type': fmt_rows[int(fid[4:]) - 1]['mime_types'].split(', ')[0], 'format_ids': fid, 'rule_type': 'curated', 'offset': '', 'value': txt,
                         'priority': '', 'description': fmt_rows[int(fid[4:]) - 1]['name'], 'detection_support': UNS, 'overall_status': UNS,
                         'test_status': 'Not run', 'release': 'R2a', 'implementation_priority': 'P2', 'evidence_class': 'F [K] — must be verified against a primary specification before it is shipped (no fabricated identification, §2.2)',
                         'source_ids': 'none (model knowledge)', 'licence_of_candidate_library': 'n/a', 'last_verification_date': TODAY, 'directive_ref': '§2.1', 'notes': 'fallback for a format without a Tika magic rule',
                         'feature_db_ids': 'R-0082; R-0100', 'fr_ids': 'FR-306'})
def parse_curated(txt):
    """review D105 L-4: machine-readable form of a curated fallback text; returns (rule_type, offset, value) or None"""
    alts = []
    for a in txt.replace('[K]', '').split(' / '):
        a = re.sub(r'\(.*?\)', '', a).strip()
        m = re.fullmatch(r'((?:[0-9A-F]{2} )*[0-9A-F]{2})(?: [A-Za-z]+)?(?: at (\d+))?', a)
        if m:
            alts.append((m.group(2) or '0', m.group(1).replace(' ', ''))); continue
        m = re.fullmatch(r'([\x21-\x7e]{3,12}) at (\d+)', a)
        if m:
            alts.append((m.group(2), m.group(1).encode().hex().upper())); continue
        return None
    return ('curated hex (OFFSET:HEX, | = any)', ';'.join(o for o, _ in alts), ' | '.join('%s:%s' % (o, h) for o, h in alts)) if alts else None
for r in sig_rows:
    if r['rule_type'] == 'curated':
        pc = parse_curated(r['value'])
        r['notes'] = (r['notes'] + ' | ' if r['notes'] else '') + 'original text: ' + r['value']
        if pc:
            r['rule_type'], r['offset'], r['value'] = pc
            r['notes'] += ' (offset 0 assumed where the text names none)' if ' at ' not in r['notes'] else ''
        else:
            r['rule_type'] = 'curated free text (not machine-readable; offset not stated)'
for r in sig_rows:
    off = (r['offset'] or '').split(':')[-1].split(';')[-1]
    try:
        r['max_read_bytes_needed'] = str(int(off) + 64) if off else ''
    except ValueError:
        r['max_read_bytes_needed'] = ''
SIG_COLS = ['signature_id', 'mime_type', 'format_ids', 'rule_type', 'offset', 'value', 'mask', 'nested_and_rules', 'priority', 'max_read_bytes_needed', 'description', 'detection_support', 'overall_status', 'test_status',
            'release', 'implementation_priority', 'feature_db_ids', 'fr_ids', 'evidence_class', 'source_ids', 'licence_of_candidate_library', 'last_verification_date', 'directive_ref', 'notes']
out('MASTER_FILE_SIGNATURE_REGISTRY.csv', sig_rows, SIG_COLS)

# =====================================================================
# 5. MEDIA CONTAINER REGISTRY
# =====================================================================
con_rows = []
for i, c in enumerate(data_media.table(data_media.CONTAINERS, 7), 1):
    name, fname, m3, andr, codecs, remux, note = c
    fr = FMT_BY_NAME[fname]
    ids = fr['feature_db_ids'].split('; ') + ['B-0526', 'B-0376', 'B-0304']
    row = {'container_id': 'CON-%03d' % i, 'name': name, 'format_id': fr['format_id'], 'extensions': fr['extensions'], 'mime_types': fr['mime_types'], 'file_signatures': fr['file_signatures'][:200],
           'media3_extractor': m3, 'android_platform_support': andr, 'typical_codecs': codecs, 'remux_targets_without_transcoding': remux,
           'output_container_rule': 'choose output container by codec compatibility (Directive §5.5 last paragraph; D-105 (b)); never force MP4',
           'detection_support': fr['detection_support'], 'analysis_support': UNS, 'processing_support': UNS, 'validation_support': UNS, 'overall_status': 'Detection Only' if fr['detection_support'] == 'Partially Supported' else UNS,
           'test_status': fr['test_status'], 'test_evidence': fr['test_evidence'], 'known_limitations': note, 'release': 'R1b' if fname in ('MPEG-4 Part 14', 'ISO BMFF media segment', 'MPEG transport stream', 'Matroska video', 'WebM') else 'R2a',
           'implementation_priority': 'P0' if fname in ('MPEG-4 Part 14', 'ISO BMFF media segment', 'MPEG transport stream') else 'P1', 'android_notes': andr,
           'licence_of_candidate_library': 'Media3 Apache-2.0; LGPL FFmpeg for containers Media3 lacks', 'evidence_class': 'C (Media3 FileTypes/extractors, SRC-01004); D Low (AND/EXO pages); F for [K] items',
           'source_ids': '; '.join([SRC['m3x'], SRC['and'], SRC['exo']] + fr['source_ids'].split('; ')), 'last_verification_date': TODAY, 'directive_ref': '§3.1, §3.2, §5.5, §10', 'notes': ''}
    row.update(fdb_cols([x for x in ids if x in FPI]))
    con_rows.append(row)
CON_COLS = ['container_id', 'name', 'format_id', 'extensions', 'mime_types', 'file_signatures', 'media3_extractor', 'android_platform_support', 'typical_codecs', 'remux_targets_without_transcoding', 'output_container_rule',
            'detection_support', 'analysis_support', 'processing_support', 'validation_support', 'overall_status', 'test_status', 'test_evidence', 'known_limitations'] + COMMON_TAIL
out('MASTER_MEDIA_CONTAINER_REGISTRY.csv', con_rows, CON_COLS)

# =====================================================================
# 6/7. CODEC REGISTRIES (+ every MP4RA video/audio sample entry not yet covered)
# =====================================================================
def codec_rows(raw, kind, prefix, handler):
    rows = []; covered = set()
    for i, c in enumerate(data_media.table(raw, 7), 1):
        name, ids_, mkv, mime, andr, spec, note = c
        toks = re.findall(r'\b([A-Za-z0-9][A-Za-z0-9+.\-]{3})\b', ids_)
        verified = list(dict.fromkeys(t for t in toks if t in MP4RA))
        covered.update(verified)
        mkv_ok = mkv in M3X_TXT if mkv not in ('—', '') else False
        ev = []
        ev.append('MP4RA codes %s: A' % ', '.join(verified) if verified else 'identifiers F [K]')
        if mkv_ok: ev.append('Matroska CodecID C (Media3)')
        if mime and mime != '—' and mime.split(',')[0].strip() in M3X_MIME: ev.append('Media3 MIME C')
        ev.append('Android decoder D Low (AND page)' if 'AND' in andr or 'YES' in andr or 'Android' in andr else 'Android support F [K]')
        srcs = [SRC['mp4ra']] if verified else []
        if mkv_ok or (mime and mime.split(',')[0].strip() in M3X_MIME): srcs.append(SRC['m3x'])
        srcs += [SRC['and']] + ([SRC['exo']] if 'EXO' in andr else [])
        fdb = ['B-0300', 'B-0312'] if kind == 'video' else ['B-0300', 'B-0307']
        if 'HDR' in name or 'Dolby Vision' in name: fdb.append('B-0312')
        transport_only = 'transport codec' in note
        rows.append({prefix + '_id': '%s-%03d' % ('VCD' if kind == 'video' else 'ACD', i), 'name': name, 'codec_identifiers': ids_, 'mp4ra_verified_codes': ', '.join(verified),
                     'mp4ra_description': ' / '.join(MP4RA[t]['description'] for t in verified[:2]), 'matroska_codec_id': mkv, 'media3_mime': mime,
                     'android_decoder_encoder': andr, 'technical_specification': spec,
                     'detection_support': NA if transport_only else UNS, 'analysis_support': NA if transport_only else UNS,
                     'processing_support': NA if transport_only else UNS,
                     'processing_rule': 'remux keeps the bitstream (codec-agnostic); transcoding only with an available decoder+encoder (Directive §10: never imply conversion without a decoder)',
                     'overall_status': NA if transport_only else UNS, 'test_status': 'Not run', 'known_limitations': note if transport_only else '',
                     'release': 'Unscheduled' if transport_only else ('R1b' if any(k in name for k in ('H.264', 'HEVC', 'AV1', 'VP9', 'AAC-LC', 'Opus', 'MP3 (', 'AC-3', 'E-AC-3')) else 'R2a'),
                     'implementation_priority': 'P4' if transport_only else 'P1', 'android_notes': andr, 'licence_of_candidate_library': 'Media3 Apache-2.0 (parsing); platform MediaCodec; FFmpeg LGPL decoders optional',
                     'evidence_class': '; '.join(ev), 'source_ids': '; '.join(dict.fromkeys(srcs)), 'last_verification_date': TODAY,
                     'directive_ref': note.split(';')[0] if note.startswith('DIR') else 'Addition (§17)', 'notes': note})
        rows[-1].update(fdb_cols([x for x in fdb if x in FPI]))
    n = len(rows)
    for code, r in sorted(MP4RA.items()):
        if r['handler'] == handler and code not in covered:
            n += 1
            rows.append({prefix + '_id': '%s-%03d' % ('VCD' if kind == 'video' else 'ACD', n), 'name': r['description'], 'codec_identifiers': code, 'mp4ra_verified_codes': code,
                         'mp4ra_description': r['description'], 'technical_specification': r['specification'], 'detection_support': UNS, 'analysis_support': UNS, 'processing_support': UNS,
                         'processing_rule': 'record and preserve; remux only', 'overall_status': UNS, 'test_status': 'Not run', 'release': 'Unscheduled', 'implementation_priority': 'P3',
                         'licence_of_candidate_library': 'n/a', 'evidence_class': 'A (MP4RA registration read verbatim)', 'source_ids': SRC['mp4ra'], 'last_verification_date': TODAY,
                         'directive_ref': 'Addition (§17–§18: registered sample entry not in the directive list)', 'notes': 'MP4RA sample entry; ObjectType %s' % r['ObjectType'],
                         'feature_db_ids': '', 'fr_ids': '', 'test_case_ids': '', 'feature_db_releases': ''})
    return rows
CODEC_COLS = lambda p: [p + '_id', 'name', 'codec_identifiers', 'mp4ra_verified_codes', 'mp4ra_description', 'matroska_codec_id', 'media3_mime', 'android_decoder_encoder', 'technical_specification',
                        'detection_support', 'analysis_support', 'processing_support', 'processing_rule', 'overall_status', 'test_status', 'known_limitations'] + COMMON_TAIL
vrows = codec_rows(data_media.VIDEO_CODECS, 'video', 'video_codec', 'Video'); out('MASTER_VIDEO_CODEC_REGISTRY.csv', vrows, CODEC_COLS('video_codec'))
arows = codec_rows(data_media.AUDIO_CODECS, 'audio', 'audio_codec', 'Audio'); out('MASTER_AUDIO_CODEC_REGISTRY.csv', arows, CODEC_COLS('audio_codec'))

# =====================================================================
# 8. PROTOCOL REGISTRY (staging PRT-001..078 + PRT-079..)
# =====================================================================
stg = rcsv(P + '03_TECHNICAL_RESEARCH/Universal_Acquisition/Protocol_Transfer_Matrix_staging.csv')
CAP_BY_PRT = {'PRT-001': ['http_download', 'http_resume', 'retry', 'timeouts', 'captive_portal', 'rate_limit'], 'PRT-003': ['http2_policy'], 'PRT-078': ['socks5'], 'PRT-077': []}
DIR_PRT = {'PRT-001': '§4.1 HTTP/1.1, HTTPS', 'PRT-003': '§4.1 HTTP/2', 'PRT-004': '§4.1 HTTP/3', 'PRT-013': '§4.2 FTP', 'PRT-014': '§4.2 FTPS', 'PRT-016': '§4.2 SFTP', 'PRT-017': '§4.2 SCP',
           'PRT-018': '§4.1 WebDAV', 'PRT-019': '§4.2 SMB/CIFS', 'PRT-020': '§4.2 NFS', 'PRT-021': '§4.2 Rsync', 'PRT-025': '§4.3 BitTorrent', 'PRT-026': '§8.1 v2/hybrid', 'PRT-029': '§4.3 eD2k',
           'PRT-034': '§4.4 NNTP/Usenet', 'PRT-035': '§4.3 IPFS/IPNS', 'PRT-036': '§4.3 IPFS', 'PRT-037': '§4.3 IPFS', 'PRT-011': '§4.4 Metalink', 'PRT-012': '§4.4 Metalink'}
prot_rows = []
for r in stg:
    pid = r['protocol_id']
    caps = CAP_BY_PRT.get(pid, [])
    dl = EV.status(caps[0]) if caps else UNS
    rs = EV.status('http_resume') if pid == 'PRT-001' else (NA if pid in ('PRT-077', 'PRT-078') else UNS)
    ids = fids_in(r['notes'])
    row = {'protocol_id': pid, 'name': r['protocol_or_method'], 'category': 'Network transfer protocol', 'technical_specification': r['specification'], 'resource_identification': '',
           'android_compatibility': r['android_native_support'], 'implementation_options': r['implementation_options'], 'required_dependencies': r['candidate_libraries'],
           'authentication': r['authentication_methods'], 'connection_management': r['performance_notes'], 'resume': r['resume_support'], 'retry': 'engine retry policy (SA §7)' if pid in ('PRT-001', 'PRT-003') else '',
           'integrity_verification': '', 'parallel_transfer': r['parallel_transfer_support'], 'progress_reporting': 'bytes + segments (SA §8.2)' if pid in ('PRT-001', 'PRT-003') else '',
           'security': r['security_notes'], 'external_dependencies': r['requires_external_service'], 'limitations': r['limitations'],
           'detection_support': dl if caps else UNS, 'analysis_support': UNS, 'download_support': dl if pid not in ('PRT-077', 'PRT-078') else NA,
           'resume_support': rs, 'processing_support': NA, 'validation_support': EV.status('checksums') if pid == 'PRT-001' else UNS,
           'overall_status': dl if caps else UNS, 'test_status': '; '.join(EV.test_status(c) for c in caps[:1]) or 'Not run',
           'test_evidence': ' || '.join(EV.test_evidence(c) for c in caps) if caps else '',
           'release': '', 'implementation_priority': '', 'android_notes': r['android_native_support'], 'licence_of_candidate_library': r['library_licences'],
           'evidence_class': r['evidence_class'] + ' (staging matrix)', 'source_ids': r['source_ids'] + ('; ' + '; '.join(lib_sources(r['candidate_libraries'])) if lib_sources(r['candidate_libraries']) else ''),
           'last_verification_date': r['access_date'], 'directive_ref': DIR_PRT.get(pid, 'Addition (staging matrix, baseline row)'), 'notes': r['notes'][:400]}
    if pid == 'PRT-078':
        row.update({'detection_support': NA, 'download_support': NA, 'overall_status': EV.status('socks5'), 'test_status': EV.test_status('socks5'), 'test_evidence': EV.test_evidence('socks5')})
    fd = fdb_cols(ids)
    rel = sorted({rel_code(FPI[i]['release_phase']) for i in ids if active(FPI[i])}) or ['Unscheduled']
    row['release'] = rel[0]; row['implementation_priority'] = min([FPI[i]['priority'] for i in ids if FPI[i]['priority'].startswith('P')] or ['P4'])
    row.update(fd); prot_rows.append(row)
for j, p in enumerate(data_net.table(data_net.PROTOCOLS_NEW, 15), 79):
    name, grp, spec, ident, andr, libs, auth, resume, par, integ, sec, lim, fdbs, rel, note = p
    ids = fids_in(fdbs)
    row = {'protocol_id': 'PRT-%03d' % j, 'name': name, 'category': grp, 'technical_specification': spec, 'resource_identification': ident, 'android_compatibility': andr,
           'implementation_options': '', 'required_dependencies': libs, 'authentication': auth, 'connection_management': '', 'resume': resume, 'retry': '', 'integrity_verification': integ,
           'parallel_transfer': par, 'progress_reporting': '', 'security': sec, 'external_dependencies': '', 'limitations': lim,
           'detection_support': UNS, 'analysis_support': UNS, 'download_support': UNS if 'detection only' not in note.lower() else NA, 'resume_support': UNS, 'processing_support': NA, 'validation_support': UNS,
           'overall_status': UNS, 'test_status': 'Not run', 'test_evidence': '', 'release': rel, 'implementation_priority': 'P1' if rel in ('R1b', 'R2a') else ('P2' if rel in ('R3', 'R4') else 'P4'),
           'android_notes': andr, 'licence_of_candidate_library': libs, 'evidence_class': 'F [K] for specification text; licences C where LICENSE read; project rows cited', 'source_ids': '; '.join(lib_sources(libs) + [PROJ['stg']]),
           'last_verification_date': TODAY, 'directive_ref': note, 'notes': ''}
    row.update(fdb_cols(ids)); prot_rows.append(row)
PROT_COLS = ['protocol_id', 'name', 'category', 'technical_specification', 'resource_identification', 'android_compatibility', 'implementation_options', 'required_dependencies', 'authentication', 'connection_management',
             'resume', 'retry', 'integrity_verification', 'parallel_transfer', 'progress_reporting', 'security', 'external_dependencies', 'limitations'] + STATUS_COLS + COMMON_TAIL
out('MASTER_PROTOCOL_REGISTRY.csv', prot_rows, PROT_COLS)

# =====================================================================
# 9. STREAMING TECHNOLOGY REGISTRY
# =====================================================================
str_rows = []
for i, s in enumerate(data_net.table(data_net.STREAMING, 12), 1):
    name, cls, transport, man, segs, spec, lv, m3, wf, fdbs, rel, note = s
    ids = fids_in(fdbs)
    excluded = 'EXCLUDED' in wf
    hw = 'Specialized Hardware' in note
    ext = 'External Dependency' in note
    ov = 'Protected / Not Downloadable' if excluded else ('Requires Specialized Hardware' if hw else ('Requires External Dependency' if ext else UNS))
    row = {'streaming_id': 'STR-%03d' % i, 'name': name, 'class': cls, 'transport': transport, 'manifest': man, 'segment_formats': segs, 'technical_specification': spec, 'live_vod': lv,
           'media3_support_for_playback_parsing': m3, 'acquisition_workflow': wf, 'detection_support': UNS if not excluded else 'Detection Only (planned; refusal)', 'analysis_support': UNS,
           'download_support': UNS if 'file retrieval' in wf else (NA if 'no file' in wf or 'never a download' in note or 'not a downloadable' in wf else UNS),
           'resume_support': UNS if 'file retrieval' in wf else NA, 'processing_support': UNS, 'validation_support': UNS, 'overall_status': ov, 'test_status': 'Not run', 'test_evidence': '',
           'release': rel.split(' ')[0] if rel.split(' ')[0] in ('R1a', 'R1b', 'R2a', 'R2b', 'R3', 'R4', 'R5') else 'Unscheduled', 'release_detail': rel,
           'implementation_priority': 'P0' if rel.startswith(('R1a', 'R1b')) else ('P1' if rel.startswith('R2') else ('P2' if rel.startswith(('R3', 'R4')) else 'P4')),
           'android_notes': m3, 'licence_of_candidate_library': 'Media3 Apache-2.0' if 'EXO' in m3 or 'M3X' in m3 else ('libsrt MPL-2.0' if 'libsrt' in m3 else 'see notes'),
           'evidence_class': 'D Low (EXO page) / C (Media3 source tags) / F [K] for specifications', 'source_ids': '; '.join(x for x in [SRC['exo'] if 'EXO' in m3 else '', SRC['m3x'] if 'M3X' in m3 or 'M3X' in man else '', PROJ['mas']] if x),
           'last_verification_date': TODAY, 'directive_ref': note, 'notes': ''}
    row.update(fdb_cols(ids)); str_rows.append(row)
STR_COLS = ['streaming_id', 'name', 'class', 'transport', 'manifest', 'segment_formats', 'technical_specification', 'live_vod', 'media3_support_for_playback_parsing', 'acquisition_workflow'] + STATUS_COLS + ['release_detail'] + COMMON_TAIL
out('MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv', str_rows, STR_COLS)

# =====================================================================
# 10. MANIFEST REGISTRY
# =====================================================================
man_rows = []
for i, mrow in enumerate(data_net.table(data_net.MANIFESTS, 7), 1):
    fname, parser, extract, enc, live, rel, fdbs = mrow
    fr = FMT_BY_NAME[fname]
    ids = fids_in(fdbs) + fr['feature_db_ids'].split('; ')
    row = {'manifest_id': 'MAN-%03d' % i, 'name': fname, 'format_id': fr['format_id'], 'extensions': fr['extensions'], 'mime_types': fr['mime_types'], 'identification': fr['file_signatures'][:160] or fr['notes'][:160],
           'parser': parser, 'extractable_fields_5_3': extract, 'encryption_metadata': enc, 'live_vod_dvr_signal': live,
           'validation_rules': 'consistency checks (§5.3): every variant resolvable; codecs attribute parseable; target duration vs segment durations; expired/invalid URL (403/410) → re-read or re-capture, never claim resume without valid URL (§9.3)',
           'detection_support': fr['detection_support'], 'analysis_support': UNS, 'overall_status': fr['overall_status'], 'test_status': fr['test_status'], 'test_evidence': fr['test_evidence'],
           'release': rel.split(' ')[0], 'implementation_priority': 'P0' if rel.startswith(('R1a', 'R1b')) else 'P2', 'android_notes': 'pure JVM parsing (DR5)',
           'licence_of_candidate_library': 'own code; Media3 parsers Apache-2.0' if 'Media3' in parser else 'own code', 'evidence_class': 'C (Media3 tag constants) / F [K]',
           'source_ids': '; '.join(x for x in [SRC['m3x'] if 'M3X' in parser else '', PROJ['mas']] if x), 'last_verification_date': TODAY, 'directive_ref': fr['directive_ref'], 'notes': ''}
    row.update(fdb_cols([x for x in ids if x in FPI])); man_rows.append(row)
MAN_COLS = ['manifest_id', 'name', 'format_id', 'extensions', 'mime_types', 'identification', 'parser', 'extractable_fields_5_3', 'encryption_metadata', 'live_vod_dvr_signal', 'validation_rules',
            'detection_support', 'analysis_support', 'overall_status', 'test_status', 'test_evidence'] + COMMON_TAIL
out('MASTER_MANIFEST_REGISTRY.csv', man_rows, MAN_COLS)

# =====================================================================
# 11. MEDIA SEGMENT REGISTRY (segment formats from FORMAT + representations)
# =====================================================================
seg_rows = []; k = 0
for fr in fmt_rows:
    if fr['category'] == 'Media segment / elementary stream' or fr['extensions'] in ('ts m2t', 'aac adts', 'ac3', 'm4v', 'm4a'):
        k += 1
        seg_rows.append({'segment_id': 'SEG-%03d' % k, 'name': fr['name'], 'kind': 'segment file format', 'format_id': fr['format_id'], 'extensions': fr['extensions'], 'identification': fr['file_signatures'][:160],
                         'used_in': 'HLS / DASH / CMAF / raw', 'handling_rule': 'order, validate, retry per segment (MAS §3 SG-1…SG-9)', 'detection_support': fr['detection_support'], 'analysis_support': UNS,
                         'download_support': UNS, 'resume_support': UNS, 'processing_support': UNS, 'validation_support': UNS, 'overall_status': 'Detection Only' if fr['detection_support'] == 'Partially Supported' else fr['overall_status'], 'test_status': fr['test_status'], 'test_evidence': fr['test_evidence'],
                         'release': 'R1b', 'implementation_priority': 'P0', 'android_notes': '', 'licence_of_candidate_library': 'Media3 Apache-2.0 / own code', 'evidence_class': fr['evidence_class'],
                         'source_ids': fr['source_ids'], 'last_verification_date': TODAY, 'directive_ref': fr['directive_ref'], 'notes': fr['notes'][:200],
                         'feature_db_ids': fr['feature_db_ids'], 'fr_ids': fr['fr_ids'], 'test_case_ids': fr['test_case_ids'], 'feature_db_releases': fr['feature_db_releases']})
for s in data_net.table(data_net.SEGMENTS, 7):
    k += 1
    name, used, ident, rule, m3, rel, fdbs = s
    row = {'segment_id': 'SEG-%03d' % k, 'name': name, 'kind': 'segment representation / addressing', 'format_id': '', 'extensions': '', 'identification': ident, 'used_in': used, 'handling_rule': rule,
           'detection_support': UNS, 'analysis_support': UNS, 'download_support': UNS if 'Encrypted' not in name and 'Sample' not in name else ('Unsupported' if 'AES-128' in name else 'Protected / Not Downloadable'),
           'resume_support': UNS, 'processing_support': UNS, 'validation_support': UNS, 'overall_status': UNS if 'Sample-encrypted' not in name else 'Protected / Not Downloadable',
           'test_status': 'Not run', 'release': rel, 'implementation_priority': 'P0' if rel in ('R1a', 'R1b') else 'P2', 'android_notes': m3, 'licence_of_candidate_library': 'Media3 Apache-2.0 / own code',
           'evidence_class': 'C (Media3 tags/extractors) / D Low (EXO) / F [K]', 'source_ids': '; '.join([SRC['m3x'], SRC['exo'], PROJ['mas']]), 'last_verification_date': TODAY,
           'directive_ref': '§3.6, §5.5', 'notes': ''}
    row.update(fdb_cols(fids_in(fdbs))); seg_rows.append(row)
SEG_COLS = ['segment_id', 'name', 'kind', 'format_id', 'extensions', 'identification', 'used_in', 'handling_rule', 'detection_support', 'analysis_support', 'download_support', 'resume_support', 'processing_support',
            'validation_support', 'overall_status', 'test_status'] + COMMON_TAIL
out('MASTER_MEDIA_SEGMENT_REGISTRY.csv', seg_rows, SEG_COLS)

# =====================================================================
# 12. BROWSER RESOURCE REGISTRY
# =====================================================================
brr_rows = []
for i, b in enumerate(data_net.table(data_net.BROWSER, 8), 1):
    name, how, sig, grp, lim, rel, fdbs, dref = b
    det = UNS; ts = 'Not run'; te = ''
    if name in ('Unrelated page resources (scripts, styles, beacons, ads)', 'Dynamic manifest loading', 'Thumbnails / previews / sprites', 'Encrypted Media Extensions (EME)') :
        te = 'logic in pf-r1b-browser (MediaClassifier / DrmClassification): ' + EV.ci_ref('r1b-browser')
        if EV.green('r1b-browser'):
            det = 'Partially Supported'; ts = EV.test_status('browser_classifier'); te = EV.test_evidence('browser_classifier')
    row = {'browser_resource_id': 'BRR-%03d' % i, 'name': name, 'observation_method_android_webview': how, 'signals': sig, 'correlation_grouping_rule': grp, 'platform_limits': lim,
           'detection_support': det, 'analysis_support': UNS, 'download_support': UNS if 'not acquirable' not in grp and 'Unknown' not in grp else NA, 'overall_status': 'Protected / Not Downloadable' if 'EME' in name and det == UNS else det,
           'test_status': ts, 'test_evidence': te, 'release': rel.split(' ')[0], 'implementation_priority': 'P0' if rel.startswith(('R1a', 'R1b')) else ('P1' if rel.startswith('R2') else 'P3'),
           'android_notes': 'process :browser (ADR-008); WebView version-dependent', 'licence_of_candidate_library': 'Android System WebView (OS component)',
           'evidence_class': 'from BCD (project, class per its tags [V]/[U]) and F [K] for hooks marked [K]', 'source_ids': PROJ['bcd'] + ('; ' + SRC['shaka'] if 'SHK' in sig else ''),
           'last_verification_date': TODAY, 'directive_ref': dref, 'notes': ''}
    if name.startswith('Encrypted Media'):
        row['overall_status'] = 'Protected / Not Downloadable'
    row.update(fdb_cols(fids_in(fdbs))); brr_rows.append(row)
BRR_COLS = ['browser_resource_id', 'name', 'observation_method_android_webview', 'signals', 'correlation_grouping_rule', 'platform_limits', 'detection_support', 'analysis_support', 'download_support', 'overall_status',
            'test_status', 'test_evidence'] + COMMON_TAIL
out('MASTER_BROWSER_RESOURCE_REGISTRY.csv', brr_rows, BRR_COLS)

# =====================================================================
# 13. ENCRYPTION REGISTRY
# =====================================================================
enc_rows = []
for i, e in enumerate(data_net.table(data_net.ENCRYPTION, 8), 1):
    name, cls, where, det_, isdrm, treat, rel, fdbs = e
    prot = isdrm.startswith('Yes') or 'DRM signal' in isdrm
    ov = 'Protected / Not Downloadable' if prot else (EV.status('captive_portal') if False else UNS)
    if name.startswith('TLS'):
        ov = 'Partially Supported' if EV.green('r1a-engine') else UNS
    row = {'encryption_id': 'ENC-%03d' % i, 'name': name, 'class': cls, 'where_signalled': where, 'detection': det_, 'is_it_drm': isdrm, 'product_treatment': treat,
           'separation_rule': 'encrypted connection ≠ authenticated resource ≠ encrypted file ≠ DRM (Research_Standards §8; Directive §7.5)',
           'detection_support': UNS, 'analysis_support': UNS, 'processing_support': UNS if not prot else NA, 'overall_status': ov,
           'test_status': 'JVM tests passed in CI (HTTPS paths of the engine use platform TLS; certificate rules not yet tested)' if name.startswith('TLS') and EV.green('r1a-engine') else 'Not run',
           'release': rel if rel in ('R1a', 'R1b', 'R2a', 'R2b', 'R3', 'R4', 'R5') else 'Unscheduled', 'implementation_priority': 'P0' if rel in ('R1a', 'R1b') else 'P2',
           'android_notes': 'javax.crypto for AES-128 HLS (MAS MF-3); never a CDM call from the downloader (MAS §8 rule 3)', 'licence_of_candidate_library': 'platform',
           'evidence_class': 'C (Media3 method strings) / project rulings (Circumvention_Exclusions) / F [K]', 'source_ids': '; '.join([SRC['m3x'], PROJ['ce'], PROJ['mas']]), 'last_verification_date': TODAY,
           'directive_ref': '§7.2' if name.split(' ')[0] in ('AES-128', 'AES-256', 'AES-CBC', 'AES-CTR', 'AES-GCM', 'SAMPLE-AES', 'CENC', 'CENS', 'CBC1', 'CBCS') else 'Addition (§17)', 'notes': ''}
    row.update(fdb_cols(fids_in(fdbs))); enc_rows.append(row)
ENC_COLS = ['encryption_id', 'name', 'class', 'where_signalled', 'detection', 'is_it_drm', 'product_treatment', 'separation_rule', 'detection_support', 'analysis_support', 'processing_support', 'overall_status', 'test_status'] + COMMON_TAIL
out('MASTER_ENCRYPTION_REGISTRY.csv', enc_rows, ENC_COLS)

# =====================================================================
# 14. DRM REGISTRY
# =====================================================================
drm_rows = []
DRM_DIR = ('Google Widevine', 'Microsoft PlayReady', 'Apple FairPlay Streaming', 'Marlin', 'Adobe Primetime', 'W3C Common PSSH', 'Clear Key (W3C')
for i, d in enumerate(data_net.table(data_net.DRM, 8), 1):
    name, uuid, ks, srcs, andr, lab, treat, rel = d
    s = []
    if 'M3X' in srcs: s.append(SRC['m3x'])
    if 'SHK' in srcs: s.append(SRC['shaka'])
    if 'DIF' in srcs: s.append(SRC['dif'])
    if 'EXO' in andr: s.append(SRC['exo'])
    ev = 'system ID: ' + ('C (Media3/Shaka source)' if ('M3X' in srcs or 'SHK' in srcs) else ('D Low (DASH-IF page via summarising fetch)' if 'DIF' in srcs else 'F [K]'))
    row = {'drm_id': 'DRM-%03d' % i, 'name': name, 'system_id_uuid': uuid, 'eme_key_system': ks, 'source_detail': srcs, 'android_availability': andr, 'authorized_lab_treatment': lab, 'product_treatment': treat,
           'classification_7_class': 'DRM protected / Requires license' if 'Clear Key' not in name else 'Encrypted with authorized key access (project-made lab content only); otherwise Unsupported encryption',
           'detection_support': UNS, 'analysis_support': UNS, 'download_support': 'Protected / Not Downloadable', 'overall_status': 'Protected / Not Downloadable' if 'Clear Key' not in name and 'Common PSSH' not in name else UNS,
           'test_status': 'Not run', 'test_evidence': 'browser DrmClassification logic: ' + EV.ci_ref('r1b-browser') if name.split(' (')[0] in ('Google Widevine', 'Microsoft PlayReady', 'Apple FairPlay Streaming', 'Clear Key') else '',
           'release': rel.split(' ')[0], 'release_detail': rel, 'implementation_priority': 'P0' if rel.startswith('R1b') else 'P2', 'android_notes': andr, 'licence_of_candidate_library': 'none (detection is own code; no CDM integration)',
           'evidence_class': ev, 'source_ids': '; '.join(s) or 'none (model knowledge)', 'last_verification_date': TODAY,
           'directive_ref': '§7.1' if name.startswith(DRM_DIR) else 'Addition (§17, DASH-IF list / ebook and audiobook DRM)', 'notes': 'No key extraction, no licence-server spoofing, no circumvention (Circumvention_Exclusions §3 B-0428, B-0429; D-105 (d))'}
    row['metadata_signals'] = ('§7.3 Initialization Data: pssh box (init segment / MPD cenc:pssh) and EME initData type — detected and recorded as present, never used; '
                               '§7.3 License Server Configuration: licence URL attributes of the MPD ContentProtection element (e.g. dashif:laurl) or HLS EXT-X-KEY / EXT-X-SESSION-KEY URI — recorded as present (host only), never contacted; '
                               '§7.3 License Request Metadata / License Response Metadata: visible only as WebView requests to the licence URL (browser classifier observes request present, method, MIME); '
                               'bodies are not stored, replayed or forged (Circumvention_Exclusions §3; D-082 (2)); '
                               '§7.3 Key System / KID / PSSH / encryption scheme: system ID column of this row, default_KID and scheme in MASTER_ENCRYPTION_REGISTRY') + (' [K]' if 'F [K]' in ev else '')
    row.update(fdb_cols(['B-0425', 'B-0427', 'B-0426'])); drm_rows.append(row)
DRM_COLS = ['drm_id', 'name', 'system_id_uuid', 'eme_key_system', 'source_detail', 'android_availability', 'authorized_lab_treatment', 'product_treatment', 'classification_7_class', 'detection_support', 'analysis_support',
            'download_support', 'overall_status', 'test_status', 'test_evidence', 'metadata_signals', 'release_detail'] + COMMON_TAIL
out('MASTER_DRM_REGISTRY.csv', drm_rows, DRM_COLS)

# =====================================================================
# 15. ARCHIVE REGISTRY
# =====================================================================
arc_rows = []
for i, a in enumerate(data_adapters.table(data_adapters.ARCHIVES, 6), 1):
    fname, enc, vol, libs, rel, lim = a
    fr = FMT_BY_NAME[fname]
    row = {'archive_id': 'ARC-%03d' % i, 'name': fname, 'format_id': fr['format_id'], 'extensions': fr['extensions'], 'mime_types': fr['mime_types'], 'file_signatures': fr['file_signatures'][:200],
           'encryption_support': enc, 'password_rule': 'user-supplied password for archives the user is entitled to open; never guessed or cracked (Circumvention_Exclusions §5 B-0706)', 'multi_volume': vol,
           'library_candidates': libs, 'safe_extraction_requirements': 'path containment (no ../, absolute, device names; D-093 (2)); limits on total size, entry count, compression ratio and nesting depth (SA §9.3 defaults); symlinks refused; no execution (§16)',
           'detection_support': fr['detection_support'], 'analysis_support': UNS, 'processing_support': UNS if not rel.startswith('Not') else NA, 'validation_support': UNS, 'overall_status': 'Detection Only' if fr['detection_support'] == 'Partially Supported' else UNS, 'test_evidence': fr['test_evidence'],
           'test_status': 'Not run', 'known_limitations': lim, 'release': rel_code(rel), 'implementation_priority': 'P1' if rel.startswith(('R2', 'R3')) else 'P3',
           'android_notes': 'extraction in :media process (SA §6); native libraries need 16 KB alignment (SA AD10)', 'licence_of_candidate_library': libs,
           'evidence_class': fr['evidence_class'] + '; licences C (LICENSE files read)', 'source_ids': '; '.join([fr['source_ids']] + lib_sources(libs)), 'last_verification_date': TODAY,
           'directive_ref': fr['directive_ref'], 'notes': ''}
    row.update(fdb_cols([x for x in fr['feature_db_ids'].split('; ') + ['B-0706'] if x in FPI])); arc_rows.append(row)
ARC_COLS = ['archive_id', 'name', 'format_id', 'extensions', 'mime_types', 'file_signatures', 'encryption_support', 'password_rule', 'multi_volume', 'library_candidates', 'safe_extraction_requirements',
            'detection_support', 'analysis_support', 'processing_support', 'validation_support', 'overall_status', 'test_status', 'known_limitations'] + COMMON_TAIL
out('MASTER_ARCHIVE_REGISTRY.csv', arc_rows, ARC_COLS)

# =====================================================================
# 16. SPECIALIZED FORMAT REGISTRY
# =====================================================================
spc_rows = []
for i, s in enumerate(data_adapters.table(data_adapters.SPECIALIZED, 8), 1):
    name, dref, members, why, libs, val, rel, fdbs = s
    row = {'specialized_id': 'SPC-%03d' % i, 'name': name, 'member_formats': members, 'specialised_adapter_purpose': why, 'library_android_notes': libs, 'user_value': val,
           'detection_support': UNS, 'analysis_support': UNS, 'processing_support': UNS, 'overall_status': UNS, 'test_status': 'Not run',
           'security_rule': 'never execute, auto-install, auto-unpack or trust unknown files (§3.13, §3.18, §16)', 'release': rel_code(rel), 'release_detail': rel,
           'implementation_priority': 'P1' if val.startswith('High') else ('P2' if val.startswith('Medium') else 'P3'), 'android_notes': libs, 'licence_of_candidate_library': libs,
           'evidence_class': 'licences C where LICENSE read; other facts F [K]', 'source_ids': '; '.join(lib_sources(libs)) or 'none', 'last_verification_date': TODAY, 'directive_ref': dref, 'notes': ''}
    row.update(fdb_cols(fids_in(fdbs))); spc_rows.append(row)
SPC_COLS = ['specialized_id', 'name', 'member_formats', 'specialised_adapter_purpose', 'library_android_notes', 'user_value', 'detection_support', 'analysis_support', 'processing_support', 'overall_status', 'test_status',
            'security_rule', 'release_detail'] + COMMON_TAIL
out('MASTER_SPECIALIZED_FORMAT_REGISTRY.csv', spc_rows, SPC_COLS)

# =====================================================================
# 17. ADAPTER REGISTRY (incl. download engines and processing engines, §12.1 items 17-18)
# =====================================================================
CAPMAP = {'Segmented HTTP(S) download engine': ['http_download', 'http_resume', 'http2_policy', 'retry', 'timeouts', 'captive_portal'], 'Single-stream HTTP engine (no Range)': ['single_stream'],
          'Discovery: Content-Disposition parser': ['content_disposition', 'filename_safety'], 'Processing: hash / integrity verifier': ['checksums'],
          'Browser media sniffer': ['browser_classifier'], 'DRM / protection classifier (7-class)': ['browser_classifier'], 'HLS/DASH segment download engine': ['streams_parsers'], 'Torrent session engine': ['torrent']}
adp_rows = []
for i, a in enumerate(data_adapters.table(data_adapters.ADAPTERS, 14), 1):
    name, etype, module, idents, dmeth, deps, andr, capsyn, sec, lim, adr, rel, fdbs, state = a
    flags = capsyn.split('/')
    caps = CAPMAP.get(name, [])
    st = EV.status(caps[0]) if caps else UNS
    if name.startswith('Discovery') and not caps:
        st = UNS
    def cap(ix):
        if flags[ix].startswith('-'):
            return NA
        return st if caps else UNS
    row = {'adapter_id': 'ADP-%03d' % i, 'name': name, 'version': '0 (not released)', 'engine_type': etype, 'category': etype, 'module': module, 'supported_identifiers': idents, 'detection_methods': dmeth,
           'required_dependencies': deps, 'android_compatibility': andr, 'detection_capability': cap(0), 'analysis_capability': cap(1), 'download_capability': cap(2), 'resume_capability': cap(3),
           'processing_capability': cap(4), 'validation_capability': cap(5), 'security_requirements': sec, 'known_limitations': lim, 'test_coverage': ' || '.join(EV.test_evidence(c) for c in caps) if caps else 'none',
           'code_state': state, 'adr_or_doc': adr, 'overall_status': st, 'test_status': EV.test_status(caps[0]) if caps else 'Not run', 'release': rel.split(' ')[0],
           'implementation_priority': 'P0' if rel.startswith(('R1a', 'R1b')) else ('P1' if rel.startswith('R2') else ('P2' if rel.startswith(('R3', 'R4')) else 'P4')),
           'android_notes': andr, 'licence_of_candidate_library': deps, 'evidence_class': 'project architecture (SA, ADRs); code state read from repositories; licences C', 'source_ids': '; '.join(lib_sources(deps) + [PROJ['sa']] + ([SRC['ci'], SRC['engine_src']] if caps else [])),
           'last_verification_date': TODAY, 'directive_ref': '§12.2 adapter interface; §12.1 items 17-18' if etype in ('Download engine', 'Processing engine') else '§12.2', 'notes': 'interface contract fields per Directive §12.2; plug-in isolation per §12.3 / ADR-012'}
    row.update(fdb_cols(fids_in(fdbs))); adp_rows.append(row)
ADP_COLS = ['adapter_id', 'name', 'version', 'engine_type', 'category', 'module', 'supported_identifiers', 'detection_methods', 'required_dependencies', 'android_compatibility', 'detection_capability', 'analysis_capability',
            'download_capability', 'resume_capability', 'processing_capability', 'validation_capability', 'security_requirements', 'known_limitations', 'test_coverage', 'code_state', 'adr_or_doc', 'overall_status', 'test_status'] + COMMON_TAIL
out('MASTER_ADAPTER_REGISTRY.csv', adp_rows, ADP_COLS)

# ---------- SOURCE staging ----------
src_rows = [
 ('SRC-01001', 'https://raw.githubusercontent.com/apache/tika/6ef8f501b1610fcb36d275332d2337e3113de74d/tika-core/src/main/resources/org/apache/tika/mime/tika-mimetypes.xml', 'Apache Tika tika-mimetypes.xml (MIME, globs, magic)', 'Source code / data file (verbatim raw read)', 'Apache Software Foundation', '', 'C; SHA-256 1cceba04…'),
 ('SRC-01002', 'https://raw.githubusercontent.com/jshttp/mime-db/ba120a7f71bc8ab7d5299e88c0049063239029a7/db.json', 'mime-db db.json (IANA/Apache/nginx MIME compilation)', 'Data file (verbatim raw read)', 'jshttp', '', 'C; SHA-256 63217b4e…'),
 ('SRC-01003', 'https://github.com/mp4ra/mp4ra.github.io @59a6b51b8c9df0b144d31665b62abdcd96c7604d data/sample-entries.csv, brands.csv', 'MP4 Registration Authority registered sample entries', 'Official registry data (verbatim)', 'MP4RA', '2026-01-22', 'A'),
 ('SRC-01004', 'https://github.com/androidx/media @8c6678b657ede1e7883fc164ef73ed483c7796c3 (C.java, FileTypes.java, MimeTypes.java, HlsPlaylistParser.java, DashManifestParser.java, MatroskaExtractor.java, DefaultExtractorsFactory.java)', 'AndroidX Media3 source files', 'Source code (blobless clone, verbatim)', 'Google / AndroidX', '2026-09-08', 'C'),
 ('SRC-01005', 'https://github.com/shaka-project/shaka-player @e100dc506413bcbdeeed8dd21ffea4558a478b13 (lib/drm/drm_utils.js, lib/dash/content_protection.js)', 'Shaka Player DRM key-system mapping', 'Source code (verbatim)', 'Shaka Project', '2026-11-18', 'C'),
 ('SRC-01006', 'https://dashif.org/identifiers/content_protection/', 'DASH-IF Content Protection identifiers', 'Standards body page (summarising WebFetch)', 'DASH Industry Forum', '', 'D Low (D-090: summarising fetch)'),
 ('SRC-01007', 'https://developer.android.com/media/platform/supported-formats', 'Android supported media formats', 'Platform documentation (summarising WebFetch)', 'Google', '', 'D Low (D-090)'),
 ('SRC-01008', 'https://developer.android.com/media/media3/exoplayer/supported-formats', 'Media3 ExoPlayer supported formats', 'Library documentation (summarising WebFetch)', 'Google', '', 'D Low (D-090)'),
 ('SRC-01009', 'https://github.com/Dash-Industry-Forum/Dash-Industry-Forum.github.io @da6967a6fa6596c229844462e61767645a5bff8c content/identifiers/content_protection.md', 'DASH-IF site source (page shell; table CSV not in repository)', 'Source (verbatim)', 'DASH-IF', '2026-10-06', 'C (shell only)'),
 ('SRC-01010', 'gh run list (repository alslymyslym8-cell/powerfast-downloader), read 2026-11-19 ~05:30Z (after run 44464971173 completed)', 'GitHub Actions CI run results of the product branches', 'Own CI results', 'Project', TODAY, 'test evidence (JVM)'),
 ('SRC-01011', '/home/claude/pf-r1a-engine core/src/test and core/src/main (read 2026-11-19)', 'R1a engine test sources (test names and scope)', 'Own source code', 'Project', TODAY, 'C (own code)'),
 ('SRC-01012', '/home/claude/pf-r1b-browser browser/src (MediaClassifier.kt, tests) read 2026-11-19', 'R1b browser logic sources', 'Own source code', 'Project', TODAY, 'C (own code)'),
 ('SRC-01013', 'branch r1a-discovery @92ad0de discovery/src/main/resources/com/powerfast/discovery/registry/*.csv and src/test (read-only snapshot in MASTER/tools/src_snapshots/discovery_92ad0de)', ':discovery module registries and tests (other agent)', 'Own source code', 'Project', TODAY, 'C (own code)'),
 ('SRC-01076', 'https://github.com/file/file @bbffb78dc8d764a707aa20f5c7a3b74c40c2b27c magic/Magdir/* (shallow clone, read verbatim 2026-11-19; copy of the 362 Magdir files and COPYING in MASTER/tools/src_snapshots/libmagic_bbffb78 with SHA256SUMS, whose own SHA-256 is cc1c9ba0ba7828dd…)', 'libmagic magic rule data (file/file)', 'Data files (verbatim)', 'file/file project', '', 'C; per-rule check in DISCOVERY_SIGNATURE_SOURCING_D105.csv'),
 ('SRC-01077', 'GitHub Actions run 44467087826, branch main, commit 7151a198a072508ee9f1864c4448799e19b2a82d, 2026-11-19T05:43Z, success; job log via gh api actions/jobs/135367377034/logs (SHA-256 in tools/src_snapshots/ci_44467087826/job_log.sha256)', 'Integrated main CI after the R1b merge (0.2.0-r1b.1)', 'Own CI results', 'Project', TODAY, 'test evidence (JVM); per-test lines in tools/src_snapshots/ci_44467087826/test_lines.txt'),
 ('SRC-01014', 'branches r1b-streams @a92a856, r1b-torrent @a1aa6aa, r1b-browser @131d009 test sources (read 2026-11-19)', 'R1b module test sources', 'Own source code', 'Project', TODAY, 'C (own code)'),
]
for l in LIBS:
    src_rows.append((l['src'], 'https://raw.githubusercontent.com/%s/%s/%s' % (l['repo'], l['commit'], l['licence_file']) if l['licence_file'] else 'https://github.com/%s (licence file not found on GitHub raw)' % l['repo'],
                     'LICENSE of %s (%s)' % (l['key'], l['repo']), 'Licence file (verbatim raw read; full text at %s, SHA-256 %s)' % (l['local_copy'], l['licence_sha_short']) if l['licence_file'] else 'not read', l['repo'].split('/')[0], (l['last_commit'] or '')[:10], 'C' if l['licence_file'] else 'F'))
SRC_COLS = ['source_id', 'url_or_path', 'title', 'source_type', 'publisher', 'publication_date', 'access_date', 'app_ids', 'app_version_covered', 'reliability_tier', 'accessed_by', 'notes']
out('SOURCE_REGISTRY_staging_D105.csv', [dict(zip(SRC_COLS, [s[0], s[1], s[2], s[3], s[4], s[5], TODAY, '', '', s[6], 'UA research lead (D-105)', 'D-105 staging; block SRC-01001…SRC-01999 reserved for D-105 to avoid collisions with concurrent intake'])) for s in src_rows], SRC_COLS)

import align as AL
rec = []
for pid, did in AL.PRT_MAP.items():
    d = AL.DPRO.get(did)
    mine = next((r for r in prot_rows if r['protocol_id'] == pid), None)
    if d and mine:
        for col_d, col_m in (('detection_support', 'detection_support'), ('download_support', 'download_support'), ('resume_support', 'resume_support')):
            if d[col_d] == 'Fully Supported':
                rec.append({'registry': 'protocols', 'item': '%s / :discovery %s' % (pid, did), 'capability': col_m, 'discovery_self_reported': d[col_d], 'd105_registry': mine.get(col_m, ''),
                            'reason': 'D-105 caps JVM/CI evidence at Partially Supported until the functional cases of Test_Case_Inventory run (Directive §22 "required functional tests")'})
for r in AL.DENC.values():
    if r['detection_support'] == 'Fully Supported':
        rec.append({'registry': 'encryption', 'item': ':discovery ' + r['id'], 'capability': 'detection_support', 'discovery_self_reported': 'Fully Supported', 'd105_registry': 'Partially Supported', 'reason': 'as above'})
for reg, iid, nm, was, now, why in align_apply.H2_DOWN:
    rec.append({'registry': reg, 'item': '%s %s' % (iid, nm), 'capability': 'overall_status', 'discovery_self_reported': was, 'd105_registry': now, 'reason': 'self-report not evidenced (review D105 H-2): ' + why})
for reg, iid, nm, was, now, why in align_apply.H1_DOWN:
    if reg in ('MASTER_FORMAT_REGISTRY', 'MASTER_DRM_REGISTRY'):
        rec.append({'registry': reg, 'item': '%s %s' % (iid, nm), 'capability': 'overall_status', 'discovery_self_reported': 'Detection Only (detection Partially Supported)', 'd105_registry': now,
                    'reason': ('review D105 H-1: ' if reg == 'MASTER_FORMAT_REGISTRY' else 'review D105 ') + why})
for r in fmt_rows:
    if 'not counted (review 2 R2-M2)' in r.get('test_evidence', ''):
        rec.append({'registry': 'MASTER_FORMAT_REGISTRY', 'item': '%s %s' % (r['format_id'], r['name']), 'capability': 'overall_status', 'discovery_self_reported': 'Partially Supported (D-105 fix 1, on r1b-browser MediaClassifierTest)', 'd105_registry': r['overall_status'],
                    'reason': 'review 2 R2-M2: the extension is in the MediaClassifier code list but no test names it (the test names .m3u8, .mpd, .mp4, .webm, .mp3, .opus, .ts, .m4s only)'})
_nb = [r['extension'] for r in ext_rows if r['extension'].lstrip('.') in BROWSER_EXT and r['extension'].lstrip('.') not in AL0.BROWSER_EXT_TESTED and r['overall_status'] == UNS]
if _nb:
    rec.append({'registry': 'MASTER_EXTENSION_REGISTRY', 'item': '%d extensions of the browser code list without a test and without source-backed :discovery evidence: %s' % (len(_nb), ' '.join(_nb)), 'capability': 'detection_support',
                'discovery_self_reported': 'n/a (browser code list)', 'd105_registry': 'Unsupported', 'reason': 'review 2 R2-M2: self-report (code list) not evidenced by a test'})
_nx = sum(1 for x in align_apply.H1_DOWN if x[0] == 'MASTER_EXTENSION_REGISTRY')
if _nx:
    rec.append({'registry': 'MASTER_EXTENSION_REGISTRY', 'item': '%d extensions (see rows with evidence_class F)' % _nx, 'capability': 'detection_support', 'discovery_self_reported': 'Partially Supported (via :discovery extensions.csv)', 'd105_registry': 'Unsupported',
                'reason': 'review D105 H-1: extension in neither Tika nor mime-db, or its format rests only on unsourced signature rules'})
wcsv(M + 'STATUS_RECONCILIATION_D105.csv', rec, ['registry', 'item', 'capability', 'discovery_self_reported', 'd105_registry', 'reason'])
written['STATUS_RECONCILIATION_D105.csv'] = len(rec)
json.dump({'libs': LIBS, 'written': written, 'aligned': ALIGNED, 'uncited': align_apply.UNCITED, 'h1': align_apply.H1_DOWN, 'h2': align_apply.H2_DOWN}, open(M + 'tools/_build_state.json', 'w'), indent=1)
for k, v in written.items():
    print('%-45s %6d' % (k, v))
