import csv, io, sys, os
sys.path.insert(0, os.path.dirname(__file__))
from formats_def import FORMATS
from sigs_def import SIGS
from sig_sources import SIG_SOURCES
from ext_sources import EXT_SOURCES

OUT = sys.argv[1]
DATE = "2026-11-19"      # day the detection tests first passed (last_verified of unchanged rows)
UPDATED = "2026-11-25"   # day of the D-107 (2) / review D105 reconciliation
STRUCTURAL = set("""ooxml docx xlsx pptx xps vsix 3mf odf odt ods odp odg epub ora kra apk aab xapk apks apkm ipa msix msixbundle
jar war ear cbz npz usdz kmz scorm imscc ims-package pe pe-dll msdos-exe macho-fat java-class stl h264-es h265-es av1-obu""".split())
TEXT = set("""html xml json yaml csv tsv text svg hls m3u dash-mpd smooth-client-manifest smooth-server-manifest hds-f4m pls xspf asx smil ram qtl
srt webvtt ass ssa ttml scc microdvd vobsub-idx sbv lrc sami rss atom plist-xml fb2 kml gpx geojson gltf collada amf x3d ovf metalink nzb
ics vcard eml mbox mhtml cue stl obj iges ipynb har intel-hex""".split())
ENCRYPTION = {
 "pdf": "Optional: standard security handler (RC4/AES-128/AES-256 via /Encrypt)",
 "zip": "Optional: ZipCrypto or WinZip AES (general-purpose flag bit 0)",
 "7z": "Optional: AES-256 (header and/or data)", "rar": "Optional: AES-128 (RAR4) / AES-256 (RAR5)",
 "docx": "Optional: agile encryption stores the package inside an OLE2 container", "xlsx": "Optional: agile encryption (OLE2 wrapper)", "pptx": "Optional: agile encryption (OLE2 wrapper)",
 "hls": "Optional: AES-128, SAMPLE-AES, SAMPLE-AES-CTR; DRM via KEYFORMAT", "dash-mpd": "Optional: CENC (cenc/cens/cbc1/cbcs) via ContentProtection",
 "mp4": "Optional: Common Encryption (pssh/tenc/sinf boxes)", "mpeg-dash-segment": "Optional: Common Encryption (moof senc/saiz)", "smooth-fragment": "Optional: PIFF/PlayReady",
 "smooth-client-manifest": "Optional: PlayReady ProtectionHeader", "hds-f4m": "Optional: Adobe Access (drmAdditionalHeader)",
 "webm": "Optional: WebM encryption (ContentEncryption, AES-CTR)", "mkv": "Optional: ContentEncryption", "m4a": "Optional: FairPlay (M4P) / CENC", "aax": "Audible DRM",
 "azw": "Optional: Kindle DRM", "kfx": "Usually Kindle DRM", "epub": "Optional: Adobe ADEPT / Readium LCP / Apple FairPlay", "mobi": "Optional: Mobipocket DRM",
 "luks": "Full-volume encryption (LUKS)", "pgp-armored": "OpenPGP", "jks": "Key store protected by password", "apkm": "Optional: vendor-encrypted APKM",
 "asf": "Optional: Windows Media DRM / PlayReady", "wmv": "Optional: Windows Media DRM / PlayReady", "wma": "Optional: Windows Media DRM / PlayReady",
}
P1 = {"video", "audio", "streaming-manifest", "media-segment", "archive", "installer", "document", "image", "subtitle", "ebook"}

sig_by_fmt = {}
for s in SIGS:
    sig_by_fmt.setdefault(s["format_id"], []).append(s["id"])
ids = [f["id"] for f in FORMATS]
assert len(ids) == len(set(ids)), [i for i in ids if ids.count(i) > 1]
for s in SIGS:
    assert s["format_id"] in ids, s
for f in FORMATS:
    assert f["parent"] is None or f["parent"] in ids, f
for x in STRUCTURAL | TEXT:
    assert x in ids, x
sids = [s["id"] for s in SIGS]
assert len(sids) == len(set(sids)), [i for i in sids if sids.count(i) > 1]

def w(name, header, rows, version=1, note="", schema=1, updated=DATE):
    buf = io.StringIO()
    buf.write("# registry=%s; version=%d; schema=%d; updated=%s; %s\n" % (name, version, schema, updated, note))
    cw = csv.writer(buf, lineterminator="\n")
    cw.writerow(header)
    for r in rows:
        cw.writerow(r)
    open(os.path.join(OUT, name + ".csv"), "w").write(buf.getvalue())
    print(name, len(rows))

# ---------------- formats ----------------
# Detection status rule (Decision D-107 (2), review D105 H-1, fix log part 1 H-1 (3)):
#   'Partially Supported' needs a basis that a JVM test exercises AND a source for what is matched:
#     signature    at least one signature rule of the format is verified (evidence class A or C)
#     structural   a structural detector in code (StructuralDetectionTest)
#     text-sniff   the text sniffer (TextSniffTest)
#     extension:<tika|mime-db>  no content method, but Apache Tika or mime-db lists an extension of the format
#   Without one the row is 'Unsupported' (evidence class F): the engine may still offer the format as a
#   Probable candidate, but nothing in this repository proves that the identification is right.
#   Nothing is 'Fully Supported': that needs functional tests on an emulator or device, and none exist yet.
verified_by_fmt = {}
for s_ in SIGS:
    verified_by_fmt.setdefault(s_["format_id"], []).append(SIG_SOURCES[s_["id"]][0] != "F")
