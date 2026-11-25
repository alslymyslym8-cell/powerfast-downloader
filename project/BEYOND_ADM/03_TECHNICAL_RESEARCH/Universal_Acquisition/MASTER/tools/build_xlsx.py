# -*- coding: utf-8 -*-
"""The §20.2 reports that can hold real content now (D-105 (c)). Arial, a Legend sheet in every workbook."""
import os, sys, re, collections, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import *
import data_libs
from openpyxl import Workbook
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils import get_column_letter

AR = Font(name='Arial', size=10); ARB = Font(name='Arial', size=10, bold=True, color='FFFFFF'); ART = Font(name='Arial', size=14, bold=True); ARI = Font(name='Arial', size=9, italic=True)
HEAD = PatternFill('solid', fgColor='1F3864')
FILL = {'Partially Supported': 'FFF2CC', 'Fully Supported': 'C6EFCE', 'Detection Only': 'DDEBF7', 'Analysis Only': 'DDEBF7', 'Unsupported': 'EDEDED', 'Protected / Not Downloadable': 'F8CBAD',
        'Requires External Dependency': 'FCE4D6', 'Requires Specialized Hardware': 'FCE4D6', 'Requires Authorized Authentication': 'E2EFDA', 'Unknown': 'D9D9D9'}
THIN = Side(style='thin', color='BFBFBF')
S22 = [('Fully Supported', 'The capability is implemented and has passed its required functional tests.'), ('Partially Supported', 'Some capabilities work, but important limitations remain.'),
       ('Detection Only', 'The resource can be identified but not retrieved.'), ('Analysis Only', 'Metadata or technical structures can be inspected, but downloading is not implemented.'),
       ('Requires External Dependency', 'A suitable dependency is necessary and has not yet been integrated.'), ('Requires Authorized Authentication', 'Valid user authorization is required.'),
       ('Requires Specialized Hardware', 'The capability depends on hardware that is not available on all Android devices.'),
       ('Protected / Not Downloadable', 'The resource is protected by access restrictions or DRM that the application does not legitimately support.'),
       ('Unsupported', 'No implementation currently exists.'), ('Unknown', 'The technology has not yet been reliably identified.')]

GEN_TOOL = 'tools/build_xlsx.py from the MASTER_*.csv registries'
def legend(wb, title, purpose, sources, limits):
    tool = GEN_TOOL
    ws = wb.create_sheet('Legend', 0)
    ws['A1'] = title; ws['A1'].font = ART
    r = 3
    for k, v in [('Purpose', purpose), ('Generated', 'data date %s; workbook rebuilt %s by %s (D-105 (c)); re-run to refresh' % (TODAY, __import__('datetime').date.today().isoformat(), tool)), ('Sources', sources), ('Limits', limits),
                 ('Status rule', 'Statuses use the exact names of Directive §22. "Partially Supported" is the highest status today: it means code on a project branch passed JVM tests in GitHub Actions (run IDs in test_evidence); no functional/device test of the Test_Case_Inventory has run and nothing is in a released APK. "N/A" marks a capability that does not apply (§21: irrelevant fields are not forced).'),
                 ('Evidence classes', 'Research_Standards §2 (D-079, D-090): A official and read verbatim; B observed in testing; C source/data read verbatim; D credible independent or summarising fetch (Low); E advertised; F unconfirmed / model knowledge [K]. Class F values are never used for shipped identification.'),
                 ('Font', 'Arial throughout')]:
        ws.cell(r, 1, k).font = Font(name='Arial', size=10, bold=True); c = ws.cell(r, 2, v); c.font = AR; c.alignment = Alignment(wrap_text=True, vertical='top'); r += 1
    r += 1
    ws.cell(r, 1, 'Directive §22 status').font = Font(name='Arial', size=10, bold=True); ws.cell(r, 2, 'Definition (verbatim)').font = Font(name='Arial', size=10, bold=True); r += 1
    for k, v in S22 + [('N/A', 'Not applicable to this item (not a §22 status; used where a field does not apply).')]:
        c = ws.cell(r, 1, k); c.font = AR
        if k in FILL:
            c.fill = PatternFill('solid', fgColor=FILL[k])
        ws.cell(r, 2, v).font = AR; r += 1
    ws.column_dimensions['A'].width = 34; ws.column_dimensions['B'].width = 120

