# -*- coding: utf-8 -*-
"""Test evidence that the D-105 registries may cite (Directive §22: every status evidence-based).
Only GitHub Actions results read by `gh run list` on 2026-11-19 count. A capability is at most
'Partially Supported' while its evidence is JVM/CI tests only: no functional (device) test of the
Test_Case_Inventory has been run, and the code is not integrated into a released APK.
Update this file and re-run build_master.py to refresh every status."""

CI = {
    # branch: (run id, commit, finished (UTC), conclusion, test tasks) — latest completed CI run per branch, read 2026-11-19 ~05:30Z
    'r1a-engine': ('44461519636', '5d321ad', '2026-11-19T04:54Z', 'success', ':core:test, :downloads:testDebugUnitTest'),
    'main': ('44462646973', '559d8d7', '2026-11-19T05:04Z', 'success', ':core:test'),
    'r1b-browser': ('44462917778', '131d009', '2026-11-19T05:07Z', 'success', ':browser tests'),
    'r1b-streams': ('44461465980', 'a92a856', '2026-11-19T04:54Z', 'success', ':streams-core:test'),
    'r1b-torrent': ('44460843661', 'a1aa6aa', '2026-11-19T04:48Z', 'success', ':torrent tests (logic)'),
    'r1a-discovery': ('44464971173', '92ad0de', '2026-11-19T05:24Z', 'success', ':discovery tests'),
}

def ci_ref(branch):
    run, commit, when, concl, tasks = CI[branch]
    if run is None:
        return 'no CI run (%s)' % when
    return 'GitHub Actions run %s, branch %s, commit %s, %s, %s (%s)' % (run, branch, commit, when, concl, tasks)

def green(branch):
    return CI[branch][3] == 'success'