rows = []
lowered = []
for f in FORMATS:
    m = []
    if f["id"] in sig_by_fmt: m.append("magic-bytes")
    if f["id"] in STRUCTURAL: m.append("structural")
    if f["id"] in TEXT: m.append("text-sniff")
    content = bool(m)
    if f["extensions"]: m.append("extension")
    if f["mime_types"]: m.append("mime-type")
    if f["parent"]: m.append("parent-refinement")
    basis = []
    if any(verified_by_fmt.get(f["id"], [])): basis.append("signature")
    if f["id"] in STRUCTURAL: basis.append("structural")
    if f["id"] in TEXT: basis.append("text-sniff")
    if not content:
        srcs = sorted({p for e in f["extensions"] for p in EXT_SOURCES[e.lower()].split("+") if p != "none"})
        basis += ["extension:" + p for p in srcs]
    ev = []
    if f["id"] in sig_by_fmt: ev.append("SignatureCoverageTest")
    if f["id"] in STRUCTURAL: ev.append("StructuralDetectionTest")
    if f["id"] in TEXT: ev.append("TextSniffTest")
    ev.append("RegistryConsistencyTest")
    lim = f["limitations"]
    if not content:
        lim = (lim + "; " if lim else "") + "No content signature: identified from extension/MIME only, confidence capped below 'Identified'"
    else:
        lim = (lim + "; " if lim else "") + "Verified with synthetic byte fixtures only (no real-world sample corpus yet)"
    unverified_ids = [x for x in sig_by_fmt.get(f["id"], []) if SIG_SOURCES[x][0] == "F"]
    if unverified_ids:
        lim += "; unverified signature rule(s), evidence class F: " + " ".join(unverified_ids) + " (weak evidence: Probable at most unless corroborated)"
    if basis:
        det, status = "Partially Supported", "Detection Only"
        tstatus = "Passed (synthetic fixtures)" if content else "Passed (extension/MIME lookup only)"
        lim += "; JVM tests only: no emulator or device run (D-107 (2))"
    else:
        det, status = "Unsupported", "Unsupported"
        tstatus = "Not evidenced (unverified signature rule: the test proves the matcher, not the rule)" if content else "Not evidenced (extension/MIME not in Tika or mime-db)"
        lim += "; detection status lowered: no sourced basis (D-107 (2), review D105 H-1)"
        lowered.append(f["id"])
    analysis = "Partially Supported" if f["id"] in ("hls", "dash-mpd", "smooth-client-manifest", "hds-f4m", "zip") else "Unsupported"
    rows.append([f["id"], f["name"], f["category"], f["subcategory"], f["family"], f["parent"] or "",
                 "|".join(f["extensions"]), "|".join(f["mime_types"]), f["specification"], "|".join(m),
                 "none", "Compatible (pure JVM detection; no native code)", "", ENCRYPTION.get(f["id"], ""),
                 status, det, analysis, "Unsupported", "Unsupported", "Unsupported", "Unsupported",
                 tstatus, "|".join(ev), "|".join(basis) if basis else "none", "C" if basis else "F",
                 lim, "docs/UNIVERSAL_ACQUISITION_ARCHITECTURE.md", "P1" if f["category"] in P1 else "P2", DATE if basis else UPDATED])
print("formats lowered to Unsupported:", len(lowered), " ".join(lowered))
w("formats", ["id","name","category","subcategory","family","parent","extensions","mime_types","specification","detection_methods",
              "required_dependencies","android_compatibility","authentication","encryption","support_status","detection_support",
              "analysis_support","download_support","resume_support","processing_support","validation_support","test_status",
              "test_evidence","detection_basis","evidence_class","known_limitations","documentation","priority","last_verified"], rows, version=2, schema=2, updated=UPDATED,
  note="download_support is format-specific acquisition; generic byte transfer is a protocol capability (protocols.csv); "
       "statuses follow D-107 (2): JVM tests cap a capability at Partially Supported; detection_basis = signature (a verified rule) | structural | text-sniff | "
       "extension:tika | extension:mime-db | none (evidence class F: status Unsupported)")

# ---------------- extensions / mime ----------------
ext = {}
mime = {}
for f in FORMATS:
    for e in f["extensions"]:
        ext.setdefault(e.lower(), []).append(f["id"])
    for mt in f["mime_types"]:
        mime.setdefault(mt.lower(), []).append(f["id"])
w("extensions", ["extension", "format_ids", "ambiguous", "source"], [[e, "|".join(v), "true" if len(v) > 1 else "false", EXT_SOURCES[e]] for e, v in sorted(ext.items())],
  version=2, schema=2, updated=UPDATED,
  note="generated from formats.csv; first format id is the default reading; source = tika | mime-db | tika+mime-db | none (Apache Tika globs @6ef8f50, mime-db @ba120a7; none = model knowledge, class F)")
w("mime_types", ["mime_type", "format_ids", "generic"], [[m, "|".join(v), "true" if m in ("application/octet-stream", "application/zip", "text/plain", "application/json", "application/xml", "text/xml") else "false"] for m, v in sorted(mime.items())],
  note="generated from formats.csv; generic types carry little evidence")

# ---------------- signatures ----------------
def off(o):
    if isinstance(o, tuple): return "%d-%d" % o
    return str(o)