def sheet(wb, name, cols, rows, widths=None):
    ws = wb.create_sheet(name[:31])
    for j, c in enumerate(cols, 1):
        h = ws.cell(1, j, c); h.font = ARB; h.fill = HEAD; h.alignment = Alignment(wrap_text=True, vertical='center')
    for i, row in enumerate(rows, 2):
        for j, c in enumerate(cols, 1):
            v = row.get(c, '') if isinstance(row, dict) else row[j - 1]
            if isinstance(v, str) and len(v) > 32000:
                v = v[:32000] + ' …'
            cell = ws.cell(i, j, v); cell.font = AR; cell.alignment = Alignment(wrap_text=False, vertical='top')
            if isinstance(v, str) and v in FILL:
                cell.fill = PatternFill('solid', fgColor=FILL[v])
    ws.freeze_panes = 'B2'
    ws.auto_filter.ref = 'A1:%s%d' % (get_column_letter(len(cols)), max(1, len(rows) + 1))
    for j, c in enumerate(cols, 1):
        w = (widths or {}).get(c) or min(60, max(10, len(c) + 2, *(min(60, len(str(r.get(c, '') if isinstance(r, dict) else r[j - 1]))) for r in rows[:200]) if rows else [12]))
        ws.column_dimensions[get_column_letter(j)].width = w
    return ws

def counts(rows, col):
    c = collections.Counter(r.get(col, '') for r in rows)
    return [{'value': k, 'rows': v} for k, v in c.most_common()]

REG = {n: rcsv(M + n) for n in sorted(f for f in os.listdir(M) if f.startswith('MASTER_') and f.endswith('.csv'))}
made = {}

def save(wb, name):
    if 'Sheet' in wb.sheetnames:
        del wb['Sheet']
    for ws in wb.worksheets:
        ws.sheet_view.zoomScale = 100
    wb.save(M + name); made[name] = [ws.title for ws in wb.worksheets]

# ---------------- MASTER_COMPATIBILITY_MATRIX ----------------
wb = Workbook()
legend(wb, 'MASTER COMPATIBILITY MATRIX', 'One view of every registry item and its per-capability status (detect / analyse / download / resume / process / validate) with release and Android notes (Directive §20.2 item 18).',
       'MASTER_*.csv registries; evidence in tools/evidence.py (GitHub Actions runs read 2026-11-19)', 'Statuses reflect JVM test evidence only; device/functional runs pending (D-100/D-103 emulators)')
summ = []
for n, rows in REG.items():
    if n in ('MASTER_EXTENSION_REGISTRY.csv', 'MASTER_MIME_TYPE_REGISTRY.csv', 'MASTER_FILE_SIGNATURE_REGISTRY.csv'):
        continue
    c = collections.Counter(r.get('overall_status', '') for r in rows)
    summ.append({'registry': n, 'rows': len(rows), **{k: c.get(k, 0) for k, _ in S22}, 'N/A': c.get('N/A', 0)})
sheet(wb, 'Summary', ['registry', 'rows'] + [k for k, _ in S22] + ['N/A'], summ)
allrows = []
for n, rows in REG.items():
    if n in ('MASTER_EXTENSION_REGISTRY.csv', 'MASTER_MIME_TYPE_REGISTRY.csv', 'MASTER_FILE_SIGNATURE_REGISTRY.csv'):
        continue
    idc = list(rows[0].keys())[0]
    for r in rows:
        allrows.append({'registry': n.replace('MASTER_', '').replace('_REGISTRY.csv', ''), 'id': r[idc], 'name': r.get('name', ''),
                        'detect': r.get('detection_support', r.get('detection_capability', '')), 'analyse': r.get('analysis_support', r.get('analysis_capability', '')),
                        'download': r.get('download_support', r.get('download_capability', '')), 'resume': r.get('resume_support', r.get('resume_capability', '')),
                        'process': r.get('processing_support', r.get('processing_capability', '')), 'validate': r.get('validation_support', r.get('validation_capability', '')),
                        'overall_status': r.get('overall_status', ''), 'release': r.get('release', ''), 'priority': r.get('implementation_priority', ''), 'android_notes': r.get('android_notes', '')[:200],
                        'feature_db_ids': r.get('feature_db_ids', ''), 'test_evidence': (r.get('test_evidence', '') or r.get('test_coverage', ''))[:300]})
