#!/usr/bin/env python3
"""PowerFast home computer (idea 22): downloads a big film over the line at home, makes a small copy, and gives only
the small copy to the phone.

Needs Python 3.8+ and ffmpeg (with ffprobe). Nothing else is installed or sent anywhere.

    python3 powerfast_shrink.py [--port 8722] [--folder DIR] [--address http://my-home.example:8722]

It prints a line that starts with "pfshrink:". Paste it into PowerFast > New ideas > Shrink at home. That line is a
secret: whoever has it can give this computer work. Every request is signed with it, and the code itself never goes
over the network. Outside the home network use a VPN or a tunnel and give its address with --address.
"""
import argparse, hashlib, hmac, http.server, ipaddress, json, os, re, secrets, shutil, socket, subprocess, sys, threading, time, urllib.parse, urllib.request

MAX_BODY = 64 * 1024
CHUNK = 256 * 1024
AGENT = "Mozilla/5.0 (compatible; PowerFast)"


def sign(code, text):
    return hmac.new(code.encode(), text.encode(), hashlib.sha256).hexdigest()


def video_rate(target_bytes, seconds, audio=64_000):
    """Bits per second for the picture so that the copy has about the wanted size. 3 percent stay free for the container."""
    return max(60_000, int(target_bytes * 8 * 0.97 / max(seconds, 1)) - audio)


def public_only(url, allow_local=False):
    """The phone may only send web addresses; an address inside the home network is refused."""
    u = urllib.parse.urlsplit(url)
    if u.scheme not in ("http", "https") or not u.hostname or u.username or u.password:
        raise ValueError("only web addresses are allowed")
    if allow_local:
        return
    for a in {i[4][0] for i in socket.getaddrinfo(u.hostname, u.port or (443 if u.scheme == "https" else 80), proto=socket.IPPROTO_TCP)}:
        if not ipaddress.ip_address(a.split("%")[0]).is_global:
            raise ValueError("this address is inside the home network")


class Redirects(urllib.request.HTTPRedirectHandler):
    def __init__(self, allow_local):
        self.allow_local = allow_local

    def redirect_request(self, req, fp, code, msg, headers, newurl):
        public_only(newurl, self.allow_local)
        return super().redirect_request(req, fp, code, msg, headers, newurl)