rows = []
for s in SIGS:
    cl = []
    for (o, hx, mask) in s["clauses"]:
        hx = hx.upper()
        assert len(hx) % 2 == 0 and all(c in "0123456789ABCDEF?" for c in hx), (s, hx)
        if mask:
            assert len(mask) == len(hx), s
            cl.append("%s:%s/%s" % (off(o), hx, mask.upper()))
        else:
            cl.append("%s:%s" % (off(o), hx))
    cls, src = SIG_SOURCES[s["id"]]
    assert cls in ("A", "C", "F") and src and (cls == "F") == src.startswith("none:"), s["id"]
    rows.append([s["id"], s["format_id"], " & ".join(cl), "%.2f" % s["confidence"], "false" if cls == "F" else "true", cls, src, s["note"]])
assert set(SIG_SOURCES) == set(sids), set(SIG_SOURCES) ^ set(sids)
w("signatures", ["id", "format_id", "clauses", "confidence", "verified", "evidence_class", "source", "note"], rows, version=2, schema=2, updated=UPDATED,
  note="clause = OFFSET:HEX[/MASK]; OFFSET = n | a-b (search window for the pattern start) | -n (from end; needs tail bytes); all clauses must match; "
       "evidence_class A = primary specification or official registry read verbatim, C = Apache Tika / libmagic / format owner's code read verbatim, "
       "F = no primary source (verified=false: weak evidence, at most Probable unless corroborated); source keys are explained in tools/registry-gen/sig_sources.py")

# ---------------- protocols ----------------
P = []
# Schemes that a JVM test names (UrlResolverTest, RegistryConsistencyTest.protocolRegistryCoversTheBriefAndStaysHonest and the
# pipeline tests). A protocol none of whose schemes is in this set gets detection 'Unsupported' (review D105 H-2, fix log
# "For the :discovery owner" item 2). RegistryConsistencyTest.protocolDetectionClaimsAreBackedByATest keeps the same list.
TESTED_SCHEMES = set("http https ftp ftps sftp smb dav davs magnet ed2k ipfs ipns rtmp rtmps rtsp srt data blob rist mms news file content udp".split())
# Detection that does not go through a scheme but is exercised by a test.
NON_SCHEME_DETECTION = {"bittorrent": "SignatureCoverageTest (.torrent rules, sourced)", "metalink": "TextSniffTest (Metalink XML)"}
NOT_TESTED = "Scheme recognition is not exercised by any test: self-reported status lowered (D-107 (2), review D105 H-2)"
def PR(id, name, schemes, cat, port, spec, det, dl, res, adapter, android, auth, lim, status):
    cap = lambda x: "Partially Supported" if x == "Fully Supported" else x   # D-107 (2): JVM tests cap a capability at Partially Supported
    det, dl, res = cap(det), cap(dl), cap(res)
    tested = any(x in TESTED_SCHEMES for x in schemes.split("|") if x) or id in NON_SCHEME_DETECTION
    if det != "Unsupported" and not tested:
        det = "Unsupported"
        lim = lim + "; " + NOT_TESTED
        if status not in ("Requires External Dependency",) or id == "http3":
            status = "Unsupported"
    P.append([id, name, schemes, cat, port, spec, det, dl, res, adapter, android, auth, lim, status, DATE if tested else UPDATED])
CORE_EV = ":core EngineTest, KillResumeTest, OT-1..OT-6 (CI run 44448173078, commit 7e7eb48)"
PR("http", "HTTP/1.1 and HTTP/2", "http", "web", "80", "RFC 9110 / 9112 / 9113", "Fully Supported", "Fully Supported", "Fully Supported", "core.http-segmented",
   "Compatible (OkHttp)", "Optional (cookies/Authorization: R1a wiring pending)", "Resume needs Range support + strong validator; HTTP/3/QUIC not available. JVM tests only (D-107 (2)): no emulator or device run. Evidence: " + CORE_EV, "Partially Supported")
PR("https", "HTTP over TLS", "https", "web", "443", "RFC 9110 / RFC 8446", "Fully Supported", "Fully Supported", "Fully Supported", "core.http-segmented",
   "Compatible (OkHttp, platform TLS)", "Optional", "As http; certificate validation is never disabled. Resume is exercised over plain http (KillResumeTest); over TLS only the download path is (OT-1). JVM tests only (D-107 (2)). Evidence: " + CORE_EV, "Partially Supported")
PR("http3", "HTTP/3 over QUIC", "", "web", "443", "RFC 9114 / RFC 9000", "Partially Supported", "Unsupported", "Unsupported", "", "Requires Cronet or similar (not integrated)", "Optional",
   "Detected only from Alt-Svc/protocol evidence supplied by the caller", "Requires External Dependency")