sheet(wb, 'All capabilities', ['registry', 'id', 'name', 'detect', 'analyse', 'download', 'resume', 'process', 'validate', 'overall_status', 'release', 'priority', 'android_notes', 'feature_db_ids', 'test_evidence'], allrows,
      {'name': 45, 'android_notes': 50, 'test_evidence': 60})
rel = collections.Counter((r['registry'], r['release']) for r in allrows)
relrows = []
for reg_ in sorted({r['registry'] for r in allrows}):
    relrows.append({'registry': reg_, **{k: rel.get((reg_, k), 0) for k in ['R1a', 'R1b', 'R2a', 'R2b', 'R3', 'R4', 'R5', 'Unscheduled']}})
sheet(wb, 'By release', ['registry', 'R1a', 'R1b', 'R2a', 'R2b', 'R3', 'R4', 'R5', 'Unscheduled'], relrows)
save(wb, 'MASTER_COMPATIBILITY_MATRIX.xlsx')

# ---------------- MASTER_FORMAT_SUPPORT_MATRIX ----------------
wb = Workbook()
legend(wb, 'MASTER FORMAT SUPPORT MATRIX', 'Per-format identification evidence and support status (Directive §20.2 item 19; §3).', 'MASTER_FORMAT_REGISTRY, MASTER_EXTENSION_REGISTRY, MASTER_FILE_SIGNATURE_REGISTRY, MASTER_ARCHIVE_REGISTRY, MASTER_MEDIA_CONTAINER_REGISTRY',
       'Download of any single-file format is format-agnostic (protocol status applies); identification code (:discovery) is not yet committed, so detection is Unsupported except where a JVM-tested classifier exists')
F = REG['MASTER_FORMAT_REGISTRY.csv']
sheet(wb, 'Formats', ['format_id', 'name', 'category', 'subcategory', 'extensions', 'mime_types', 'signature_source', 'file_signatures', 'detection_support', 'analysis_support', 'processing_support', 'validation_support', 'overall_status',
                      'release', 'implementation_priority', 'android_compatibility', 'evidence_class', 'directive_ref', 'feature_db_ids', 'fr_ids'], F, {'file_signatures': 60, 'name': 40, 'mime_types': 40})
cat = collections.defaultdict(collections.Counter)
for r in F:
    cat[r['category']]['formats'] += 1
    cat[r['category']]['class C signature'] += r['signature_source'].startswith('Tika')
    cat[r['category']]['class F signature only'] += r['signature_source'].startswith('curated')
    cat[r['category']]['no signature possible'] += r['signature_source'] == 'none'
    cat[r['category']]['in directive list'] += r['directive_ref'].startswith('DIR')
    cat[r['category']]['additions §17-18'] += not r['directive_ref'].startswith('DIR')
    cat[r['category']]['detection Partially Supported'] += r['detection_support'] == 'Partially Supported'
