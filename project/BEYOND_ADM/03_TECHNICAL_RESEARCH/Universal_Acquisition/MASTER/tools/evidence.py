# -*- coding: utf-8 -*-
"""Test evidence that the D-105 registries may cite (Directive §22: every status evidence-based).
Only GitHub Actions results read by `gh run list` on 2026-11-19 count. A capability is at most
'Partially Supported' while its evidence is JVM/CI tests only: no functional (device) test of the
Test_Case_Inventory has been run, and the code is not integrated into a released APK.
Update this file and re-run build_master.py to refresh every status."""

CI = {
    # branch: (run id, commit, finished (UTC), conclusion, test tasks)
    'r1a-engine': ('44459021218', '2b68f40', '2026-11-19T04:32Z', 'success', ':core:test, :downloads:testDebugUnitTest'),
    'main': ('44459593243', '6656e9d', '2026-11-19T04:37Z', 'success', ':core:test'),
    'r1b-browser': ('44459689704', '83a21de', 'in progress at generation', 'pending', ':browser tests'),
    'r1b-streams': ('44460106150', 'bdee7dd', 'in progress at generation', 'pending', ':streams-core'),
    'r1b-torrent': ('44459503535', 'aa3d39d', 'in progress at generation', 'pending', ':torrent (skeleton)'),
    'r1a-discovery': (None, 'e453b38', 'no discovery commit yet', 'none', ':discovery not yet in repository'),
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
    'single_stream': ('r1a-engine', 'SingleStreamTest; ReviewFixesTest.rangeIgnoringServerIsAdoptedAsSingleStream', 'servers without Range handled as one stream', 'JVM'),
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
    'captive_portal': ('r1a-engine', 'r1a/LogicTest.captivePortalExpectation; ReviewFixesTest', 'HTML-instead-of-file / captive-portal guard', 'only HTML-200 portal style (X5 limits)'),
    'header_injection': ('r1a-engine', 'r1a/LogicTest (secretHeadersAreRecognised, headerInjectionIsRejected)', 'secret headers recognised for redaction; CR/LF injection rejected', 'JVM'),
    'queue': ('r1a-engine', 'r1a/LogicTest.queueSelectionIsFifoByPositionAndRespectsLimit; downloads/DownloadsLogicTest', 'FIFO queue with concurrency limit', 'JVM'),
    'browser_classifier': ('r1b-browser', 'MediaClassifierTest (7); DrmClassificationTest (11); BrowserRulesTest; HostsMatcherTest; AddressInputTest', 'MIME-then-extension media classification; 7-class protection classification', 'CI result pending at generation time'),
    'streams_parsers': ('r1b-streams', 'streams-core (HLS/DASH parsers, ProtectionClassifier, SegmentJournal) — no test file found in the branch checkout read on 2026-11-19', 'none yet', 'work in progress'),
    'torrent': ('r1b-torrent', 'TorrentApi contract only; PackagingProbe (androidTest)', 'none yet', 'skeleton'),
    'discovery': ('r1a-discovery', ':discovery module not yet committed', 'none yet', 'other agent building it'),
}

def status(cap):
    """§22 status for a capability backed by CAP[cap]."""
    branch = CAP[cap][0]
    if green(branch) and cap not in ('streams_parsers', 'torrent', 'discovery'):
        return 'Partially Supported'
    return 'Unsupported'

def test_status(cap):
    branch = CAP[cap][0]
    if green(branch) and cap not in ('streams_parsers', 'torrent', 'discovery'):
        return 'JVM tests passed in CI; functional/device tests not run'
    return 'Not run (code %s)' % ('in development' if cap != 'discovery' else 'not yet committed')

def test_evidence(cap):
    branch, tests, proven, limit = CAP[cap]
    return '%s — %s; proves: %s; limit: %s' % (ci_ref(branch), tests, proven, limit)