PR("webdav", "WebDAV", "dav|davs|webdav|webdavs", "web", "80/443", "RFC 4918", "Fully Supported", "Unsupported", "Unsupported", "", "Pure JVM possible", "Usually required", "Plain GET of a WebDAV resource works over http(s); PROPFIND browsing not implemented", "Detection Only")
PR("ftp", "File Transfer Protocol", "ftp", "file-transfer", "21", "RFC 959 / RFC 3659", "Fully Supported", "Unsupported", "Unsupported", "", "Pure JVM library needed", "Optional (anonymous)", "Scheduled R2", "Detection Only")
PR("ftps", "FTP over TLS", "ftps|ftpes", "file-transfer", "990/21", "RFC 4217", "Fully Supported", "Unsupported", "Unsupported", "", "Pure JVM library needed", "Usually required", "Scheduled R2", "Detection Only")
PR("sftp", "SSH File Transfer", "sftp", "file-transfer", "22", "draft-ietf-secsh-filexfer-02", "Fully Supported", "Unsupported", "Unsupported", "", "Pure JVM SSH library needed", "Required", "Scheduled R2", "Detection Only")
PR("scp", "Secure copy", "scp", "file-transfer", "22", "OpenSSH scp", "Fully Supported", "Unsupported", "Unsupported", "", "Pure JVM SSH library needed", "Required", "Scheduled R2", "Detection Only")
PR("smb", "SMB/CIFS", "smb|cifs", "file-transfer", "445", "[MS-SMB2]", "Fully Supported", "Unsupported", "Unsupported", "", "Pure JVM library needed", "Usually required", "Scheduled R2-R3", "Detection Only")
PR("nfs", "Network File System", "nfs", "file-transfer", "2049", "RFC 7530", "Fully Supported", "Unsupported", "Unsupported", "", "No mature Android client library known", "Host-based", "Scheduled R3", "Detection Only")
PR("tftp", "Trivial FTP", "tftp", "file-transfer", "69", "RFC 1350", "Fully Supported", "Unsupported", "Unsupported", "", "Pure JVM possible", "None", "Scheduled R3", "Detection Only")
PR("rsync", "rsync", "rsync", "file-transfer", "873", "rsync protocol (samba.org)", "Fully Supported", "Unsupported", "Unsupported", "", "No JVM implementation known", "Optional", "Scheduled R3", "Detection Only")
PR("afp", "Apple Filing Protocol", "afp", "file-transfer", "548", "Apple AFP 3.x", "Fully Supported", "Unsupported", "Unsupported", "", "Deprecated by Apple", "Required", "Low priority", "Detection Only")
PR("file", "Local file", "file", "local", "", "RFC 8089", "Fully Supported", "Unsupported", "Unsupported", "", "Android: SAF content:// preferred", "Not applicable", "Not an acquisition protocol", "Detection Only")
PR("content", "Android content URI", "content", "local", "", "Android ContentResolver", "Fully Supported", "Unsupported", "Unsupported", "", "Android only", "Permission grant", "Handled by the app layer, not by :discovery", "Detection Only")
PR("magnet", "Magnet URI", "magnet", "p2p", "", "BEP 9 / BEP 53 / magnet-uri draft", "Fully Supported", "Unsupported", "Unsupported", "", "libtorrent4j candidate (R2)", "None", "Parsed (xt btih/btmh, dn, tr, ws, xl, xs, as, kt, so, x.pe); no BitTorrent engine yet", "Analysis Only")
PR("bittorrent", "BitTorrent", "", "p2p", "6881", "BEP 3 / BEP 52", "Partially Supported", "Unsupported", "Unsupported", "", "libtorrent4j candidate (R2)", "None", ".torrent detected by signature; engine scheduled R2", "Detection Only")
PR("ed2k", "eDonkey2000 link", "ed2k", "p2p", "4662", "ed2k link format (de-facto)", "Fully Supported", "Unsupported", "Unsupported", "", "No maintained JVM client known", "None", "File links parsed (name, size, MD4 hash); network client not planned before R4", "Analysis Only")
PR("ipfs", "IPFS", "ipfs", "decentralized", "", "IPFS specs (CID v0/v1)", "Fully Supported", "Unsupported", "Unsupported", "", "Gateway over https possible", "None", "ipfs:// and /ipfs/<cid> gateway paths recognised; CID not validated cryptographically", "Analysis Only")
PR("ipns", "IPNS", "ipns", "decentralized", "", "IPFS IPNS spec", "Fully Supported", "Unsupported", "Unsupported", "", "Gateway over https possible", "None", "Name recognised only", "Detection Only")
PR("rtmp", "RTMP", "rtmp|rtmpt|rtmpe|rtmpte", "streaming-realtime", "1935", "Adobe RTMP 1.0", "Fully Supported", "Unsupported", "Unsupported", "", "Needs native or JVM RTMP client", "Optional", "Real-time: needs a capture workflow, not a file download (Directive §4.5)", "Detection Only")
PR("rtmps", "RTMP over TLS", "rtmps|rtmpts", "streaming-realtime", "443", "Adobe RTMP 1.0", "Fully Supported", "Unsupported", "Unsupported", "", "Needs RTMP client", "Optional", "Real-time capture workflow", "Detection Only")
PR("rtsp", "RTSP", "rtsp|rtspu|rtsps", "streaming-realtime", "554", "RFC 7826 / RFC 2326", "Fully Supported", "Unsupported", "Unsupported", "", "Media3 RTSP extension candidate", "Optional (digest)", "Real-time capture workflow", "Detection Only")
PR("rtp", "RTP", "rtp", "streaming-realtime", "", "RFC 3550", "Fully Supported", "Unsupported", "Unsupported", "", "Needs capture pipeline", "None", "Real-time capture workflow", "Detection Only")
PR("srt", "Secure Reliable Transport", "srt", "streaming-realtime", "", "draft-sharabayko-srt", "Fully Supported", "Unsupported", "Unsupported", "", "Native libsrt (MPL-2.0) would be needed", "Optional passphrase", "Real-time capture workflow", "Detection Only")
PR("rist", "Reliable Internet Stream Transport", "rist", "streaming-realtime", "", "VSF TR-06", "Fully Supported", "Unsupported", "Unsupported", "", "Native librist needed", "Optional", "Real-time capture workflow", "Detection Only")
PR("udp-mpegts", "UDP / multicast MPEG-TS", "udp|rtp+udp", "streaming-realtime", "", "ISO/IEC 13818-1 over UDP", "Fully Supported", "Unsupported", "Unsupported", "", "Android multicast lock needed", "None", "Real-time capture workflow", "Detection Only")
PR("mms", "Microsoft Media Server", "mms|mmsh|mmst|mmsu", "streaming-realtime", "1755", "[MS-MMSP]", "Fully Supported", "Unsupported", "Unsupported", "", "Legacy", "Optional", "Obsolete; detection only", "Detection Only")
PR("icecast", "Icecast/SHOUTcast", "icy", "streaming-realtime", "8000", "ICY over HTTP (de-facto)", "Partially Supported", "Unsupported", "Unsupported", "", "Plain HTTP stream", "None", "icy:// scheme and icy-* response headers recognised; endless stream needs a recording workflow", "Detection Only")
PR("webrtc", "WebRTC", "", "streaming-realtime", "", "W3C WebRTC / RFC 8825", "Unsupported", "Unsupported", "Unsupported", "", "Browser-internal", "Session", "No URI scheme; only browser instrumentation can observe it (R1b)", "Unsupported")
PR("ws", "WebSocket", "ws|wss", "web", "80/443", "RFC 6455", "Fully Supported", "Unsupported", "Unsupported", "", "OkHttp supports WebSocket", "Optional", "Not a file transfer protocol", "Detection Only")
PR("data", "data: URI", "data", "inline", "", "RFC 2397", "Fully Supported", "Unsupported", "Unsupported", "", "Pure JVM", "None", "MIME type, base64 flag and payload length parsed; decoding not implemented", "Analysis Only")
PR("blob", "blob: URL", "blob", "browser", "", "W3C File API §8", "Fully Supported", "Unsupported", "Unsupported", "", "Browser-internal", "Origin-bound", "Only resolvable inside the page that created it (browser module, R1b)", "Detection Only")
PR("nntp", "NNTP / Usenet", "news|nntp|snews|nntps", "distribution", "119/563", "RFC 3977", "Fully Supported", "Unsupported", "Unsupported", "", "Pure JVM possible", "Usually required", "NZB detected by text sniff; client scheduled R3+", "Detection Only")
PR("metalink", "Metalink", "", "distribution", "", "RFC 5854", "Partially Supported", "Unsupported", "Unsupported", "", "Pure JVM", "None", "Metalink XML detected by text sniff; multi-source engine R2+", "Detection Only")
PR("zixi", "Zixi", "zixi", "streaming-realtime", "2088", "Zixi (proprietary)", "Fully Supported", "Unsupported", "Unsupported", "", "Proprietary SDK", "Required", "Proprietary", "Requires External Dependency")
PR("ndi", "NDI", "ndi", "streaming-realtime", "", "NDI SDK (proprietary)", "Fully Supported", "Unsupported", "Unsupported", "", "Proprietary SDK", "None", "LAN video; proprietary", "Requires External Dependency")
PR("gopher", "Gopher", "gopher", "legacy", "70", "RFC 1436", "Fully Supported", "Unsupported", "Unsupported", "", "Pure JVM possible", "None", "Legacy", "Detection Only")
PR("s3", "Amazon S3 URI", "s3", "cloud", "", "AWS CLI s3:// convention", "Fully Supported", "Unsupported", "Unsupported", "", "Official SDK too large; presigned https works", "Required", "Presigned https URLs are handled by http(s); s3:// needs credentials (R3 cloud adapters)", "Requires Authorized Authentication")
PR("gs", "Google Cloud Storage URI", "gs", "cloud", "", "gsutil gs:// convention", "Fully Supported", "Unsupported", "Unsupported", "", "Official API over https", "Required", "Signed https URLs handled by http(s)", "Requires Authorized Authentication")
w("protocols", ["id","name","schemes","category","default_port","specification","detection_support","download_support","resume_support",
                "adapter_id","android_compatibility","authentication","known_limitations","support_status","last_verified"], P,
  version=2, updated=UPDATED,
  note="detection_support = URI/scheme recognition by :discovery, claimed only for schemes a JVM test names (UrlResolverTest, RegistryConsistencyTest); "
       "statuses follow D-107 (2): JVM tests cap a capability at Partially Supported, Fully Supported needs an emulator or device run")