class Shop:
    """The orders. One at a time, because shrinking a film already uses the whole computer."""

    def __init__(self, folder, allow_local=False):
        self.folder, self.allow_local = folder, allow_local
        self.orders, self.lock, self.wake = {}, threading.Lock(), threading.Condition()
        os.makedirs(folder, exist_ok=True)
        threading.Thread(target=self.work, daemon=True).start()

    def add(self, o):
        url, height, target = str(o.get("url", "")), int(o.get("height") or 480), o.get("target")
        public_only(url, self.allow_local)
        if not 120 <= height <= 2160 or (target is not None and not 1_000_000 <= int(target) <= 1 << 40):
            raise ValueError("this size is not possible")
        name = re.sub(r"[^\w .()\-]", "_", os.path.basename(str(o.get("name") or "film")))[:100].strip(". ") or "film"
        name = re.sub(r"\.\w{2,4}$", "", name) + ".mp4"
        with self.lock:
            if sum(x["step"] not in ("ready", "failed", "cancelled") for x in self.orders.values()) >= 20:
                raise ValueError("too many orders")
            i = secrets.token_hex(8)
            self.orders[i] = dict(id=i, url=url, name=name, height=height, target=target and int(target), step="waiting", percent=0, error=None, sha256=None, stop=False, **{"in": 0, "out": 0})
        with self.wake:
            self.wake.notify()
        return i

    def path(self, i):
        return os.path.join(self.folder, i + ".mp4")

    def work(self):
        while True:
            with self.wake:
                o = next((x for x in list(self.orders.values()) if x["step"] == "waiting"), None)
                if o is None:
                    self.wake.wait(5)
                    self.clean()
                    continue
            raw = os.path.join(self.folder, o["id"] + ".in")
            try:
                self.fetch(o, raw)
                self.shrink(o, raw)
            except Exception as e:  # the phone shows the reason
                o["step"], o["error"] = ("cancelled", None) if o["stop"] else ("failed", str(e)[:300])
                if os.path.exists(self.path(o["id"])):
                    os.remove(self.path(o["id"]))
            finally:
                if os.path.exists(raw):
                    os.remove(raw)

    def clean(self):
        for o in list(self.orders.values()):
            p = self.path(o["id"])
            if o["step"] == "ready" and os.path.exists(p) and time.time() - os.path.getmtime(p) > 3 * 86400:
                os.remove(p)
                o["step"], o["error"] = "failed", "the copy was kept for three days"

    def fetch(self, o, raw):
        o["step"] = "downloading"
        opener = urllib.request.build_opener(Redirects(self.allow_local))
        at, total, tries = 0, 0, 0
        while True:
            head = {"User-Agent": AGENT}
            if at:
                head["Range"] = "bytes=%d-" % at
            try:
                with opener.open(urllib.request.Request(o["url"], headers=head), timeout=60) as r:
                    if at and r.status != 206:
                        at = 0
                    size = int(r.headers.get("Content-Length") or 0)
                    total = at + size if size else 0
                    if total and shutil.disk_usage(self.folder).free < total * 1.3:
                        raise ValueError("not enough space on the computer")
                    with open(raw, "ab" if at else "wb") as f:
                        while True:
                            if o["stop"]:
                                raise ValueError("stopped")
                            b = r.read(CHUNK)
                            if not b:
                                break
                            f.write(b)
                            at += len(b)
                            tries = 0
                            o["in"], o["percent"] = at, int(at * 100 / total) if total else 0
                if not total or at >= total:
                    return
                raise OSError("the line broke")
            except (OSError, urllib.error.URLError) as e:
                if isinstance(e, urllib.error.HTTPError) and e.code < 500:
                    raise ValueError("the site answered %d" % e.code)
                tries += 1
                if tries > 8:
                    raise
                time.sleep(min(30, 2 ** tries))

    def shrink(self, o, raw):
        o["step"], o["percent"] = "shrinking", 0
        probe = json.loads(subprocess.run(["ffprobe", "-v", "error", "-show_format", "-show_streams", "-of", "json", "file:" + raw], capture_output=True, check=False).stdout or b"{}")
        seconds = float(probe.get("format", {}).get("duration") or 0)
        picture = next((s for s in probe.get("streams", []) if s.get("codec_type") == "video"), None)
        if not picture or seconds <= 0:
            raise ValueError("this is not a film")
        out = self.path(o["id"])
        height = min(o["height"], int(picture.get("height") or o["height"]))
        rate = ["-crf", "27"]
        if o["target"]:
            v = video_rate(o["target"], seconds)
            rate = ["-b:v", str(v), "-maxrate", str(v * 3 // 2), "-bufsize", str(v * 3)]
        cmd = ["ffmpeg", "-v", "error", "-nostdin", "-y", "-i", "file:" + raw, "-map", "0:v:0", "-map", "0:a:0?", "-vf", "scale=-2:%d" % (height // 2 * 2),
               "-c:v", "libx264", "-preset", "medium", "-pix_fmt", "yuv420p", *rate, "-c:a", "aac", "-b:a", "64k", "-ac", "2", "-movflags", "+faststart", "-progress", "pipe:1", "file:" + out]
        p = subprocess.Popen(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
        errors = []
        t = threading.Thread(target=lambda: errors.append(p.stderr.read()), daemon=True)
        t.start()
        for line in p.stdout:
            if o["stop"]:
                p.kill()
            m = re.match(r"out_time_(?:us|ms)=(\d+)", line)
            if m:
                o["percent"] = min(99, int(int(m[1]) / 10_000 / seconds))
        p.wait()
        t.join(5)
        if o["stop"]:
            raise ValueError("stopped")
        if p.returncode:
            raise ValueError("ffmpeg: " + ("".join(errors).strip().splitlines() or ["failed"])[-1])
        h = hashlib.sha256()
        with open(out, "rb") as f:
            for b in iter(lambda: f.read(1 << 20), b""):
                h.update(b)
        o.update(out=os.path.getsize(out), sha256=h.hexdigest(), percent=100, step="ready")


class Handler(http.server.BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"
    shop, code, used, used_lock = None, None, {}, threading.Lock()

    def log_message(self, *a):
        pass

    def say(self, status, o):
        b = json.dumps(o).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(b)))
        self.end_headers()
        self.wfile.write(b)

    def known(self, body):
        """Right signature, clock within five minutes, and never the same request twice."""
        t, once, s = (self.headers.get("X-PF-" + k, "") for k in ("Time", "Once", "Sign"))
        if not re.fullmatch(r"\d{1,12}", t) or not re.fullmatch(r"[0-9a-f]{16}", once) or abs(time.time() - int(t)) > 300:
            return False
        if not hmac.compare_digest(s, sign(self.code, "\n".join([self.command, self.path, t, once, hashlib.sha256(body).hexdigest()]))):
            return False
        with self.used_lock:
            for k in [k for k, v in self.used.items() if time.time() - v > 700]:
                del self.used[k]
            if once in self.used:
                return False
            self.used[once] = time.time()
        return True

    def state(self, i):
        o = self.shop.orders.get(i)
        return self.say(200, {k: o[k] for k in ("id", "step", "percent", "in", "out", "name", "error", "sha256")}) if o else self.say(404, {"error": "unknown order"})

    def do_POST(self):
        n = int(self.headers.get("Content-Length") or 0)
        if not 0 <= n <= MAX_BODY:
            return self.say(413, {"error": "too long"})
        body = self.rfile.read(n)
        if not self.known(body):
            return self.say(403, {"error": "wrong code or wrong clock"})
        try:
            if self.path == "/orders":
                return self.state(self.shop.add(json.loads(body)))
            m = re.fullmatch(r"/orders/([0-9a-f]{16})/cancel", self.path)
            if m and m[1] in self.shop.orders:
                o = self.shop.orders[m[1]]
                o["stop"] = True
                if o["step"] == "waiting":
                    o["step"] = "cancelled"
                return self.state(m[1])
        except (ValueError, TypeError, OSError) as e:
            return self.say(400, {"error": str(e)[:200]})
        self.say(404, {"error": "unknown"})

    def do_GET(self):
        m = re.fullmatch(r"/orders/([0-9a-f]{16})", self.path)
        if m:
            return self.state(m[1]) if self.known(b"") else self.say(403, {"error": "wrong code or wrong clock"})
        self.file(True)

    def do_HEAD(self):
        self.file(False)

    def file(self, send):
        u = urllib.parse.urlsplit(self.path)
        m, q = re.fullmatch(r"/files/([0-9a-f]{16})", u.path), dict(urllib.parse.parse_qsl(u.query))
        until = q.get("until", "")
        if not m or not re.fullmatch(r"\d{1,12}", until) or int(until) < time.time() or not hmac.compare_digest(q.get("sign", ""), sign(self.code, "GET\n%s\n%s\n" % (u.path, until))):
            return self.say(403, {"error": "this address is not valid"})
        o = self.shop.orders.get(m[1])
        if not o or o["step"] != "ready":
            return self.say(404, {"error": "not ready"})
        size = o["out"]
        r = re.fullmatch(r"bytes=(\d+)-(\d*)", self.headers.get("Range", ""))
        a, z = (int(r[1]), min(int(r[2] or size - 1), size - 1)) if r else (0, size - 1)
        if a > z:
            self.send_response(416)
            self.send_header("Content-Range", "bytes */%d" % size)
            self.send_header("Content-Length", "0")
            return self.end_headers()
        self.send_response(206 if r else 200)
        self.send_header("Content-Type", "video/mp4")
        self.send_header("Accept-Ranges", "bytes")
        self.send_header("ETag", '"%s"' % o["sha256"][:32])
        self.send_header("Content-Disposition", "attachment; filename*=UTF-8''" + urllib.parse.quote(o["name"]))
        self.send_header("Content-Length", str(z - a + 1))
        if r:
            self.send_header("Content-Range", "bytes %d-%d/%d" % (a, z, size))
        self.end_headers()
        if not send:
            return
        with open(self.shop.path(m[1]), "rb") as f:
            f.seek(a)
            left = z - a + 1
            while left:
                b = f.read(min(CHUNK, left))
                if not b:
                    break
                self.wfile.write(b)
                left -= len(b)


def home_address():
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    try:
        s.connect(("192.0.2.1", 9))  # nothing is sent; this only picks the network card
        return s.getsockname()[0]
    except OSError:
        return "127.0.0.1"
    finally:
        s.close()


def start(folder, port=8722, allow_local=False, code=None):
    os.makedirs(folder, exist_ok=True)
    f = os.path.join(folder, "code.txt")
    if code is None:
        if not os.path.exists(f):
            with os.fdopen(os.open(f, os.O_WRONLY | os.O_CREAT, 0o600), "w") as x:
                x.write("".join(secrets.choice("ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789") for _ in range(32)))
        code = open(f).read().strip()
    h = type("H", (Handler,), {"shop": Shop(folder, allow_local), "code": code, "used": {}, "used_lock": threading.Lock()})
    return http.server.ThreadingHTTPServer(("0.0.0.0", port), h), code


if __name__ == "__main__":
    a = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    a.add_argument("--port", type=int, default=8722)
    a.add_argument("--folder", default=os.path.join(os.path.expanduser("~"), "PowerFast-shrink"))
    a.add_argument("--address")
    a = a.parse_args()
    for t in ("ffmpeg", "ffprobe"):
        if not shutil.which(t):
            sys.exit(t + " is missing. Install ffmpeg first: https://ffmpeg.org/download.html")
    server, secret = start(a.folder, a.port)
    print("Ready. Paste this line into PowerFast > New ideas > Shrink at home:\n\n  pfshrink:%s#%s\n\nStop with Ctrl+C." % ((a.address or "http://%s:%d" % (home_address(), a.port)).rstrip("/"), secret), flush=True)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
