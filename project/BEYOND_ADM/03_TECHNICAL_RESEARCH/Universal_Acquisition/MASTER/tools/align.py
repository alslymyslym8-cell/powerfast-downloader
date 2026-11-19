# -*- coding: utf-8 -*-
"""Status alignment with the code branches (read-only): :discovery registries at the CI-green commit 92ad0de
(snapshot in src_snapshots/discovery_92ad0de) and the JVM test classes of r1a-engine, r1b-streams, r1b-browser, r1b-torrent.
Rule (D-105 registries): JVM/CI evidence caps a capability at 'Partially Supported' (or Detection Only / Analysis Only for the
resource as a whole); 'Fully Supported' needs the functional tests of Test_Case_Inventory (device/rig) — none has run.
Where :discovery self-reports 'Fully Supported' the difference is listed in STATUS_RECONCILIATION (README)."""
import csv, os, re
S = os.path.dirname(os.path.abspath(__file__)) + '/src_snapshots/discovery_92ad0de/'
def rd(f):
    with open(S + f, encoding='utf-8') as fh:
        return list(csv.DictReader([l for l in fh if not l.startswith('#')]))
DFMT = {r['id']: r for r in rd('formats.csv')}
DEXT = {}
for r in rd('extensions.csv'):
    DEXT[r['extension'].lower()] = r['format_ids'].split('|')[0]
DPRO = {r['id']: r for r in rd('protocols.csv')}
DDRM = {r['system_id'].lower(): r for r in rd('drm_systems.csv')}
DENC = {r['id']: r for r in rd('encryption_schemes.csv')}
DMAN = {r['id']: r for r in rd('manifests.csv')}

def fmt_for_exts(exts):
    for e in exts:
        fid = DEXT.get(e.lower())
        if fid and fid in DFMT:
            return DFMT[fid]
    return None

# my PRT id -> discovery protocol id
PRT_MAP = {'PRT-001': 'https', 'PRT-003': 'http', 'PRT-004': 'http3', 'PRT-018': 'webdav', 'PRT-094': 'webdav', 'PRT-013': 'ftp', 'PRT-014': 'ftps', 'PRT-016': 'sftp', 'PRT-017': 'scp',
           'PRT-019': 'smb', 'PRT-020': 'nfs', 'PRT-092': 'tftp', 'PRT-021': 'rsync', 'PRT-093': 'afp', 'PRT-044': 'content', 'PRT-079': 'magnet', 'PRT-025': 'bittorrent', 'PRT-029': 'ed2k',
           'PRT-035': 'ipfs', 'PRT-088': 'ipns', 'PRT-042': 'data', 'PRT-043': 'blob', 'PRT-034': 'nntp', 'PRT-011': 'metalink', 'PRT-041': 'gopher', 'PRT-045': 's3', 'PRT-047': 'gs'}
STR_MAP = {'RTMP': 'rtmp', 'RTMPS': 'rtmps', 'RTSP': 'rtsp', 'RTP': 'rtp', 'SRT (Secure Reliable Transport)': 'srt', 'RIST (Reliable Internet Stream Transport)': 'rist', 'MMS (Microsoft Media Server)': 'mms',
           'Icecast (HTTP audio streaming)': 'icecast', 'SHOUTcast (v1/v2)': 'icecast', 'Zixi': 'zixi', 'NDI (Network Device Interface)': 'ndi', 'WebSocket / fMP4 over WebSocket live': 'ws',
           'MPEG Transport Stream delivery': 'udp-mpegts'}
ENC_MAP = {'AES-128 (HLS whole-segment, CBC)': 'aes-128-hls', 'SAMPLE-AES (HLS)': 'sample-aes-hls', 'SAMPLE-AES-CTR / SAMPLE-AES-CENC (HLS)': 'sample-aes-ctr-hls',
           "CENC 'cenc' (ISO/IEC 23001-7, AES-CTR full sample)": 'cenc', 'CENS (AES-CTR pattern)': 'cens', 'CBC1 (AES-CBC full sample)': 'cbc1', 'CBCS (AES-CBC pattern, 1:9)': 'cbcs',
           'ZipCrypto (PKWARE traditional)': 'zip-traditional', 'WinZip AES (AE-1/AE-2)': 'zip-aes', 'PDF standard security handler (RC4/AES)': 'pdf-standard'}
def dstat(v):
    """discovery self-reported value -> D-105 cap"""
    return 'Partially Supported' if v in ('Fully Supported', 'Partially Supported') else 'Unsupported'