# ---------------- manifests ----------------
M = [
 ["hls-master", "hls", "HLS", "#EXT-X-STREAM-INF / #EXT-X-MEDIA / #EXT-X-I-FRAME-STREAM-INF", "variants counted; live status lives in media playlists", "Partially Supported", "ManifestInspectionTest", "Codec/resolution parsing is R1b (Directive §5.3)"],
 ["hls-media", "hls", "HLS", "#EXTINF / #EXT-X-TARGETDURATION / #EXT-X-MEDIA-SEQUENCE", "VOD when #EXT-X-ENDLIST or PLAYLIST-TYPE:VOD; EVENT/live otherwise", "Partially Supported", "ManifestInspectionTest", "Segment URL extraction is R1b"],
 ["ll-hls", "hls", "Low-Latency HLS", "#EXT-X-PART / #EXT-X-PART-INF / #EXT-X-SERVER-CONTROL", "flagged lowLatency", "Partially Supported", "ManifestInspectionTest", "Blocking reload not implemented"],
 ["dash-static", "dash-mpd", "MPEG-DASH", "<MPD type=\"static\">", "VOD", "Partially Supported", "ManifestInspectionTest", "Representations counted only"],
 ["dash-dynamic", "dash-mpd", "MPEG-DASH", "<MPD type=\"dynamic\">", "live", "Partially Supported", "ManifestInspectionTest", "availabilityStartTime not interpreted"],
 ["ll-dash", "dash-mpd", "Low-Latency DASH", "ServiceDescription/Latency or availabilityTimeOffset", "flagged lowLatency", "Partially Supported", "ManifestInspectionTest", "Heuristic"],
 ["smooth", "smooth-client-manifest", "Microsoft Smooth Streaming", "<SmoothStreamingMedia IsLive=...>", "IsLive attribute", "Partially Supported", "ManifestInspectionTest", "StreamIndex counted only; ProtectionHeader -> PlayReady"],
 ["smooth-server", "smooth-server-manifest", "Microsoft Smooth Streaming (server)", "<smil> with .ism / ISMC references", "n/a", "Detection Only", "TextSniffTest", "Server-side file; clients use the /Manifest URL"],
 ["hds", "hds-f4m", "Adobe HDS", "<manifest xmlns=\"http://ns.adobe.com/f4m/1.0\"> or 2.0", "streamType live/recorded", "Partially Supported", "ManifestInspectionTest", "Bootstrap (abst) not parsed"],
 ["m3u-plain", "m3u", "M3U playlist", "#EXTM3U without HLS tags, or bare URL lines", "n/a", "Detection Only", "TextSniffTest", "Entries not extracted"],
 ["pls", "pls", "PLS", "[playlist] + FileN=", "n/a", "Detection Only", "TextSniffTest", "Entries not extracted"],
 ["xspf", "xspf", "XSPF", "<playlist xmlns=\"http://xspf.org/ns/0/\">", "n/a", "Detection Only", "TextSniffTest", "Entries not extracted"],
 ["asx", "asx", "ASX/WAX/WVX", "<asx version=", "n/a", "Detection Only", "TextSniffTest", "Entries not extracted"],
 ["smil", "smil", "SMIL", "<smil", "n/a", "Detection Only", "TextSniffTest", "Entries not extracted"],
 ["ram", "ram", "RealMedia metafile", "rtsp:// or pnm:// lines", "n/a", "Detection Only", "TextSniffTest", "Low confidence"],
 ["qtl", "qtl", "QuickTime media link", "<?quicktime type=\"application/x-quicktime-media-link\"?>", "n/a", "Detection Only", "TextSniffTest", ""],
]
w("manifests", ["id","format_id","technology","signalling","live_vod_detection","analysis_support","test_evidence","known_limitations"], M)

