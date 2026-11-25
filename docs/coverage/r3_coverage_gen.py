#!/usr/bin/env python3
"""Generates R3_COVERAGE.csv and R3_COVERAGE.md from the R3 scope CSV (Directive §25 coverage audit).
Usage: python3 r3_coverage_gen.py <R3_scope_all.csv> <out_dir>
'before' = state of main at the audit (commit 0dde90b); 'after' = state of branch team-r3."""
import csv, sys, collections

R3 = "r3"
R2A = "owned by Team R2a (engine/network)"
R2B = "owned by Team R2b (browser/UI)"
R4 = "owned by Team R4 (plug-ins, cloud, extractors)"
PROTO = "owned by :protocols team"
MEDIA = "owned by :media team"
UPD = "owned by :updater team"
ND, PA, DN = "NOT DONE", "PARTIAL", "DONE"

# ---- defaults per category code (first token of the category) ----
CAT_DEFAULT = {
    "A1": (R2A, ND, "engine"), "A2": (PROTO, ND, "protocols"), "A3": (R2A, ND, "network"),
    "A4": (R3, ND, "torrent"), "A5": (R3, ND, "remote"), "A6": (R2A, ND, "queues"),
    "B1": (R3, ND, "links"), "B2": (R2B, ND, "browser"), "B3": (MEDIA, ND, "media"),
    "B4": (R3, ND, "grabber"), "B5": (R3, ND, "archive"), "B6": (R3, ND, "rules"),
    "B7": (R4, ND, "hosters"), "C1": (R2B, ND, "ui"), "C2": (R2B, ND, "ui"), "C3": (R2B, ND, "ui"),
    "C4": (R2B, ND, "ui"), "C5": (R2B, ND, "ui"), "C6": (R2B, ND, "ui"), "C7": (R3, ND, "stats"),
    "C8": (R2B, ND, "ui"), "C9": (UPD, ND, "release"), "INNOVATION": (UPD, ND, "updater"),
    "NEW:": (R4, ND, "discovery"),
}
SUB_DEFAULT = {
    ("A2", "Developer sources"): (R4, ND, "cloud"), ("A2", "Object stores"): (R4, ND, "cloud"),
    ("A5", "Captcha"): (R4, ND, "hosters"),
    ("B1", "Desktop browser integration"): (R2B, ND, "browser"),
    ("B4", "Galleries and social"): (R4, ND, "extractors"),
    ("B5", "Conversion"): (MEDIA, ND, "media"), ("B5", "Casting"): (R2B, ND, "ui"),
    ("B5", "Tagging and library"): (MEDIA, ND, "media"), ("B5", "External tools"): (MEDIA, ND, "media"),
}

# ---- 'before' overrides: id -> (owner or None, status, package or None, evidence on main) ----
B = {}
def b(ids, owner, status, pkg, ev):
    for i in ids.split(): B[i] = (owner, status, pkg, ev)

