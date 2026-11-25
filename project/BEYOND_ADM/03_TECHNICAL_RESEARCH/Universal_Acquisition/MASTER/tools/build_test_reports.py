# -*- coding: utf-8 -*-
"""Review D105 M-5: the two §20.2 test reports that can hold real rows today.
MASTER_DRM_TEST_REPORT.xlsx      — JVM-only results of DRM identification / encryption-metadata parsing / protected-content classification;
                                    the §19.6 lab items are rows with result NOT RUN (R4).
MASTER_REGRESSION_TEST_REPORT.xlsx — PARTIAL: integrated main CI run 44467087826 (0.2.0-r1b.1), per module and per test where the log prints one;
                                    :discovery (not merged) and the emulator/device suites are rows with result NOT RUN.
Test names are read from the test sources at the cited commits (git show, read-only); results from the CI job log stored in
src_snapshots/ci_44467087826/test_lines.txt (job 135367377034, SHA-256 in job_log.sha256)."""
import os, sys, re, subprocess, collections
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import *
import evidence as EV
import build_xlsx
from build_xlsx import legend, sheet, save, Workbook
build_xlsx.GEN_TOOL = 'tools/build_test_reports.py from the test sources at the cited commits and tools/src_snapshots/ci_44467087826/test_lines.txt'   # review 2 R2-L6

T = M + 'tools/src_snapshots/ci_44467087826/'
MAIN = ('44467087826', 'main', '7151a198a072508ee9f1864c4448799e19b2a82d', '2026-11-19T05:43Z', 'success')
MAIN_REF = 'GitHub Actions run %s, branch %s, commit %s, %s, %s' % (MAIN[0], MAIN[1], MAIN[2][:7], MAIN[3], MAIN[4])
LINES = open(T + 'test_lines.txt', encoding='utf-8').read().splitlines()
PASSED = {}
for l in LINES:
    m = re.search(r'Z (\w+) > (.+?)\([^()]*\) (PASSED|FAILED|SKIPPED)$', l)
    if m:
        PASSED[(m.group(1), m.group(2))] = m.group(3)
TASKS = {}
cur = None
for l in LINES:
    m = re.search(r'> Task (:\S+) ?(.*)$', l)
    if m:
        TASKS[m.group(1)] = m.group(2).strip() or 'executed'
    m = re.search(r'##\[group\]Run (.+)$', l)
    if m:
        cur = m.group(1)

def tests_of(repo, commit, path):
    src = subprocess.run(['git', '-C', repo, 'show', '%s:%s' % (commit, path)], capture_output=True, text=True).stdout
    out = []
    for m in re.finditer(r'@Test\s+(?:fun\s+`([^`]+)`|\n?\s*fun\s+([A-Za-z0-9_]+))', src):
        out.append(m.group(1) or m.group(2))
    if not out:
        out = re.findall(r'@Test[^\n]*\n\s*fun\s+`?([^`(]+)`?\s*\(', src)
    return out

DISC = ('/home/claude/pf-r1a-discovery', '92ad0de', 'discovery/src/test/kotlin/com/powerfast/discovery/')
# review 2 R2-M3: the browser rows are results of the MAIN run, so the test list is read at the main commit (7151a19), not at the branch commit 131d009
BROW = ('/home/claude/pf-integrate', '7151a19', 'browser/src/test/kotlin/com/powerfast/browser/logic/')
STRM = ('/home/claude/pf-r1b-streams', 'a92a856', None)

def find(repo, commit, name):
    fs = subprocess.run(['git', '-C', repo, 'ls-tree', '-r', '--name-only', commit], capture_output=True, text=True).stdout.split()
    return next(f for f in fs if f.endswith('/' + name + '.kt') and '/test/' in f)