crow = [{'category': k, **v} for k, v in sorted(cat.items())]
sheet(wb, 'By category', ['category', 'formats', 'in directive list', 'additions §17-18', 'class C signature', 'class F signature only', 'no signature possible', 'detection Partially Supported'], crow)
E = REG['MASTER_EXTENSION_REGISTRY.csv']
sheet(wb, 'Extension collisions', ['extension', 'format_names', 'mime_types', 'collision', 'in_directive_list'], [r for r in E if r['collision'].startswith('YES')], {'format_names': 60, 'mime_types': 60})
sheet(wb, 'Archives', ['archive_id', 'name', 'extensions', 'encryption_support', 'multi_volume', 'library_candidates', 'safe_extraction_requirements', 'overall_status', 'release', 'known_limitations'], REG['MASTER_ARCHIVE_REGISTRY.csv'])
sheet(wb, 'Containers', ['container_id', 'name', 'media3_extractor', 'android_platform_support', 'typical_codecs', 'remux_targets_without_transcoding', 'overall_status', 'release', 'known_limitations'], REG['MASTER_MEDIA_CONTAINER_REGISTRY.csv'])
sheet(wb, 'Codecs', ['id', 'kind', 'name', 'mp4ra_verified_codes', 'matroska_codec_id', 'media3_mime', 'android_decoder_encoder', 'overall_status', 'release'],
      [dict(r, id=r['video_codec_id'], kind='video') for r in REG['MASTER_VIDEO_CODEC_REGISTRY.csv']] + [dict(r, id=r['audio_codec_id'], kind='audio') for r in REG['MASTER_AUDIO_CODEC_REGISTRY.csv']])
save(wb, 'MASTER_FORMAT_SUPPORT_MATRIX.xlsx')

# ---------------- MASTER_PROTOCOL_SUPPORT_MATRIX ----------------
wb = Workbook()
legend(wb, 'MASTER PROTOCOL SUPPORT MATRIX', 'Every transfer protocol against the §4.5 evaluation criteria and its support status (Directive §20.2 item 20).', 'MASTER_PROTOCOL_REGISTRY (staging matrix rows PRT-001…078 carried over with their evidence; PRT-079+ added by D-105)',
       'Specification texts not re-read unless noted; only HTTP(S) and SOCKS5 have test evidence (JVM, CI)')
Pp = REG['MASTER_PROTOCOL_REGISTRY.csv']
sheet(wb, 'Protocols §4.5', ['protocol_id', 'name', 'category', 'resource_identification', 'authentication', 'connection_management', 'resume', 'retry', 'integrity_verification', 'parallel_transfer', 'progress_reporting',
                             'android_compatibility', 'security', 'external_dependencies', 'limitations', 'licence_of_candidate_library'], Pp, {'name': 45})
sheet(wb, 'Status', ['protocol_id', 'name', 'detection_support', 'download_support', 'resume_support', 'validation_support', 'overall_status', 'test_status', 'release', 'implementation_priority', 'directive_ref', 'feature_db_ids', 'test_evidence'], Pp, {'name': 45, 'test_evidence': 80})
sheet(wb, 'Counts', ['value', 'rows'], counts(Pp, 'overall_status'))
save(wb, 'MASTER_PROTOCOL_SUPPORT_MATRIX.xlsx')

# ---------------- MASTER_STREAMING_SUPPORT_MATRIX ----------------
wb = Workbook()
legend(wb, 'MASTER STREAMING SUPPORT MATRIX', 'Streaming technologies, manifests and segment representations with Media3 support and acquisition workflow (Directive §20.2 item 21; §5).',
       'MASTER_STREAMING_TECHNOLOGY_REGISTRY, MASTER_MANIFEST_REGISTRY, MASTER_MEDIA_SEGMENT_REGISTRY; Media3 page (SRC-01008, class D Low) and Media3 source (SRC-01004, class C)',
       'No stream download has passed a test yet (pf-r1b-streams is work in progress); recording workflows are separate from file retrieval (§4.5)')
