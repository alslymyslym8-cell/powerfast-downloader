#!/usr/bin/env python3
"""
Self-made fixtures for the media E2E suite (no third-party content): tiny generated media (ffmpeg), documents,
archives, an extensionless file, an HTML login page served as .zip, HLS (TS and fMP4) and DASH streams, and the
HTML pages the built-in browser opens. Writes <root>/routes.json: path -> {file, type, sha256, size}.
Standard library + ffmpeg only.
"""
import argparse
import hashlib
import io
import json
import os
import shutil
import subprocess
import zipfile

T = {
    ".mp4": "video/mp4", ".mp3": "audio/mpeg", ".jpg": "image/jpeg", ".pdf": "application/pdf",
    ".zip": "application/zip", ".docx": "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    ".m3u8": "application/vnd.apple.mpegurl", ".mpd": "application/dash+xml", ".ts": "video/mp2t",
    ".m4s": "video/iso.segment", ".html": "text/html; charset=utf-8", ".js": "text/javascript",
}

FF = ["ffmpeg", "-y", "-hide_banner", "-loglevel", "error"]
SRC_AV = ["-f", "lavfi", "-i", "testsrc2=size=640x360:rate=25", "-f", "lavfi", "-i", "sine=frequency=440:sample_rate=44100"]
X264 = ["-c:v", "libx264", "-preset", "ultrafast", "-profile:v", "baseline", "-pix_fmt", "yuv420p", "-g", "50"]


def ff(args, cwd=None):
    r = subprocess.run(FF + args, cwd=cwd, capture_output=True, timeout=300)
    if r.returncode != 0:
        raise SystemExit("ffmpeg failed: %s\n%s" % (" ".join(args), r.stderr.decode()[-2000:]))


def pdf_bytes(text):
    objs = ["<< /Type /Catalog /Pages 2 0 R >>", "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
            "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 300 144] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>"]
    stream = "BT /F1 18 Tf 20 70 Td (%s) Tj ET" % text
    objs.append("<< /Length %d >>\nstream\n%s\nendstream" % (len(stream), stream))
    objs.append("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>")
    out, offs = io.BytesIO(), []
    out.write(b"%PDF-1.4\n%\xe2\xe3\xcf\xd3\n")
    for i, o in enumerate(objs, 1):
        offs.append(out.tell())
        out.write(("%d 0 obj\n%s\nendobj\n" % (i, o)).encode("latin-1"))
    x = out.tell()
    out.write(("xref\n0 %d\n0000000000 65535 f \n" % (len(objs) + 1)).encode())
    for o in offs:
        out.write(("%010d 00000 n \n" % o).encode())
    out.write(("trailer\n<< /Size %d /Root 1 0 R >>\nstartxref\n%d\n%%%%EOF\n" % (len(objs) + 1, x)).encode())
    return out.getvalue()


def zip_bytes(entries):
    b = io.BytesIO()
    with zipfile.ZipFile(b, "w", zipfile.ZIP_DEFLATED) as z:
        for name, data in entries:
            z.writestr(zipfile.ZipInfo(name, (2026, 11, 25, 0, 0, 0)), data)
    return b.getvalue()


DOCX = [
    ("[Content_Types].xml", '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
     '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">'
     '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>'
     '<Default Extension="xml" ContentType="application/xml"/>'
     '<Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>'
     '</Types>'),
    ("_rels/.rels", '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
     '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'
     '<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>'
     '</Relationships>'),
    ("word/document.xml", '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
     '<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body><w:p><w:r>'
     '<w:t>PowerFast E2E report fixture</w:t></w:r></w:p></w:body></w:document>'),
]

LOGIN_HTML = """<!DOCTYPE html>
<html><head><meta charset="utf-8"><title>Sign in</title></head>
<body><h1>Sign in to continue</h1>
<form method="post" action="/login"><label>User <input name="user"></label>
<label>Password <input name="password" type="password"></label><button type="submit">Sign in</button></form>
</body></html>
"""

# The image is the first element, full width and 300 CSS px high, so the driver can long-press it at a known place
# when the WebView exposes no accessibility nodes.
MEDIA_HTML = """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>PF E2E media page</title>
<style>body{margin:0;font-family:sans-serif} img{display:block;width:100vw;height:300px;object-fit:cover}
video,audio{display:block;width:100%;margin:8px 0} iframe{width:100%;height:220px;border:0}</style></head>
<body>
<img id="photo" src="/m/photo.jpg" alt="pf-photo">
<p>PF E2E media page</p>
<video id="v" src="/m/clip.mp4" controls preload="metadata" width="320" height="180"></video>
<audio id="a" src="/m/tone.mp3" controls preload="metadata"></audio>
<iframe src="/frame.html" title="pf-frame"></iframe>
</body></html>
"""

FRAME_HTML = """<!DOCTYPE html>
<html><head><meta charset="utf-8"><title>PF E2E frame</title></head>
<body style="margin:0"><video src="/m/frameclip.mp4" controls preload="metadata" width="320" height="180"></video></body></html>
"""

# Loads the HLS stream the way a JS player does: fetch() of the master playlist, then of the first media playlist.
HLSJS_HTML = """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>PF E2E HLS page</title></head>
<body><h1>PF E2E HLS page</h1><p id="s">loading</p><video id="v" controls width="320" height="180"></video>
<script>
(async function(){
  try {
    const m = await fetch('/hls/master.m3u8'); const t = await m.text();
    const first = t.split('\\n').find(l => l && !l.startsWith('#'));
    const v = await fetch('/hls/' + first); const vt = await v.text();
    document.getElementById('s').textContent = 'fetched ' + t.length + '+' + vt.length;
  } catch (e) { document.getElementById('s').textContent = 'error ' + e; }
})();
</script></body></html>
"""