# A1 engine (R2a) — evidence on main
b("A-0124", None, DN, None, "core/engine/RateLimiter.kt (token bucket) + core tests")
b("A-0116", None, DN, None, "model AddRequest.speedLimitBytesPerSecond; ADR-017 per-task limiter in SegmentedDownloader")
b("R-0023 R-0039", None, PA, None, "core/engine/RetryPolicy.kt: exponential back-off, jitter, Retry-After, budget; no user-set error classes")
b("A-0024", None, PA, None, "core/engine/SpeedFloorWatchdog.kt + OT4 read-timeout watchdog")
b("A-0005", None, PA, None, "OkHttp connection pool in core/transport/OkHttpTransport.kt")
b("A-0145", None, PA, None, "DownloadsApi.refreshLink (manual, verified); no automatic refresh")
b("A-0109 A-0107", None, PA, None, "downloads/engine/Sources.kt mirrors + failover; no detection by name/size")
b("R-0028 R-0008", None, PA, None, "ETag/If-Range used for resume (core/engine/VerifiedResume.kt); no timestamping mode")
b("R-0016", None, PA, None, "core/engine/Probe.kt follows redirects; no chain record/credential policy")
# r3-owned rows inside A1
b("A-0139", R3, ND, "links", "no link checker on main")
b("A-0126 R-0012", R3, ND, "rules", "no quota on main")
b("A-0121 A-0120", R3, ND, "rules", "only one daily window (core/engine/Schedule.kt)")
b("A-0096", R3, PA, "archive", "core/util/Checksums.kt verifies a user hash (sha/md5); no CRC/SFV")
b("A-0045", R3, ND, "archive", "no split-file capture on main")
# A2
b("A-0152", None, PA, None, "OkHttp negotiates HTTP/2 by ALPN (core/transport/OkHttpTransport.kt); no user control")
b("A-0217", R3, ND, "feeds", "no feed reader on main")
# A3
b("S-0080", None, DN, None, "core/engine/Rules.kt PortalWait + downloads/net/NetworkMonitor.kt (validated capability)")
b("R-0010", None, PA, None, "connect/read timeouts in OkHttpTransport.kt; not user-set separately")
b("R-0031", None, PA, None, "SOCKS5/HTTP proxy, fail-closed, bypass test OT3; no chaining")
b("A-0289 R-0029 R-0051 A-0279 A-0285 R-0030", R3, ND, "accounts", "headers per task only (AddRequest.headers); no account store")
b("S-0051", R3, ND, "accounts", "not built: a helper command would run an external program; not available to an Android app")
# A4 torrent
b("ODM-0859", None, DN, None, "torrent/logic/FileTree.kt + TorrentAddDialog.kt file selection")
b("FLD-0072 FLD-0075 TTL-0066 S-0059 S-0060 A-0398", R3, ND, "feeds", "no RSS on main")
b("A-0386 S-0053 A-0298", R3, ND, "torrent-tools", "no torrent creation / safe bencode reader in pure JVM on main")
b("A-0360 A-0361", R3, ND, "rules", "no categories/tags on main")
b("A-0376 A-0378 A-0377", R3, ND, "rules", "torrent speed limits exist (torrent/logic/SettingsCodec.kt); no alternative limits, schedule or caps")
b("A-0302", None, PA, None, "magnet ws= parsed (torrent/logic/MagnetLink.kt); libtorrent handles url-list; no test")
# A5
b("A-0497 A-0500", R3, PA, "links", "DownloadsApi.exportJson/importLinks (queue + settings, no partial data)")
b("A-0453", R2A, ND, "network", "none")
# A6 — r3 takes pure rules
b("A-0533 A-0535 S-0036 R-0024 S-0032 A-0548", R2A, ND, "queues", "single FIFO queue (core/engine/QueueSelector.kt)")
# B1
b("B-0122", None, DN, None, "core/ops/LinkList.kt ExportFormat + DownloadsApi.exportJson/importLinks")
b("B-0124 B-0125 B-0126 B-0128 B-0130", None, ND, None, "LinkListParser reads text/CSV/own JSON only")
b("R-0103", R2B, ND, "browser", "none")
b("B-0099 B-0109", None, ND, None, "none")
b("B-0036", R2B, ND, "ui", "none (hardware-keyboard shortcut)")
b("B-0164", None, PA, None, "magnet scheme handled (AndroidManifest); no thunder/ed2k/motrix decoding")
# B3
b("B-0425", None, DN, None, "streams-core/drm/ProtectionClassifier.kt + browser DrmClassificationTest (refusal)")
b("B-0359 B-0360 B-0362", None, PA, None, "streams-core hls/HlsPlaylists.kt (EXT-X-MAP, discontinuity), dash/DashMpd.kt (dynamic detected)")
# B4
b("B-0473 B-0479", R2B, ND, "browser", "none")
b("B-0447", R2B, ND, "browser", "needs the WebView engine; not in a pure-JVM crawler")
# B5
b("B-0558", None, PA, None, "core/util/Conflicts.kt duplicate-link policy; no archive-file record")
# B6
b("B-0629", R2A, ND, "engine", "none")
b("B-0680", None, PA, None, "torrent/android/WatchFolderScanner.kt (torrent files only)")
# B7
b("B-0703 B-0706", R3, ND, "accounts", "none")
b("B-0734 B-0731 B-0732", R3, ND, "links", "none")
# C4/C5/C6
b("S-0026 S-0040 C-0308 C-0301 C-0257", R3, ND, "rules", "none")
b("C-0356", R3, PA, "links", "own format done (ExportFormat); nothing from other managers")
b("S-0100 S-0029", R3, ND, "rpc", "no served endpoint on main")
b("C-0401", R3, ND, "rules", "none")
b("S-0017", R2A, PA, "network", "downloads/SecretBox.kt encrypts stored proxy specs (stored, not memory-only)")
# C7
b("S-0027 X-0010 C-0431", R2B, ND, "ui", "diagnostic report exists (downloads/ops/Reports.kt)")
b("S-0105", R2A, ND, "network", "none")
# NEW content detection (on main in :discovery)
b("R-0089 R-0088 R-0094 R-0095 R-0096 R-0097 R-0098 R-0093 R-0091", None, DN, None, "discovery registry signatures.csv/formats.csv + SignatureCoverageTest")
b("R-0084", None, PA, None, "discovery/detect/ZipInspector.kt (ZIP containers); OLE2 by signature only")
b("R-0099", None, DN, None, "discovery/detect/TextSniffer.kt + TextSniffTest")
b("R-0090", None, PA, None, "discovery/detect/StructuralDetectors.kt")
b("R-0082", None, PA, None, "discovery/detect/SignatureMatcher.kt (offset rules; no nested/indirect rules)")
b("R-0092", None, PA, None, "parquet in registry; tail evidence in downloads/engine/Discovery.kt")
b("R-0018", None, PA, None, "core/util/FileNames.withExtension from MIME")
b("R-0100", None, PA, None, "some disk-image/firmware signatures in signatures.csv")