sheet(wb, 'Technologies', ['streaming_id', 'name', 'class', 'transport', 'manifest', 'segment_formats', 'live_vod', 'media3_support_for_playback_parsing', 'acquisition_workflow', 'overall_status', 'release', 'release_detail', 'directive_ref'], REG['MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv'], {'media3_support_for_playback_parsing': 60})
sheet(wb, 'Manifests §5.3', ['manifest_id', 'name', 'extensions', 'parser', 'extractable_fields_5_3', 'encryption_metadata', 'live_vod_dvr_signal', 'overall_status', 'release'], REG['MASTER_MANIFEST_REGISTRY.csv'], {'extractable_fields_5_3': 80})
sheet(wb, 'Segments §5.5', ['segment_id', 'name', 'kind', 'used_in', 'identification', 'handling_rule', 'overall_status', 'release'], REG['MASTER_MEDIA_SEGMENT_REGISTRY.csv'], {'handling_rule': 70})
q = [('§5.4 Automatic quality', 'P_QUALITY_SELECT'), ('§5.4 Highest available quality', 'P_QUALITY_SELECT'), ('§5.4 Lowest available quality', 'P_QUALITY_SELECT'), ('§5.4 User-selected resolution', 'P_QUALITY_SELECT; B-0301'),
     ('§5.4 Bitrate selection', 'P_QUALITY_SELECT; B-0301'), ('§5.4 Audio-track selection', 'B-0308'), ('§5.4 Subtitle selection', 'B-0350; P_SUBTITLE_TRACKS'), ('§5.4 Separate audio/video', 'B-0364'), ('§5.4 Track compatibility', 'P_OUTPUT_CONTAINER')]
sheet(wb, 'Quality selection §5.4', ['requirement', 'rows / proposals', 'status'], [{'requirement': a, 'rows / proposals': b, 'status': 'Unsupported'} for a, b in q])
save(wb, 'MASTER_STREAMING_SUPPORT_MATRIX.xlsx')

# ---------------- MASTER_DEPENDENCY_AND_LICENSE_REPORT ----------------
st = json.load(open(M + 'tools/_build_state.json'))
libmeta = {l['key']: l for l in st['libs']}
L = []
for p in data_libs.table():
    key, role, spdx, obl, closed, andr, native, size, dec, repl = p
    m = libmeta.get(key, {})
    last = (m.get('last_commit') or '')[:10]
    age = ''
    if last:
        y, mo = int(last[:4]), int(last[5:7])
        months = (2026 - y) * 12 + (11 - mo)
        age = 'active (< 6 months)' if months < 6 else ('slow (6–24 months)' if months <= 24 else 'inactive (> 24 months)')
    L.append({'library': key, 'repository': m.get('repo', ''), 'role': role, 'licence': spdx, 'licence_file_read': m.get('licence_file', '') or 'not found on GitHub raw',
              'licence_evidence': ('C (verbatim LICENSE read, %s)' % m.get('src', '')) if m.get('licence_file') else 'F [K] (not read)',
              'licence_local_copy': m.get('local_copy', ''), 'licence_sha256': m.get('licence_sha256', ''), 'copyleft_obligations': obl, 'closed_core_compatible': closed,
              'android_support': andr, 'native_code_16KB_duty': native, 'size': size, 'last_commit': last, 'maintenance': age, 'commit_read': (m.get('commit') or '')[:12],
              'security_advisories': 'NOT INVESTIGATED (dedicated security research DEFERRED, Research_Standards §25; AR-06 asks to watch published advisories)', 'decision_state': dec, 'replacement_strategy': repl, 'source_id': m.get('src', '')})
wb = Workbook()
legend(wb, 'MASTER DEPENDENCY AND LICENSE REPORT', 'Candidate libraries with licence, obligations, Android support, maintenance and replacement strategy (Directive §17, §20.2 item 26; AR-06 dependency governance).',
       'LICENSE files fetched verbatim from raw.githubusercontent.com at the commit listed (SRC-01020…SRC-01075); last commit from blobless git clones on 2026-11-19; roles from Implementation_Dependencies.md and ADRs',
       'Sizes not measured (no build of third-party code); security advisories not investigated (§25 DEFERRED); licence readings are not legal advice; MKVToolNix and librist are not hosted on GitHub and were not read (codeberg / code.videolan.org unreachable from this environment); full licence texts kept in MASTER/tools/src_snapshots/licences with SHA256SUMS (review D105 M-3)')