# streams / browser / torrent tested capability sets (test class read on the branch commit with green CI)
STREAMS_DOWNLOAD = {'HLS (HTTP Live Streaming)', 'MPEG-DASH'}
STREAMS_DETECT = {'Microsoft Smooth Streaming', 'Adobe HTTP Dynamic Streaming (HDS)', 'Low-Latency HLS (Apple)', 'Low-Latency DASH (chunked CMAF)', 'CMAF (Common Media Application Format)', 'Fragmented MP4 delivery'}
SEG_TESTED = {'Initialization segment (ftyp+moov)': 'StreamDownloaderTest.drmInInitSegmentStopsTheJob; ProtectionTest.initSegmentProtectionBoxes',
              'fMP4 media segment (styp/moof/mdat)': 'DashParserTest; StreamDownloaderTest.dashSeparateVideoAudioAndSegmentBaseSidx',
              'MPEG-TS segment': 'StreamDownloaderTest.hlsTsSegmentsJoinedInOrderAndKeptAsTsWithoutAMuxer',
              'Byte-range segment (EXT-X-BYTERANGE / SegmentBase indexRange)': 'HlsParserTest.mediaPlaylistMapRangesDiscontinuityGapEndlist; DashParserTest.sidxReferences',
              'DASH SegmentTemplate ($Number$ / $Time$)': 'DashParserTest.templateNumberTimelineTimeAndBaseUrlChain; templateFormatAndDurations',
              'DASH SegmentList': 'DashParserTest.segmentListAndSegmentBase', 'Discontinuity sequence': 'HlsParserTest.mediaPlaylistMapRangesDiscontinuityGapEndlist; changingMapIsRefusedNotMisjoined',
              'WebVTT segment (HLS subtitles)': 'StreamDownloaderTest.hlsSubtitleSideFileJoined', 'Encrypted segment (AES-128 whole-segment)': 'StreamDownloaderTest.clearKeyAes128DecryptsWithKeyFromPlaylistKeyUri',
              'Sample-encrypted segment (SAMPLE-AES / CENC / CBCS)': 'ProtectionTest.hlsSampleAesRefusedWithoutFetchingKey; mpdContentProtectionParsedAndProbeRefusesBeforeAnyMedia',
              'LL-HLS partial segment (EXT-X-PART)': ':discovery ManifestInspectionTest.llHlsAndByteRanges (detection only)'}
BROWSER_TESTED = {'Dynamic manifest loading': 'CorrelationTest.variantsSegmentsAndRenditionsGroupUnderTheMaster; DrmClassificationTest.clearHlsMasterListsVariants',
                  'Byte-range media requests': 'CorrelationTest.byteRangeRequestsCollapseIntoOneFile',
                  'Unrelated page resources (scripts, styles, beacons, ads)': 'CorrelationTest.binaryRequestsThatAreNotMediaAreIgnored; MediaClassifierTest',
                  'Encrypted Media Extensions (EME)': 'CorrelationTest.sevenClasses; DrmClassificationTest.encryptedChildMakesMasterProtected',
                  'Media Source Buffers (SourceBuffer appends)': 'CorrelationTest.sourceBufferCodecsAndFilters',
                  'Cookie- and session-dependent media': 'BrowserRulesTest.handOffSendsRefererUaAndCookiesOnlyWithConsent; protectedItemsAreNeverHandedOver',
                  'Separate video and audio requests': 'CorrelationTest.variantsSegmentsAndRenditionsGroupUnderTheMaster',
                  'Fetch API media requests': 'MediaClassifierTest (URL/MIME classification of observed requests)', 'XMLHttpRequest media requests': 'MediaClassifierTest (URL/MIME classification of observed requests)',
                  'Temporary and signed media URLs': ':discovery UrlResolverTest (awsV4Presigned, cloudFrontExpiresAndPolicy, azureSas, googleCloudStorage)',
                  'CDN resources': ':discovery UrlResolverTest.cdnRecognition', 'Blob URLs': ':discovery UrlResolverTest.dataAndBlob (recognition only)',
                  'Redirect chains': ':discovery UrlResolverTest.redirectsAndDowngrade', '<a download> and data: URIs': ':discovery UrlResolverTest.dataAndBlob'}
TORRENT_TESTED = 'TorrentLogicTest (magnet v1/v2/hybrid parsing, priorities, seeding rules incl. metered stop by default, hostile paths contained, proxy fail-closed, UDP trackers dropped behind a proxy, resume record round trip, piece map)'