# ---------------------------------------------------------------- DRM TEST REPORT
D = []
def drow(area, module, cls, meth, ci, result, what, tc=''):
    D.append({'row': 'DRT-%03d' % (len(D) + 1), 'area_19_6': area, 'module': module, 'test_class': cls, 'test_method': meth, 'environment': 'E1 Developer JVM / E2 CI (JVM unit tests only)' if result != 'NOT RUN' else 'none',
              'ci_run': ci, 'result': result, 'what_it_shows': what, 'what_it_does_not_show': 'no device, no CDM, no real protected stream; JVM fixtures only' if result != 'NOT RUN' else '',
              'related_test_cases': tc, 'label': 'JVM-ONLY' if result != 'NOT RUN' else 'NOT RUN'})
DISC_REF = EV.ci_ref('r1a-discovery')
pt = find(DISC[0], DISC[1], 'ProtectionTest')
for m in tests_of(DISC[0], DISC[1], pt):
    drow('Protected-content classification (7 classes, Directive §7.4)', ':discovery (branch r1a-discovery @92ad0de, not merged into main)', 'ProtectionTest', m, DISC_REF,
         'Passed (task :discovery:test succeeded; the branch log prints no per-test line)', 'classification of fixture metadata into the class named by the test', 'TC-01212; TC-01213')
for m in ('drmSystemIdsAreTheVerifiedDashIfValues', 'encryptionSchemesNeverClaimDecryption'):
    drow('DRM system identification / encryption metadata (§7.1–§7.3)', ':discovery (r1a-discovery @92ad0de)', 'RegistryConsistencyTest', m, DISC_REF, 'Passed (task :discovery:test succeeded; no per-test line)',
         'drm_systems.csv holds the DASH-IF system IDs; no encryption scheme claims decryption' if m.startswith('drm') else 'encryption_schemes.csv never claims decryption of DRM schemes', 'TC-01218')
spt = find(STRM[0], STRM[1], 'ProtectionTest')
for m in tests_of(STRM[0], STRM[1], spt):
    res = PASSED.get(('ProtectionTest', m))
    drow('Encryption metadata parsing and refusal (HLS EXT-X-KEY, DASH ContentProtection, init-segment boxes)', ':streams-core (merged; main @7151a19)', 'ProtectionTest', m,
         MAIN_REF if res else EV.ci_ref('r1b-streams'), (res.title() + ' (per-test line in the main job log)') if res else 'Passed (branch task succeeded; no per-test line)',
         {'hlsClasses': 'HLS key methods mapped to the 7 classes', 'dashClasses': 'DASH ContentProtection mapped to the 7 classes',
          'mpdContentProtectionParsedAndProbeRefusesBeforeAnyMedia': 'protected MPD refused before any media request',
          'hlsSampleAesRefusedWithoutFetchingKey': 'SAMPLE-AES refused without fetching the key',
          'clearKeyPolicySwitch': 'plain AES-128 HLS allowed only behind the policy flag (D-106)', 'initSegmentProtectionBoxes': 'pssh/tenc/sinf boxes in an init segment detected'}.get(m, 'see test name'), 'TC-01212; TC-01213')
for cls in ('DrmClassificationTest', 'CorrelationTest'):
    f = find(BROW[0], BROW[1], cls)
    for m in tests_of(BROW[0], BROW[1], f):
        if cls == 'CorrelationTest' and m not in ('sevenClasses', 'encryptedChildMakesMasterProtected'):
            continue
        drow('Browser-side classification of observed manifests (EME / protected streams)', ':browser (merged; main @7151a19; method names read at 7151a19)', cls, m, MAIN_REF + ' (task :browser:testDebugUnitTest succeeded; the log prints no per-test line)',
             'Passed (task succeeded; no per-test line)',
             {'aes128IdentityIsEncryptedAndFollowsTheSharedPolicy': 'an HLS media playlist with EXT-X-KEY METHOD=AES-128 is classified ENCRYPTED and its downloadable flag equals the shared policy StreamPolicy.CLEAR_KEY_AES128 (D-106: same answer as :streams; the pre-D-106 name at 131d009 was aes128IdentityIsEncryptedAndNotOffered)',
              'sampleAesIsDrm': 'SAMPLE-AES playlist classified as DRM', 'sampleAesCtrAndWidevineKeyFormatAreDrm': 'SAMPLE-AES-CTR and a Widevine KEYFORMAT classified as DRM',
              'contentProtectionIsDrm': 'MPD ContentProtection classified as DRM', 'manifestDrmPropagatesToTheCapturedItem': 'DRM found in a manifest marks the captured item',
              'sevenClasses': 'the seven protection classes are distinguished', 'encryptedChildMakesMasterProtected': 'an encrypted child playlist marks its master protected'}.get(m, 'manifest/request classification logic on fixtures'), 'TC-01218')