# ---------------- containers ----------------
CT = [
 ["isobmff", "mp4|m4v|m4a|mov|3gp|3g2|f4v|heif|avif|cr3|mpeg-dash-segment|smooth-fragment", "ISO Base Media File Format", "H.264|H.265|AV1|VP9|MPEG-4 Part 2|ProRes(MOV)", "AAC|ALAC|AC-3|E-AC-3|Opus|FLAC|MP3", "yes (moof/mfra, CMAF)", "HLS fMP4, DASH, Smooth, progressive"],
 ["matroska", "mkv|webm", "Matroska / WebM", "H.264|H.265|AV1|VP8|VP9|Theora|FFV1", "Opus|Vorbis|AAC|FLAC|AC-3|DTS|TrueHD", "yes (WebM DASH)", "DASH WebM, progressive"],
 ["mpeg-ts", "mpeg-ts|m2ts", "MPEG-2 Transport Stream", "H.264|H.265|MPEG-2", "AAC|AC-3|E-AC-3|MP2", "segments", "HLS TS, broadcast"],
 ["mpeg-ps", "mpeg-ps|vobsub-sub", "MPEG-2 Program Stream", "MPEG-1|MPEG-2", "MP2|AC-3|LPCM|DTS", "no", "DVD, VCD"],
 ["riff-avi", "avi", "AVI", "MPEG-4 Part 2|H.264|MJPEG|DV", "MP3|PCM|AC-3", "no", "progressive"],
 ["asf", "asf|wmv|wma|dvr-ms", "ASF", "VC-1|WMV", "WMA", "no", "MMS, progressive"],
 ["flv", "flv", "FLV", "H.264|Sorenson|VP6", "AAC|MP3", "tags", "RTMP, HDS (F4F is ISOBMFF)"],
 ["ogg", "ogg|ogv|opus|vorbis|speex|ogg-flac|ogm", "Ogg", "Theora", "Vorbis|Opus|FLAC|Speex", "pages", "Icecast, progressive"],
 ["mxf", "mxf", "MXF", "MPEG-2|AVC-Intra|DNxHD|JPEG 2000|ProRes", "PCM", "partitions", "broadcast exchange"],
 ["gxf", "gxf", "GXF", "MPEG-2|DV", "PCM", "no", "broadcast"],
 ["dv", "dv", "DV DIF", "DV", "PCM", "no", "camcorders"],
 ["nsv", "nsv", "NSV", "VP6|H.264", "MP3|AAC", "streamable", "SHOUTcast TV"],
 ["wtv", "wtv", "WTV", "MPEG-2|H.264", "AC-3|MP2", "no", "Windows Media Center"],
 ["caf", "caf", "Core Audio Format", "", "ALAC|AAC|PCM|Opus", "no", "Apple"],
 ["wav", "wav|rf64|w64", "RIFF WAVE / RF64 / Wave64", "", "PCM|ADPCM|MP3", "no", "progressive"],
 ["aiff", "aiff", "AIFF/AIFF-C", "", "PCM", "no", "progressive"],
 ["realmedia", "realmedia|realaudio", "RealMedia", "RealVideo", "RealAudio|Cook", "no", "RTSP/PNM"],
 ["ivf", "ivf", "IVF", "VP8|VP9|AV1", "", "no", "test streams"],
 ["mj2", "mj2|jp2", "Motion JPEG 2000", "JPEG 2000", "", "no", "archival"],
]
w("containers", ["id","format_ids","name","video_codecs","audio_codecs","fragmented","delivery"], CT,
  note="codecs listed are what the container can carry; codec identification inside a container is not implemented (R1b/R2)")

