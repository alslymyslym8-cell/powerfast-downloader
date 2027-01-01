"""python3 tools/shrinker/test_shrink.py  (needs ffmpeg)"""
import hashlib, http.server, json, os, subprocess, sys, tempfile, threading, time, unittest, urllib.error, urllib.request
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import powerfast_shrink as ps


class Test(unittest.TestCase):
    @classmethod
    def setUpClass(c):
        c.tmp = tempfile.TemporaryDirectory()
        c.film = os.path.join(c.tmp.name, "big.mp4")
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "lavfi", "-i", "testsrc2=s=1280x720:r=25:d=6", "-f", "lavfi", "-i", "sine=440:d=6", "-c:v", "libx264", "-preset", "ultrafast", "-b:v", "8M", "-c:a", "aac", c.film], check=True)
        folder = c.tmp.name

        class Site(http.server.SimpleHTTPRequestHandler):
            def __init__(self, *a): super().__init__(*a, directory=folder)
            def log_message(self, *a): pass
        c.site = http.server.ThreadingHTTPServer(("127.0.0.1", 0), Site)
        c.home, c.code = ps.start(os.path.join(c.tmp.name, "work"), 0, allow_local=True)
        for s in (c.site, c.home): threading.Thread(target=s.serve_forever, daemon=True).start()
        c.base = "http://127.0.0.1:%d" % c.home.server_address[1]

    @classmethod
    def tearDownClass(c):
        c.site.shutdown(); c.home.shutdown(); c.tmp.cleanup()

    def call(self, method, path, body=b"", code=None, once=None, age=0):
        t, once = str(int(time.time()) - age), once or os.urandom(8).hex()
        s = ps.sign(code or self.code, "\n".join([method, path, t, once, hashlib.sha256(body).hexdigest()]))
        r = urllib.request.Request(self.base + path, data=body if method == "POST" else None, method=method, headers={"X-PF-Time": t, "X-PF-Once": once, "X-PF-Sign": s})
        try:
            with urllib.request.urlopen(r, timeout=10) as x: return x.status, json.load(x)
        except urllib.error.HTTPError as e: return e.code, json.load(e)

    def order(self, **k):
        s, o = self.call("POST", "/orders", json.dumps(dict(url="http://127.0.0.1:%d/big.mp4" % self.site.server_address[1], name="../big.mkv", height=240, **k)).encode())
        self.assertEqual(200, s, o)
        for _ in range(300):
            s, o = self.call("GET", "/orders/" + o["id"])
            if o["step"] in ("ready", "failed"): return o
            time.sleep(0.1)
        self.fail(o)

    def test_a_film_becomes_small(self):
        o = self.order(target=1_000_000 // 1)
        self.assertEqual("ready", o["step"], o)
        self.assertEqual("big.mp4", o["name"])
        self.assertLess(o["out"], min(1_150_000, os.path.getsize(self.film) // 3))
        end = str(int(time.time()) + 60); path = "/files/" + o["id"]
        url = "%s%s?until=%s&sign=%s" % (self.base, path, end, ps.sign(self.code, "GET\n%s\n%s\n" % (path, end)))
        b = urllib.request.urlopen(url).read()
        self.assertEqual(o["sha256"], hashlib.sha256(b).hexdigest())
        with urllib.request.urlopen(urllib.request.Request(url, headers={"Range": "bytes=100-199"})) as r:
            self.assertEqual((206, b[100:200]), (r.status, r.read()))
        for bad in (url[:-1] + ("0" if url[-1] != "0" else "1"), url.replace(end, str(int(end) + 9))):
            with self.assertRaises(urllib.error.HTTPError): urllib.request.urlopen(bad)

    def test_strangers_get_nothing(self):
        self.assertEqual(403, self.call("POST", "/orders", b"{}", code="wrong")[0])
        self.assertEqual(403, self.call("GET", "/orders/" + "0" * 16, age=1000)[0])
        self.assertEqual(404, self.call("GET", "/orders/" + "0" * 16, once="ab" * 8)[0])
        self.assertEqual(403, self.call("GET", "/orders/" + "0" * 16, once="ab" * 8)[0])  # the same request again

    def test_what_is_refused(self):
        for u in ("file:///etc/passwd", "ftp://a/b", "http://u:p@a.org/", "http://127.0.0.1/", "http://192.168.1.1/", "http://[::1]/"):
            with self.assertRaises(ValueError, msg=u): ps.public_only(u)
        self.assertEqual(400, self.call("POST", "/orders", json.dumps({"url": "file:///etc/passwd"}).encode())[0])
        s, o = self.call("POST", "/orders", json.dumps({"url": "http://127.0.0.1:%d/none.mp4" % self.site.server_address[1]}).encode())
        for _ in range(100):
            o = self.call("GET", "/orders/" + o["id"])[1]
            if o["step"] == "failed": break
            time.sleep(0.1)
        self.assertEqual("the site answered 404", o["error"])


if __name__ == "__main__": unittest.main()