sheet(wb, 'Libraries', list(L[0].keys()), L, {'role': 45, 'licence': 40, 'copyleft_obligations': 40, 'android_support': 40, 'decision_state': 35, 'replacement_strategy': 35, 'security_advisories': 40})
sheet(wb, 'By licence', ['value', 'rows'], counts(L, 'licence'))
gov = [{'step': 'Pin', 'rule': 'Every dependency pinned to an exact version in Gradle version catalogs; no dynamic versions', 'evidence today': 'CI publishes dependency lists (ci.yml: dependencies-core.txt etc.)'},
       {'step': 'Licence gate', 'rule': 'CI licence scan fails on GPL/AGPL in closed modules (SA DR7); MPL/LGPL need a recorded decision', 'evidence today': 'ci.yml generateLicenseReport / checkLicense steps exist (pf-r1a-engine)'},
       {'step': 'Advisories', 'rule': 'Watch the maintainers\' published advisories for each pinned version; record in TECHNOLOGY_REGISTRY "security status" (Research_Standards §13 meaning)', 'evidence today': 'not yet done (DEFERRED scope; AR-06 asks for it)'},
       {'step': 'Compatibility', 'rule': 'minSdk 26 / targetSdk 36; 16 KB alignment check for every .so (SA AD10)', 'evidence today': 'alignment check is a planned release gate'},
       {'step': 'Maintenance', 'rule': 'Flag inactive (> 24 months) dependencies; plan replacement', 'evidence today': 'this report: sardine-android 2024-02, mp4parser 2022-04, nanohttpd 2019-07'},
       {'step': 'Replacement', 'rule': 'Each dependency has a named fallback (column replacement_strategy) and sits behind an interface (SA DR4)', 'evidence today': 'this report'}]
sheet(wb, 'Governance (AR-06)', ['step', 'rule', 'evidence today'], gov, {'rule': 90, 'evidence today': 60})
save(wb, 'MASTER_DEPENDENCY_AND_LICENSE_REPORT.xlsx')

# ---------------- MASTER_ANDROID_COMPATIBILITY ----------------
wb = Workbook()
legend(wb, 'MASTER ANDROID COMPATIBILITY', 'Android constraints that bind every acquisition capability, the libraries\' Android properties and platform codec support (Directive §15, §20.2 item 25).',
       'System_Architecture.md §2 drivers AD1–AD16 (project, sources BC/T7 cited there); Android supported-formats page (SRC-01007, class D Low); dependency report', 'No device test of these constraints was run by this deliverable; emulator evidence comes from D-100/D-103 runs')
AD = [('AD1', 'FGS dataSync/mediaProcessing limited to 6 h per 24 h per type at target 35+', 'Live recording, long downloads, mux jobs', 'ADR-005; MAS LV-4'),
      ('AD2', 'BOOT_COMPLETED cannot start dataSync FGS at target 35+', 'Resume after reboot', 'SA §8.5'), ('AD3', 'UIDT jobs from Android 14, only while visible, network constraint mandatory', 'User-started downloads', 'ADR-005'),
      ('AD4', 'UIDT can be stopped; Task Manager Stop kills without callback', 'All engines: journal mandatory', 'ADR-004'), ('AD5', 'Android 15: network outside a valid lifecycle fails', 'All protocol adapters', 'SA §2'),
      ('AD6', 'Stopped state cancels pending intents', 'Scheduler', 'SA §8.5'), ('AD7', 'Android 16 runtime quota for jobs with FGS', 'Execution hosts', 'S6'), ('AD8', 'Android 17 memory limiter kills outliers', 'Browser, :media, plug-ins in separate processes', 'SA §6'),
      ('AD9', 'Dynamically loaded code must be read-only (target 34; native at 37)', 'Plug-ins, Extractor Pack updates', 'ADR-010, ADR-012'), ('AD10', '16 KB page size: every .so must comply (NDK r28+, AGP 8.5.1+)', 'libtorrent, FFmpeg, adblock-rust, Cronet, zstd-jni, libarchive, 7-Zip-JBinding, libsrt', 'NFR-COMP-03'),
      ('AD11', 'GPL code not usable in the closed APK', 'aria2, Bento4, MKVToolNix, yt-dlp binaries, youtubedl-android', 'SA DR7'), ('AD12', 'One shared HTTP/2 client collapses segments onto one connection', 'HTTP engine, stream segments', 'ADR-003 (JVM-tested OT-1)'),
      ('AD13', 'SAF cannot grant Download/roots; canWrite unreliable', 'Storage back-ends', 'ADR-006'), ('AD14', 'TLS 1.0/1.1 disallowed at target 35', 'Legacy servers', 'SA §2'),
      ('AD15', 'An HTTP stack can silently ignore a SOCKS proxy', 'Every transport (fail closed)', 'ADR-019 (JVM-tested OT-2/OT-3)'), ('AD16', 'Silence-only watchdog defeated by slow-loris', 'Engine watchdog', 'JVM-tested OT-4')]