# ---------------- DRM ----------------
D = [
 ("widevine", "Widevine Content Protection", "edef8ba9-79d6-4ace-a3c8-27dcd51d21ed", "urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed|com.widevine", True),
 ("playready", "Microsoft PlayReady", "9a04f079-9840-4286-ab92-e65be0885f95", "com.microsoft.playready", True),
 ("fairplay", "Apple FairPlay", "94ce86fb-07ff-4f43-adb8-93d2fa968ca2", "com.apple.streamingkeydelivery", True),
 ("marlin", "Marlin Adaptive Streaming Simple Profile V1.0", "5e629af5-38da-4063-8977-97ffbd9902d4", "com.marlin-drm", True),
 ("primetime", "Adobe Primetime DRM version 4", "f239e769-efa3-4850-9c16-a903c6932efb", "com.adobe.primetime", True),
 ("clearkey-dashif", "Clear Key DASH-IF", "e2719d58-a985-b3c9-781a-b030af78d30e", "org.w3.clearkey", False),
 ("w3c-common-pssh", "W3C Common PSSH box", "1077efec-c0b2-4d02-ace3-3c1e52e2fb4b", "", False),
 ("clearkey-aes128", "Clear Key AES-128", "3ea8778f-7742-4bf9-b18b-e834b2acbd47", "", False),
 ("clearkey-sample-aes", "Clear Key SAMPLE-AES", "be58615b-19c4-4684-88b3-c8c57e99e957", "", False),
 ("abv", "ABV DRM (MoDRM)", "6dd8b3c3-45f4-4a68-bf3a-64168d01a4a6", "", True),
 ("alticast", "Alticast", "616c7469-6361-7374-2d50-726f74656374", "", True),
 ("arris-titanium", "Arris Titanium", "279fe473-512c-48fe-ade8-d176fee6b40f", "", True),
 ("chinadrm", "ChinaDRM", "3d5e6d35-9b9a-41e8-b843-dd3c6e72c42c", "", True),
 ("cmla", "CMLA (OMA DRM)", "644fe7b5-260f-4fad-949a-0762ffb054b4", "", True),
 ("commscope-titanium-v3", "Commscope Titanium V3", "37c33258-7b99-4c7e-b15d-19af74482154", "", True),
 ("corecrypt", "CoreCrypt", "45d481cb-8fe0-49c0-ada9-ab2d2455b2f2", "", True),
 ("digicap", "DigiCAP SmartXess", "dcf4e3e3-62f1-5818-7ba6-0a6fe33ff3dd", "", True),
 ("divx", "DivX DRM Series 5", "35bf197b-530e-42d7-8b65-1b4bf415070f", "", True),
 ("irdeto", "Irdeto Content Protection", "80a6be7e-1448-4c37-9e70-d5aebe04c8d2", "", True),
 ("mobitv", "MobiTV DRM", "6a99532d-869f-5922-9a91-113ab7b1e2f3", "", True),
 ("nagra-prm", "Nagra MediaAccess PRM 3.0", "adb41c24-2dbf-4a6d-958b-4457c0d27b95", "", True),
 ("nagra-oneway", "Nagra One-way hardware DRM", "66472929-a568-69b6-53a2-352f951475e7", "", True),
 ("securemedia", "SecureMedia", "1f83e1e8-6ee9-4f0d-ba2f-5ec4e3ed1a66", "", True),
 ("securemedia-steelknot", "SecureMedia SteelKnot", "992c46e6-c437-4899-b6a0-50fa91ad0e39", "", True),
 ("videoguard", "Synamedia/Cisco/NDS VideoGuard DRM", "a68129d3-575b-4f1a-9cba-3223846cf7c3", "", True),
 ("udrm", "Unitend DRM (UDRM)", "aa11967f-cc01-4a4a-8e99-c5d3dddfea2d", "", True),
 ("verimatrix", "Verimatrix VCAS", "9a27dd82-fde2-4725-8cbc-4234aa06ec09", "", True),
 ("viaccess-orca", "Viaccess-Orca DRM (VODRM)", "b4413586-c58c-ffb0-94a5-d4896c1af6c3", "", True),
 ("visioncrypt", "VisionCrypt", "793b7956-9f94-4946-a942-23e7ef7e44b4", "", True),
]
rows = []
for id, name, uid, kf, commercial in D:
    rows.append([id, name, uid.lower(), kf, "true" if commercial else "false",
                 "DRM protected" if commercial else "Requires license",
                 "DASH-IF content protection identifiers (dashif.org/identifiers/content_protection), fetched " + DATE, DATE,
                 "Partially Supported",
                 "Protected / Not Downloadable" if commercial else "Detection Only",
                 "Detection of signalling only; no license acquisition, no key extraction, no decryption (Directive §7.3)" if commercial else
                 "Authorized Clear Key test laboratory scheduled R4 (D-105 (d)); detection only today"])