# ---- 'after' on branch team-r3: id -> (status, evidence) ----
A = {}
def a(ids, status, ev):
    for i in ids.split(): A[i] = (status, ev)
try:
    from r3_after import fill
    fill(a, DN, PA, ND)
except ImportError:
    pass

def main():
    src, out = sys.argv[1], sys.argv[2]
    rows = list(csv.DictReader(open(src, encoding="utf-8")))
    res = []
    for r in rows:
        code = r["category"].split()[0]
        owner, status, pkg = SUB_DEFAULT.get((code, r["subcategory"]), CAT_DEFAULT[code])
        ev = "no implementation found on main"
        if r["our_id"] in B:
            o, s, p, e = B[r["our_id"]]
            owner, status, pkg, ev = o or owner, s, p or pkg, e
        after, aev = A.get(r["our_id"], (status, ""))
        if r["our_id"] in A and owner != R3:
            owner = R3
        res.append(dict(our_id=r["our_id"], feature_en=r["feature_en"], category=r["category"], subcategory=r["subcategory"],
                        priority=r["priority"], fr_id=r["fr_id"], owner=owner, package=pkg, status_before=status,
                        evidence_before=ev, status_after=after, evidence_after=aev))
    cols = list(res[0].keys())
    with open(f"{out}/R3_COVERAGE.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=cols); w.writeheader(); w.writerows(res)
    def count(key, only=None):
        return collections.Counter(x[key] for x in res if only is None or only(x))
    mine = lambda x: x["owner"] == R3
    L = ["# Team R3 coverage audit (desktop parity)", "",
         f"Scope: {len(res)} rows of R3_scope_all.csv. No row is Held / Not scheduled (all IN SCOPE). "
         "`before` = main at the audit, `after` = branch team-r3. DONE = code + JVM tests + reachable from the app (Settings → Desktop tools). "
         "PARTIAL = logic + JVM tests in a pure module that is not (fully) wired into the app, or only part of the row. "
         "Nothing here has had an emulator or device test, so for users every row is at most «Partially Supported» (D-107). "
         "CI was not run for the later commits (GitHub Actions billing block); modules were compiled and tested locally with Kotlin 2.0.21.", "",
         "| | DONE | PARTIAL | NOT DONE |", "|---|---|---|---|"]
    for label, key, flt in (("All rows — before", "status_before", None), ("All rows — after", "status_after", None),
                            ("Rows owned by r3 — before", "status_before", mine), ("Rows owned by r3 — after", "status_after", mine)):
        c = count(key, flt); L.append(f"| {label} | {c[DN]} | {c[PA]} | {c[ND]} |")
    L += ["", "## Owners", "", "| Owner | Rows |", "|---|---|"]
    for o, n in count("owner").most_common(): L.append(f"| {o} | {n} |")
    L += ["", "## r3 packages", "", "| Package | Rows | DONE | PARTIAL | NOT DONE |", "|---|---|---|---|---|"]
    pk = collections.defaultdict(collections.Counter)
    for x in res:
        if mine(x): pk[x["package"]][x["status_after"]] += 1
    for p, c in sorted(pk.items()): L.append(f"| {p} | {sum(c.values())} | {c[DN]} | {c[PA]} | {c[ND]} |")
    L += ["", "## r3 rows", "", "| ID | P | Feature | Package | Before | After | Evidence |", "|---|---|---|---|---|---|---|"]
    for x in sorted((x for x in res if mine(x)), key=lambda x: (x["package"], x["our_id"])):
        L.append(f"| {x['our_id']} | {x['priority']} | {x['feature_en'][:70].replace('|','/')} | {x['package']} | {x['status_before']} | {x['status_after']} | {(x['evidence_after'] or x['evidence_before']).replace('|','/')} |")
    L += ["", "## Rows of other owners (audited on main, not built by r3)", "", "| ID | P | Feature | Owner | Status on main | Evidence |", "|---|---|---|---|---|---|"]
    for x in sorted((x for x in res if not mine(x)), key=lambda x: (x["owner"], x["our_id"])):
        L.append(f"| {x['our_id']} | {x['priority']} | {x['feature_en'][:70].replace('|','/')} | {x['owner'].replace('owned by ','')} | {x['status_before']} | {x['evidence_before'].replace('|','/')} |")
    open(f"{out}/R3_COVERAGE.md", "w", encoding="utf-8").write("\n".join(L) + "\n")
    for label, key, flt in (("before", "status_before", None), ("after", "status_after", None), ("r3 before", "status_before", mine), ("r3 after", "status_after", mine)):
        print(label, dict(count(key, flt)))
    print(count("owner"))
main()