for area, why in [('Clear Key workflow (authorized lab)', 'R4 DRM lab not built (P_DRM_LAB); project-made Clear Key content only'),
                  ('Licence server simulator', 'R4; vendor programmes not joined'), ('Licence expiry / renewal behaviour', 'R4 lab item'),
                  ('DRM compatibility across devices (Widevine L1/L3, PlayReady)', 'needs E4 Device lab and vendor terms; R4'),
                  ('Real protected stream refusal on device (WebView EME)', 'needs E2 emulator / E4 device run of the browser module (spike S5)')]:
    D.append({'row': 'DRT-%03d' % (len(D) + 1), 'area_19_6': area, 'module': '—', 'test_class': '—', 'test_method': '—', 'environment': 'none', 'ci_run': '—', 'result': 'NOT RUN',
              'what_it_shows': '', 'what_it_does_not_show': why, 'related_test_cases': 'proposed_test_cases_D105.csv (§19.6 rows)', 'label': 'NOT RUN'})
wb = Workbook(); wb.remove(wb.active)
legend(wb, 'MASTER DRM TEST REPORT — JVM-ONLY (review D105 M-5)', 'Directive §19.6 / §20.2: results that exist today for DRM identification, encryption-metadata parsing and protected-content classification. EVERY result row is a JVM unit test (E1/E2); no emulator, device, CDM or real protected stream was involved. The §19.6 lab items are listed as NOT RUN.',
       'test sources read at the cited commits (git show, read-only); results from GitHub Actions runs 44464971173 (r1a-discovery), 44467087826 (main, per-test lines for :streams-core), 44462917778 (r1b-browser)',
       'JVM-only: under D-107 (2) none of these results can raise a capability above Partially Supported. Per-test PASSED lines exist only for :streams-core; for :discovery and :browser the result is the success of the Gradle test task. No circumvention testing of any kind (Circumvention_Exclusions.md binding).')
sheet(wb, 'Results', list(D[0].keys()), D, {'what_it_shows': 50, 'what_it_does_not_show': 50, 'ci_run': 60, 'area_19_6': 45})
sheet(wb, 'Summary', ['label', 'rows'], [{'label': k, 'rows': v} for k, v in collections.Counter(r['label'] for r in D).items()])
save(wb, 'MASTER_DRM_TEST_REPORT.xlsx')

# ---------------------------------------------------------------- REGRESSION TEST REPORT (partial)
R = []
MODS = [(':core:test', 'core (engine, OT-1…OT-6)', 'FROM-CACHE: Gradle reused the result of an earlier identical run; no test executed in this run, no per-test line'),
        (':downloads:testDebugUnitTest', 'downloads', 'executed; task succeeded; the log prints no per-test line'),
        (':torrent:testDebugUnitTest', 'torrent', 'executed; per-test lines below'),
        (':streams-core:test', 'streams-core', 'executed; per-test lines below'),
        (':browser:testDebugUnitTest', 'browser', 'executed; task succeeded; the log prints no per-test line'),
        (':model:test', 'model', 'NO-SOURCE (no tests in the module)')]
