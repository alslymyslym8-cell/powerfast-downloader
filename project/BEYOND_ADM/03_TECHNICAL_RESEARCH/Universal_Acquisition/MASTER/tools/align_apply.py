# -*- coding: utf-8 -*-
"""Applies align.py evidence to registry rows just before they are written (called from build_registries.out)."""
import align as A, evidence as EV
P_ = 'Partially Supported'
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
                up(r, 'detection_support', P_)
                if d['analysis_support'] in ('Partially Supported', 'Fully Supported'):
                    up(r, 'analysis_support', P_)
                r['overall_status'] = P_
                r['test_status'] = 'JVM tests passed in CI — %s; functional (real-file) tests not run' % d['test_status']
                r['test_evidence'] = te('discovery', ':discovery format id %s (self-reported support_status %s, detection %s)' % (d['id'], d['support_status'], d['detection_support']))
                n += 1
    elif name == 'MASTER_EXTENSION_REGISTRY.csv':
        for r in rows:
            e = r['extension'].lstrip('.').lower()
            if e in A.DEXT and EV.green('r1a-discovery'):
                r['detection_support'] = P_; r['overall_status'] = P_; r['test_status'] = EV.test_status('discovery')
                r['test_evidence'] = te('discovery', ':discovery extensions.csv default reading %s' % A.DEXT[e]); n += 1
    elif name == 'MASTER_MIME_TYPE_REGISTRY.csv':
        dm = {x['mime_type'] for x in A.rd('mime_types.csv')}
        for r in rows:
            if r['mime_type'] in dm and EV.green('r1a-discovery'):
                r['detection_support'] = P_; r['overall_status'] = P_; n += 1
    elif name == 'MASTER_FILE_SIGNATURE_REGISTRY.csv':
        k = len(rows)
        for x in A.rd('signatures.csv'):
            k += 1
            rows.append({'signature_id': 'SIG-%05d' % k, 'mime_type': '', 'format_ids': ':discovery ' + x['format_id'], 'rule_type': 'discovery clause', 'offset': '', 'value': x['clauses'],
                         'priority': x['confidence'], 'description': x['note'], 'detection_support': P_ if EV.green('r1a-discovery') else 'Unsupported', 'overall_status': P_ if EV.green('r1a-discovery') else 'Unsupported',
                         'test_status': EV.test_status('discovery') + ' (SignatureCoverageTest: rule matches synthesised bytes, refuses truncated input)', 'release': 'R1a', 'implementation_priority': 'P0',
                         'feature_db_ids': 'R-0082; R-0083', 'fr_ids': 'FR-305; FR-306', 'evidence_class': 'C (own shipped rule read from the branch at the CI-green commit)',
                         'source_ids': 'SRC-01013', 'licence_of_candidate_library': 'own code', 'last_verification_date': '2026-11-19', 'directive_ref': '§2.1', 'notes': ':discovery signature id %s' % x['id']})
            n += 1
    elif name == 'MASTER_PROTOCOL_REGISTRY.csv':
        for r in rows:
            did = A.PRT_MAP.get(r['protocol_id'])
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
                n += 1
            if r['protocol_id'] in ('PRT-079', 'PRT-025', 'PRT-026') and EV.green('r1b-torrent'):
                up(r, 'analysis_support', P_)
                r['test_evidence'] = (r.get('test_evidence') or '') + ' || ' + te('torrent')
                if r['overall_status'] in ('Unsupported', 'Detection Only'):
                    r['overall_status'] = 'Analysis Only'
    elif name == 'MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv':
        for r in rows:
            nm = r['name']
            if nm in A.STREAMS_DOWNLOAD and EV.green('r1b-streams'):
                for c in ('detection_support', 'analysis_support', 'download_support', 'resume_support'):
                    up(r, c, P_)
                r['overall_status'] = P_; r['test_status'] = EV.test_status('streams_download'); r['test_evidence'] = te('streams_parsers') + ' || ' + te('streams_download') + ' || ' + te('discovery'); n += 1
            elif nm in A.STREAMS_DETECT and EV.green('r1b-streams'):
                up(r, 'detection_support', P_); up(r, 'analysis_support', P_)
                if r['overall_status'] == 'Unsupported':
                    r['overall_status'] = 'Analysis Only'
                r['test_status'] = EV.test_status('streams_parsers'); r['test_evidence'] = te('streams_parsers', 'ProtectionTest.detectorSmoothHdsLowLatency; smoothStreamingProbeIsDetectionOnly') + ' || ' + te('discovery', 'ManifestInspectionTest'); n += 1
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
                r['test_status'] = EV.test_status('discovery'); n += 1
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
        TOK = {'avc1', 'avc3', 'hvc1', 'hev1', 'av01', 'mp4v', 'vvc1', 'vvi1', 'dvh1', 'dvhe', 'vp08', 'vp09', 'mp4a', 'ac-3', 'ec-3', 'ac-4', 'Opus', 'fLaC', 'alac', 'dtsc', 'dtse'}
        NAMES = ('VP8', 'VP9', 'Vorbis', 'MP3 (', 'Opus', 'FLAC', 'DTS (')
        for r in rows:
            codes = set(x.strip() for x in r.get('mp4ra_verified_codes', '').split(','))
            if (codes & TOK or r['name'].startswith(NAMES)) and EV.green('r1b-streams') and 'Bluetooth' not in r.get('notes', ''):
                up(r, 'detection_support', P_); r['overall_status'] = 'Detection Only'
                r['test_status'] = EV.test_status('streams_parsers'); r['known_limitations'] = (r.get('known_limitations') or '') + ' identification from CODECS strings only (SelectionAndJournalTest.outputContainerFollowsCodecs, %s)' % EV.ci_ref('r1b-streams'); n += 1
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