# capability key -> (branch, test classes / functions, what is proven, limitation)
CAP = {
    'http_download': ('r1a-engine', 'EngineTest (cleanDownloadIsByteExact, randomFaultsStillGiveByteExactFile, changedResourceIsDetectedNeverMixed); SegmentPlannerTest; ReviewFixesTest',
                      'segmented HTTP/1.1 transfer byte-exact under injected faults (JVM, localhost FaultServer)', 'JVM only; no device run; not in a released APK; TLS paths not exercised against public servers'),
    'http_resume': ('r1a-engine', 'KillResumeTest.resumesByteExactAfterRepeatedSigkill; JournalTest (5); ReviewFixesTest.resumeCheckDetectsReplacedFile',
                    'resume after repeated SIGKILL of a child JVM is byte-exact; journal torn-slot recovery', 'JVM child process, not Android process death'),
    'http2_policy': ('r1a-engine', 'OT1ConnectionsPerSegmentTest (a_http11ForcedTowardHttp2CapableServer, b_poolPerSegmentTowardHttp2OnlyServer)',
                     'segments never share one HTTP/2 connection (ADR-003)', 'JVM, local TLS server'),
    'single_stream': ('r1a-engine', 'SingleStreamTest; ot/OT5StreamingProbeTest.rangeIgnoringServerIsAdoptedAsSingleStream', 'servers without Range handled as one stream', 'JVM'),
    'socks5': ('r1a-engine', 'OT2Socks5AuthTest (allTrafficGoesThroughAuthenticatedProxy, wrongPasswordIsRefusedNotBypassed); OT3ProxyBypassTest; LogicTest.proxySpecFailsClosed',
               'SOCKS5 with RFC 1929 auth; no direct connection when the proxy fails', 'JVM; HTTP CONNECT proxy not covered by these tests'),
    'timeouts': ('r1a-engine', 'OT4ReadTimeoutWatchdogTest (silentServerEndsAtReadTimeout, slowLorisIsEndedBySpeedFloor)', 'read timeout and speed-floor watchdog', 'JVM'),
    'retry': ('r1a-engine', 'r1a/LogicTest (backoffDoublesFromTwoSecondsToSixtySecondCap, retryBudgetNeedsBothTimeAndAttempts); ReviewFixesTest (probeRetriesTransient503, probeDoesNotRetry404, retryCount*)',
              'exponential back-off 2 s..60 s; retry budget; 503 retried, 404 not', 'Retry-After header handling not named in a test function read'),
    'rate_limit': ('r1a-engine', 'r1a/LogicTest.rateLimiterHoldsTheRate; SingleStreamTest.throttledTransportRespectsLimitAndProbeReportsFinalUrl', 'speed limit holds', 'JVM'),
    'content_disposition': ('r1a-engine', 'r1a/FileNamesTest (contentDisposition, nameFromUrl, extensionAddedOnlyWhenMissing, duplicatesGetNumberedSuffix)',
                            'Content-Disposition filename / filename* parsing; name from URL; duplicate names', 'no MIME-to-extension table in the engine'),
    'filename_safety': ('r1a-engine', 'r1a/FileNamesTest (pathTraversalIsContained, reservedControlAndBidiCharactersAreRemoved, arabicAndEmojiNamesSurvive, longNamesAreTruncatedKeepingExtension)',
                        'path traversal contained; reserved, control and bidi characters removed; Arabic names kept', 'torrent and Metalink name lists not covered (TC-01148, TC-01149 planned)'),
    'checksums': ('r1a-engine', 'r1a/LogicTest.checksums (Checksums.kt: MD5, SHA-1, SHA-256, SHA-512)', 'expected-hash verification after completion', 'no Metalink piece hashes'),
    'captive_portal': ('r1a-engine', 'downloads/DownloadsLogicTest.captivePortalExpectation; ReviewFixesTest', 'HTML-instead-of-file / captive-portal guard', 'only HTML-200 portal style (X5 limits)'),
    'header_injection': ('r1a-engine', 'downloads/DownloadsLogicTest (secretHeadersAreRecognised, headerInjectionIsRejected)', 'secret headers recognised for redaction; CR/LF injection rejected', 'JVM'),
    'queue': ('r1a-engine', 'r1a/LogicTest.queueSelectionIsFifoByPositionAndRespectsLimit; downloads/DownloadsLogicTest', 'FIFO queue with concurrency limit', 'JVM'),
    'browser_classifier': ('r1b-browser', 'MediaClassifierTest; DrmClassificationTest; CorrelationTest; BrowserRulesTest; HostsMatcherTest; AddressInputTest', 'MIME-then-extension classification, grouping under the master manifest, byte-range collapse, 7-class protection, cookie hand-off only with consent', 'JVM only; WebView capture rate not measured (spike S5)'),
    'streams_parsers': ('r1b-streams', 'HlsParserTest; DashParserTest; ProtectionTest; SelectionAndJournalTest', 'HLS/DASH parsing (variants, renditions, keys, LL tags, templates, timelines, sidx), quality modes, output container by codecs, manifest validation, segment journal', 'JVM; local test HTTP server; Media3 remux path not covered by these tests'),
    'streams_download': ('r1b-streams', 'StreamDownloaderTest (hlsTsSegmentsJoinedInOrder…, transientErrorsRetriedAndMissingPartFailsNotSkipped, pauseThenResumeFetchesOnlyMissingParts, resumeAfterCrashWithTornJournal…, clearKeyAes128DecryptsWithKeyFromPlaylistKeyUri, dashSeparateVideoAudioAndSegmentBaseSidx, drmInInitSegmentStopsTheJob, hlsSubtitleSideFileJoined)', 'segment download, retry, resume, TS join, AES-128 clear-key decryption, DRM stop', 'JVM; no device run; AES-128 path still referred to counsel (FR-149, B-0357)'),
    'torrent': ('r1b-torrent', 'TorrentLogicTest', 'magnet parsing (v1/v2/hybrid), priorities, seeding rules, path containment, proxy fail-closed rules, resume record', 'logic only — no libtorrent transfer has run in a test'),
    'discovery': ('r1a-discovery', 'SignatureCoverageTest; TextSniffTest; StructuralDetectionTest; ManifestInspectionTest; ProtectionTest; ContentDispositionTest; UrlResolverTest; RedactionTest; DiagnosticReportTest; AdapterRegistryTest; IdentificationPipelineTest; RegistryConsistencyTest', 'signature rules match synthesised bytes and refuse truncated input; text/ZIP/OPC/ODF structure; manifest first look; 7 protection classes; URL classes; redaction; unknown-resource report; adapter registry; capability separation', 'synthetic fixtures, not a real-file corpus (TC-01152…); not yet integrated in the R1a probe'),
}

def status(cap):
    """§22 status for a capability backed by CAP[cap]."""
    branch = CAP[cap][0]
    if green(branch):
        return 'Partially Supported'
    return 'Unsupported'

def test_status(cap):
    branch = CAP[cap][0]
    if green(branch):
        return 'JVM tests passed in CI; functional/device tests not run'
    return 'Not run (code in development)'

def test_evidence(cap):
    branch, tests, proven, limit = CAP[cap]
    return '%s — %s; proves: %s; limit: %s' % (ci_ref(branch), tests, proven, limit)