sheet(wb, 'Platform constraints', ['id', 'fact (from System_Architecture §2)', 'affects', 'where handled'], [dict(zip(['id', 'fact (from System_Architecture §2)', 'affects', 'where handled'], a)) for a in AD], {'fact (from System_Architecture §2)': 80, 'affects': 60})
DIR15 = ['Android API compatibility', 'Minimum supported API level', 'CPU architecture', 'Native library compatibility', 'Memory requirements', 'Battery consumption', 'Background execution restrictions', 'Storage permissions', 'Scoped Storage',
         'SAF integration', 'Media permissions', 'Network permissions', 'Foreground service restrictions', 'Notification behavior', 'Doze mode', 'App lifecycle', 'Process termination recovery', 'Network changes', 'Large file handling']
WHERE = ['NFR-COMP-01/02 (minSdk 26, targetSdk 36)', 'NFR-COMP-01', 'ABIs arm64-v8a, armeabi-v7a, x86_64 for native libs [K]; NFR-COMP-03', 'AD10; dependency report native column', 'Performance_Engineering_Plan §3; process split SA §6',
         'NFR-BAT-01…04', 'ADR-005; AD1–AD7', 'ADR-006; NFR-STO-02', 'ADR-006 (MediaStore default)', 'C-0271; AD13', 'Storage.md (READ_MEDIA_* not needed for own downloads [K])', 'INTERNET, ACCESS_NETWORK_STATE; ACCESS_LOCAL_NETWORK at target 37 (Implementation_Dependencies §3)',
         'AD1; ADR-005', 'UIDT notification mandatory (SA §8.1 step 9)', 'Background_Execution.md', 'AD5', 'ADR-004 journal; JVM KillResumeTest; emulator powercut workflow', 'NFR-REL-10', 'NFR-REL-08; A-0091 FAT32 rule']
sheet(wb, '§15 checklist', ['§15 item', 'where it is handled', 'evidence state'], [{'§15 item': a, 'where it is handled': b, 'evidence state': 'design (not device-tested here)' if 'JVM' not in b else 'JVM-tested part; device pending'} for a, b in zip(DIR15, WHERE)], {'where it is handled': 80})
sheet(wb, 'Libraries on Android', ['library', 'android_support', 'native_code_16KB_duty', 'closed_core_compatible', 'maintenance', 'licence'], L, {'android_support': 50})
andr = [{'format / codec': r['name'], 'android_decoder_encoder (SRC-01007)': r['android_decoder_encoder']} for r in REG['MASTER_VIDEO_CODEC_REGISTRY.csv'] + REG['MASTER_AUDIO_CODEC_REGISTRY.csv'] if r.get('android_decoder_encoder')]
sheet(wb, 'Platform codecs', ['format / codec', 'android_decoder_encoder (SRC-01007)'], andr, {'android_decoder_encoder (SRC-01007)': 90})
save(wb, 'MASTER_ANDROID_COMPATIBILITY.xlsx')

# ---------------- MASTER_UNKNOWN_FORMATS_REPORT ----------------
wb = Workbook()
legend(wb, 'MASTER UNKNOWN FORMATS REPORT', 'Procedure and record fields for resources that stay unidentified (Directive §2.2, §18, §20.2 item 23), plus the items whose identification is not yet reliable in the registries today.',
       'Directive §2.2 and §18 (verbatim steps); MASTER_FORMAT_REGISTRY / MASTER_FILE_SIGNATURE_REGISTRY / MASTER_EXTENSION_REGISTRY', 'No field reports exist yet (the :discovery reporter is not committed); the "Not yet reliable" sheets are real registry findings, not field data')