w("drm_systems", ["id","name","system_id","hls_keyformats","commercial","drm_class","verified_against","verification_date","detection_support","support_status","notes"], rows,
  note="system IDs verified against the DASH-IF list on the update date; CMLA id lower-cased from the published value")

# ---------------- encryption ----------------
E = [
 ["aes-128-hls", "HLS AES-128 (full segment, CBC)", "#EXT-X-KEY:METHOD=AES-128", "RFC 8216 §4.3.2.4", "AES-128-CBC", "Encrypted with authorized key access", "Partially Supported", "Unsupported", "Key fetched from the playlist's key URI with the user's own session; decryption not implemented"],
 ["sample-aes-hls", "HLS SAMPLE-AES", "#EXT-X-KEY:METHOD=SAMPLE-AES", "Apple HLS Sample Encryption", "AES-128-CBC (sample)", "Encrypted with authorized key access", "Partially Supported", "Unsupported", "With KEYFORMAT of a DRM system it is DRM protected"],
 ["sample-aes-ctr-hls", "HLS SAMPLE-AES-CTR", "#EXT-X-KEY:METHOD=SAMPLE-AES-CTR", "draft-pantos-hls-rfc8216bis", "AES-128-CTR (sample)", "DRM protected", "Partially Supported", "Unsupported", "Used with Widevine/PlayReady KEYFORMATs"],
 ["cenc", "Common Encryption 'cenc'", "schm=cenc / value=\"cenc\"", "ISO/IEC 23001-7", "AES-128-CTR full sample", "Unknown protection mechanism", "Partially Supported", "Unsupported", "Class depends on the DRM system signalled with it"],
 ["cens", "Common Encryption 'cens'", "schm=cens", "ISO/IEC 23001-7", "AES-128-CTR pattern", "Unknown protection mechanism", "Unsupported", "Unsupported", "No test exercises it (registry presence only): detection lowered (D-107 (2))"],
 ["cbc1", "Common Encryption 'cbc1'", "schm=cbc1", "ISO/IEC 23001-7", "AES-128-CBC full sample", "Unknown protection mechanism", "Unsupported", "Unsupported", "No test exercises it (registry presence only): detection lowered (D-107 (2))"],
 ["cbcs", "Common Encryption 'cbcs'", "schm=cbcs", "ISO/IEC 23001-7", "AES-128-CBC pattern", "Unknown protection mechanism", "Partially Supported", "Unsupported", "Also used by FairPlay"],
 ["piff", "PIFF sample encryption", "uuid box A2394F52-5A9B-4F14-A244-6C427C648DF4", "Microsoft PIFF 1.1", "AES-128-CTR", "DRM protected", "Unsupported", "Unsupported", "PlayReady pre-CENC; uuid box not scanned yet"],
 ["webm-encryption", "WebM encryption", "ContentEncryption (EBML 0x5035)", "WebM encryption spec", "AES-128-CTR", "Unknown protection mechanism", "Unsupported", "Unsupported", "EBML element scan not implemented"],
 ["zip-traditional", "ZipCrypto", "general purpose flag bit 0", "APPNOTE 6.3.10 §6.1", "PKWARE stream cipher", "Encrypted with authorized key access", "Partially Supported", "Unsupported", "Password held by the user; weak cipher"],
 ["zip-aes", "WinZip AES", "compression method 99 + extra field 0x9901", "WinZip AE-1/AE-2", "AES-128/192/256-CTR", "Encrypted with authorized key access", "Unsupported", "Unsupported", "No test exercises it: detection lowered (D-107 (2))"],
 ["pdf-standard", "PDF standard security handler", "/Encrypt in the trailer", "ISO 32000-2 §7.6", "RC4 / AES-128 / AES-256", "Encrypted with authorized key access", "Partially Supported", "Unsupported", "Seen only if /Encrypt lies inside the inspected bytes"],
 ["7z-aes", "7z AES-256", "coder 06F10701", "7-Zip", "AES-256-CBC", "Encrypted with authorized key access", "Unsupported", "Unsupported", "Header parsing not implemented"],
 ["rar-aes", "RAR AES", "RAR5 encryption header", "RARLAB", "AES-256", "Encrypted with authorized key access", "Unsupported", "Unsupported", "Header parsing not implemented"],
 ["aes-256-generic", "AES-256 (generic)", "container-specific", "FIPS 197", "AES-256", "Encrypted with authorized key access", "Unsupported", "Unsupported", "Registry entry for research; no generic detection possible"],
 ["aes-gcm", "AES-GCM", "container-specific", "NIST SP 800-38D", "AES-GCM", "Unknown protection mechanism", "Unsupported", "Unsupported", "Mostly transport-level (TLS); not a file signal"],
 ["luks", "LUKS volume encryption", "LUKS header", "LUKS2 spec", "aes-xts (typical)", "Encrypted with authorized key access", "Partially Supported", "Unsupported", "Detected via signature"],
]
w("encryption_schemes", ["id","name","signalling","specification","cipher","default_class","detection_support","decryption_support","notes"], E,
  version=2, updated=UPDATED,
  note="decryption_support stays Unsupported: no decryption in :discovery; no DRM circumvention (Directive §7.3); detection_support follows D-107 (2): "
       "Partially Supported where a JVM test exercises the signal (ProtectionTest, ManifestInspectionTest), Unsupported where none does")