for t, mod, how in MODS:
    st = TASKS.get(t, 'not in log')
    R.append({'row': 'RG-%03d' % (len(R) + 1), 'level': 'module task', 'module': mod, 'task_or_test': t, 'gradle_state': st, 'result': 'Passed (task succeeded)' if st == 'executed' else ('FROM-CACHE (not executed in this run)' if st == 'FROM-CACHE' else st),
              'ci_run': MAIN_REF, 'note': how})
cls_mod = {'MagnetLinkTest': 'torrent', 'PriorityAndTreeTest': 'torrent', 'ProxyAndSessionTest': 'torrent', 'SeedingRulesTest': 'torrent', 'StoreAndCodecTest': 'torrent', 'TorrentNamesTest': 'torrent'}
for (cls, m), res in sorted(PASSED.items()):
    R.append({'row': 'RG-%03d' % (len(R) + 1), 'level': 'test', 'module': cls_mod.get(cls, 'streams-core'), 'task_or_test': '%s > %s' % (cls, m), 'gradle_state': 'executed', 'result': res.title(), 'ci_run': MAIN_REF, 'note': 'per-test line in job log 135367377034'})
for mod, why in [(':discovery', 'branch r1a-discovery is not merged into main; its own CI run 44464971173 passed (not part of this regression run)'),
                 ('Android instrumented tests (emulator API 26/36, E2)', 'no emulator suite ran in run 44467087826 (torrent androidTest was assembled, not run)'),
                 ('Device suites (E4/E5/E6/E7)', 'not run; device lab not available'), ('Functional rig suites (E3)', 'not run'),
                 ('Full §19.7 regression set', 'impossible until :discovery is merged and emulator/device lanes exist')]:
    R.append({'row': 'RG-%03d' % (len(R) + 1), 'level': 'suite', 'module': mod, 'task_or_test': '—', 'gradle_state': '—', 'result': 'NOT RUN', 'ci_run': '—', 'note': why})
wb = Workbook(); wb.remove(wb.active)
npass = sum(1 for v in PASSED.values() if v == 'PASSED'); nfail = sum(1 for v in PASSED.values() if v == 'FAILED')
legend(wb, 'MASTER REGRESSION TEST REPORT — PARTIAL (review D105 M-5)', 'Directive §19.7 / §20.2: the regression results of the integrated main build after the R1b merge (D-107 (1), 0.2.0-r1b.1). PARTIAL: JVM tasks only; per-test results only where the CI log prints them.',
       'GitHub Actions run 44467087826 (main, %s, success; jobs "Licence scan", "Build, test, package", "Publish test APKs"); job log fetched with gh api actions/jobs/135367377034/logs (artifact download blocked by the proxy); extracted lines in tools/src_snapshots/ci_44467087826/test_lines.txt' % MAIN[2],
       'Per-test lines: %d PASSED, %d FAILED (torrent and streams-core only). :core:test was FROM-CACHE (result reused, not re-executed). The "23 SKIPPED" in the log are Gradle tasks, not tests. :discovery, emulator and device suites: NOT RUN. Under D-107 (2) none of these results raises a status above Partially Supported.' % (npass, nfail))
sheet(wb, 'Results', list(R[0].keys()), R, {'ci_run': 60, 'note': 60, 'task_or_test': 60})
sheet(wb, 'Summary', ['result', 'rows'], [{'result': k, 'rows': v} for k, v in collections.Counter(r['result'] for r in R).items()])
save(wb, 'MASTER_REGRESSION_TEST_REPORT.xlsx')
import json as _json
_xs = _json.load(open(M + 'tools/_xlsx_state.json'))
_xs['MASTER_DRM_TEST_REPORT.xlsx'] = ['Legend', 'Results', 'Summary']; _xs['MASTER_REGRESSION_TEST_REPORT.xlsx'] = ['Legend', 'Results', 'Summary']
_json.dump(_xs, open(M + 'tools/_xlsx_state.json', 'w'), indent=1)
print(len(D), collections.Counter(r['label'] for r in D), len(R), npass, nfail, TASKS)