proc = [('1', 'Do not reject; keep the bytes in app-private quarantine', '§2.2-01, §18-R2', 'resource kept, no execution'), ('2', 'Record observable characteristics: URL (redacted), final URL after redirects, status, headers', '§18-01, §2.2-02', 'headers with secrets removed (P_LOG_REDACTION)'),
        ('3', 'Analyse headers and metadata: Content-Type, Content-Disposition, Content-Encoding, Content-Range, Link, server', '§18-02', ''), ('4', 'Inspect signature: first 4 KiB and last 512 bytes in hex; run all SIG rules; list near matches', '§18-03, §2.2-03', 'SIG rule IDs'),
        ('5', 'Identify possible container structures: box/chunk/EBML/ZIP/OLE2 walkers with bounded depth', '§18-04, §2.2-04', ''), ('6', 'Identify possible transport mechanism: protocol, manifest reference, browser resource type', '§18-05, §2.2-05', 'PRT/STR/BRR IDs'),
        ('7', 'Check resemblance to an existing protocol or format family (scores)', '§18-06', ''), ('8', 'Decide whether a specialised decoder/adapter or dependency is needed', '§18-07, §2.2-06', 'ADP / library candidate'),
        ('9', 'Record confidence (High/Medium/Low/None) and the evidence', '§18-08, §2.2-07', 'never fabricate (§2.2-R1)'), ('10', 'Assign classification: a known FMT with confidence, or Unknown', '§18-09, §2.2-08', '§22 status Unknown'),
        ('11', 'Produce the structured report (JSON + this sheet\'s fields) and offer export for research', '§18-10, §2.2-09, §2.2-10', 'feeds AR-05 registry updates')]
sheet(wb, 'Procedure', ['step', 'action', 'directive', 'notes'], [dict(zip(['step', 'action', 'directive', 'notes'], p)) for p in proc], {'action': 90})
fields = ['report_id', 'captured_at', 'source (page/app/share)', 'url_redacted', 'final_url_redacted', 'redirect_chain_count', 'http_status', 'content_type', 'content_disposition_name', 'content_length', 'content_encoding', 'accept_ranges',
          'first_4k_hex (sha256 of full file kept)', 'last_512_hex', 'entropy_bits_per_byte', 'sig_rules_matched', 'near_matches', 'container_walk_result', 'transport_guess', 'needs_decoder_or_adapter', 'confidence', 'evidence', 'classification', 'status_s22', 'user_note', 'export_consent']
sheet(wb, 'Report fields', ['field', 'type', 'required'], [{'field': f, 'type': 'string' if 'count' not in f and 'length' not in f and 'entropy' not in f else 'number', 'required': 'yes' if f in ('report_id', 'captured_at', 'confidence', 'classification', 'status_s22') else 'when available'} for f in fields])
F = REG['MASTER_FORMAT_REGISTRY.csv']
sheet(wb, 'Not yet reliable - class F', ['format_id', 'name', 'extensions', 'file_signatures', 'signature_source', 'known_limitations'], [r for r in F if r['signature_source'].startswith('curated')], {'file_signatures': 60, 'known_limitations': 60})
sheet(wb, 'Not identifiable by signature', ['format_id', 'name', 'extensions', 'file_signatures', 'detection_method'], [r for r in F if r['signature_source'] == 'none'], {'file_signatures': 60, 'detection_method': 60})
sheet(wb, 'Ambiguous extensions', ['extension', 'format_names', 'mime_types'], [r for r in REG['MASTER_EXTENSION_REGISTRY.csv'] if r['collision'].startswith('YES') and r['format_ids']], {'format_names': 70, 'mime_types': 60})
save(wb, 'MASTER_UNKNOWN_FORMATS_REPORT.xlsx')
json.dump(made, open(M + 'tools/_xlsx_state.json', 'w'), indent=1)
for k, v in made.items():
    print(k, v)