def hls(root, name, seg_type):
    d = os.path.join(root, name)
    os.makedirs(d, exist_ok=True)
    variants = (("v360", "640x360", "400k", 'avc1.42c01e'), ("v180", "320x180", "150k", 'avc1.42c00c'))
    for v, size, br, _ in variants:
        args = SRC_AV + ["-t", "8", "-vf", "scale=%s" % size.replace("x", ":")] + X264 + \
            ["-b:v", br, "-c:a", "aac", "-b:a", "64k", "-ac", "2", "-f", "hls", "-hls_time", "2", "-hls_playlist_type", "vod"]
        if seg_type == "fmp4":
            args += ["-hls_segment_type", "fmp4", "-hls_fmp4_init_filename", v + "_init.mp4",
                     "-hls_segment_filename", v + "_%03d.m4s"]
        else:
            args += ["-hls_segment_filename", v + "_%03d.ts"]
        ff(args + [v + ".m3u8"], cwd=d)
    lines = ["#EXTM3U", "#EXT-X-VERSION:%d" % (7 if seg_type == "fmp4" else 3), "#EXT-X-INDEPENDENT-SEGMENTS"]
    for v, size, br, codec in variants:
        bw = int(br[:-1]) * 1000 + 70000
        lines += ['#EXT-X-STREAM-INF:BANDWIDTH=%d,RESOLUTION=%s,CODECS="%s,mp4a.40.2"' % (bw, size, codec), v + ".m3u8"]
    open(os.path.join(d, "master.m3u8"), "w").write("\n".join(lines) + "\n")


def dash(root):
    d = os.path.join(root, "dash")
    os.makedirs(d, exist_ok=True)
    args = SRC_AV + ["-t", "8", "-map", "0:v", "-map", "0:v", "-map", "1:a",
                     "-filter:v:0", "scale=640:360", "-filter:v:1", "scale=320:180"] + X264 + \
        ["-b:v:0", "400k", "-b:v:1", "150k", "-c:a", "aac", "-b:a", "64k", "-ac", "2",
         "-f", "dash", "-seg_duration", "2", "-use_template", "1", "-use_timeline", "0",
         "-init_seg_name", "init-$RepresentationID$.m4s", "-media_seg_name", "chunk-$RepresentationID$-$Number%03d$.m4s",
         "-adaptation_sets", "id=0,streams=v id=1,streams=a", "manifest.mpd"]
    ff(args, cwd=d)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", required=True)
    a = ap.parse_args()
    root = os.path.abspath(a.root)
    shutil.rmtree(root, ignore_errors=True)
    for sub in ("m", "f"):
        os.makedirs(os.path.join(root, sub))
    # progressive media
    ff(SRC_AV + ["-t", "3"] + X264 + ["-c:a", "aac", "-b:a", "64k", "-movflags", "+faststart", "m/clip.mp4"], cwd=root)
    ff(["-f", "lavfi", "-i", "testsrc=size=320x240:rate=25", "-f", "lavfi", "-i", "sine=frequency=660:sample_rate=44100",
        "-t", "2"] + X264 + ["-c:a", "aac", "-b:a", "64k", "-movflags", "+faststart", "m/frameclip.mp4"], cwd=root)
    ff(["-f", "lavfi", "-i", "sine=frequency=550:sample_rate=44100", "-t", "3", "-c:a", "libmp3lame", "-b:a", "64k", "m/tone.mp3"], cwd=root)
    ff(["-f", "lavfi", "-i", "testsrc2=size=800x500", "-frames:v", "1", "-q:v", "4", "m/photo.jpg"], cwd=root)
    # documents / archives (served under /f/; the Add-sheet fixtures, also by the same bytes under misleading names)
    open(os.path.join(root, "f/doc.pdf"), "wb").write(pdf_bytes("PowerFast E2E PDF"))
    open(os.path.join(root, "f/archive.zip"), "wb").write(zip_bytes([("readme.txt", "PowerFast E2E zip\n")]))
    open(os.path.join(root, "f/report.docx"), "wb").write(zip_bytes(DOCX))
    open(os.path.join(root, "f/noext"), "wb").write(pdf_bytes("PowerFast E2E extensionless PDF"))
    open(os.path.join(root, "f/login.zip"), "w").write(LOGIN_HTML)
    for n, s in (("media.html", MEDIA_HTML), ("frame.html", FRAME_HTML), ("hlsjs.html", HLSJS_HTML)):
        open(os.path.join(root, n), "w").write(s)
    hls(root, "hls", "ts")
    hls(root, "hlsf", "fmp4")
    dash(root)

    routes = {}
    for dp, _, fs in os.walk(root):
        for f in fs:
            p = os.path.join(dp, f)
            rel = "/" + os.path.relpath(p, root).replace(os.sep, "/")
            if rel == "/routes.json":
                continue
            ext = os.path.splitext(f)[1].lower()
            data = open(p, "rb").read()
            routes[rel] = {"file": p, "type": T.get(ext, "application/octet-stream"),
                           "sha256": hashlib.sha256(data).hexdigest(), "size": len(data)}
    # Misleading server types on purpose: the extensionless PDF is octet-stream, the HTML login page claims to be a zip.
    routes["/f/noext"]["type"] = "application/octet-stream"
    routes["/f/login.zip"]["type"] = "application/zip"
    json.dump(routes, open(os.path.join(root, "routes.json"), "w"), indent=1, sort_keys=True)
    print("fixtures: %d files in %s" % (len(routes), root))


if __name__ == "__main__":
    main()
