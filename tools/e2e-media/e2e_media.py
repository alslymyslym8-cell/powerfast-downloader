#!/usr/bin/env python3
"""
Media E2E suite for the REAL app (com.powerfast.downloader, debug APK) on one emulator — EMULATOR EVIDENCE, class D.

Reproduces the three sponsor-reported flows at UI level, with adb + `uiautomator dump` + `input` taps:
  A  built-in browser: "N media found" button, list contents, download of a found video (SHA), long-press image ->
     "Download image" (SHA), a JS-fetched HLS stream found -> quality picker -> playable output (ffprobe);
  B  Add sheet: the detected-type line for each fixture link (contents, not only the name / server type);
  C  HLS (TS), HLS (fMP4) and DASH links typed into the Add sheet -> quality picker -> choose -> output playable.
Every step: PASS / FAIL / N/A + detail + a small screenshot + the UI dump; a logcat excerpt when it fails.
Debug seams of the bug teams are not needed; the evidence is what the screen shows and what lands in
Download/PowerFast. Standard library + ffmpeg/ffprobe on the host.
"""
import argparse
import glob
import hashlib
import json
import os
import re
import shlex
import shutil
import subprocess
import sys
import threading
import time
import xml.etree.ElementTree as ET
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

APP = "com.powerfast.downloader"
MAIN = APP + "/.MainActivity"
BROWSER = APP + "/com.powerfast.browser.ui.SystemBrowserEntry"
ACTION_ADD = "com.powerfast.downloader.action.ADD"
PUBLIC = "/sdcard/Download/PowerFast"
EVIDENCE = "emulator (google_apis x86_64, KVM), class D — not a real device"


def utc():
    return time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())


# --------------------------------------------------------------------------------------------- host file server
class Fx(BaseHTTPRequestHandler):
    routes = {}
    log = []
    protocol_version = "HTTP/1.1"

    def log_message(self, fmt, *args):
        pass

    def do_HEAD(self):
        self.serve(True)

    def do_GET(self):
        self.serve(False)

    def serve(self, head):
        path = self.path.split("?", 1)[0]
        if path == "/":
            path = "/media.html"
        r = self.routes.get(path)
        rng = self.headers.get("Range")
        Fx.log.append({"t": round(time.time(), 2), "m": self.command, "path": self.path, "range": rng,
                       "ua": (self.headers.get("User-Agent") or "")[:80]})
        if not r:
            body = b"not found"
            self.send_response(404)
            self.send_header("Content-Type", "text/plain")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            if not head:
                self.wfile.write(body)
            return
        data = open(r["file"], "rb").read()
        start, end, code = 0, len(data) - 1, 200
        m = re.match(r"bytes=(\d*)-(\d*)$", rng or "")
        if m and data:
            if m.group(1):
                start = int(m.group(1))
                end = int(m.group(2)) if m.group(2) else len(data) - 1
            else:
                start = max(0, len(data) - int(m.group(2)))
            end = min(end, len(data) - 1)
            if start > end:
                self.send_response(416)
                self.send_header("Content-Range", "bytes */%d" % len(data))
                self.send_header("Content-Length", "0")
                self.end_headers()
                return
            code = 206
        self.send_response(code)
        self.send_header("Content-Type", r["type"])
        self.send_header("Accept-Ranges", "bytes")
        self.send_header("ETag", '"%s"' % r["sha256"][:16])
        self.send_header("Last-Modified", "Wed, 25 Nov 2026 00:00:00 GMT")
        self.send_header("Cache-Control", "no-store")
        if code == 206:
            self.send_header("Content-Range", "bytes %d-%d/%d" % (start, end, len(data)))
        self.send_header("Content-Length", str(end - start + 1))
        self.end_headers()
        if not head:
            try:
                self.wfile.write(data[start:end + 1])
            except (BrokenPipeError, ConnectionResetError):
                pass


def start_server(root, port):
    Fx.routes = json.load(open(os.path.join(root, "routes.json")))
    srv = ThreadingHTTPServer(("0.0.0.0", port), Fx)
    srv.daemon_threads = True
    threading.Thread(target=srv.serve_forever, daemon=True).start()
    return srv


# --------------------------------------------------------------------------------------------- strings
def repo_strings(repo):
    """key -> set of every translation from every module's res/values*/*.xml (bug teams add strings_<team>.xml)."""
    out = {}
    for f in glob.glob(os.path.join(repo, "*", "src", "main", "res", "values*", "*.xml")):
        try:
            root = ET.parse(f).getroot()
        except ET.ParseError:
            continue
        for s in root.iter("string"):
            txt = "".join(s.itertext()).replace("\\'", "'").replace('\\"', '"').strip()
            if s.get("name") and txt:
                out.setdefault(s.get("name"), set()).add(txt)
    return out


def fmt_regex(s):
    """Android format string -> regex (%1$d, %s, %1$s become wildcards)."""
    parts = re.split(r"%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[sdfx]", s)
    return "^" + ".+?".join(re.escape(p) for p in parts) + "$"


# --------------------------------------------------------------------------------------------- device
class Dev:
    def __init__(self, a, log):
        self.a = a
        self.log = log
        self.serial = "emulator-%d" % a.port
        sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT") or ""
        self.adb_bin = shutil.which("adb") or os.path.join(sdk, "platform-tools", "adb")
        self.emu_bin = os.path.join(sdk, "emulator", "emulator")
        self.proc = None
        self.pids = set()

    def adb(self, *args, timeout=60, binary=False):
        try:
            r = subprocess.run([self.adb_bin, "-s", self.serial] + list(args), capture_output=True, timeout=timeout)
            return r.returncode, (r.stdout if binary else r.stdout.decode("utf-8", "replace")), r.stderr.decode("utf-8", "replace")
        except subprocess.TimeoutExpired:
            return -1, (b"" if binary else ""), "timeout"

    def sh(self, cmd, timeout=60, log=False):
        rc, o, e = self.adb("shell", cmd, timeout=timeout)
        if log:
            self.log("$ %s -> rc=%s %s %s" % (cmd[:300], rc, o.strip()[:400], e.strip()[:200]))
        return o

    def boot(self):
        avd_dir = os.path.join(os.environ.get("ANDROID_AVD_HOME") or os.path.expanduser("~/.android/avd"), self.a.avd + ".avd")
        cfg = os.path.join(avd_dir, "config.ini")
        want = {"hw.ramSize": "4096", "disk.dataPartition.size": "6G", "hw.cpu.ncore": "4", "hw.lcd.width": "1080",
                "hw.lcd.height": "2400", "hw.lcd.density": "420", "hw.keyboard": "yes", "hw.gpu.enabled": "yes",
                "hw.gpu.mode": "swiftshader_indirect"}
        lines = open(cfg).read().splitlines() if os.path.exists(cfg) else []
        lines = [l for l in lines if l.split("=", 1)[0].strip() not in want] + ["%s=%s" % kv for kv in want.items()]
        open(cfg, "w").write("\n".join(lines) + "\n")
        last = None
        for attempt in range(3):
            for p in glob.glob(os.path.join(avd_dir, "*.lock")):
                shutil.rmtree(p, ignore_errors=True) if os.path.isdir(p) else os.unlink(p)
            cmd = [self.emu_bin, "-avd", self.a.avd, "-port", str(self.a.port), "-no-snapshot", "-no-window", "-no-audio",
                   "-no-boot-anim", "-gpu", "swiftshader_indirect", "-accel", "on", "-camera-back", "none",
                   "-camera-front", "none", "-netdelay", "none", "-netspeed", "full"]
            self.log("start emulator (attempt %d): %s" % (attempt + 1, " ".join(cmd)))
            self.proc = subprocess.Popen(cmd, stdout=open(os.path.join(self.a.out, "emulator-console.log"), "ab"),
                                         stderr=subprocess.STDOUT, start_new_session=True)
            t0 = time.time()
            self.adb("wait-for-device", timeout=300)
            while time.time() - t0 < 600:
                if self.proc.poll() is not None:
                    last = "emulator exited %s" % self.proc.returncode
                    break
                if self.sh("getprop sys.boot_completed", timeout=15).strip() == "1" and "package:" in self.sh("pm path android", timeout=15):
                    self.log("booted in %.0f s" % (time.time() - t0))
                    for c in ("settings put global window_animation_scale 0", "settings put global transition_animation_scale 0",
                              "settings put global animator_duration_scale 0", "settings put system screen_off_timeout 1800000",
                              "svc power stayon true", "input keyevent 224", "wm dismiss-keyguard", "input keyevent 82",
                              "settings put secure show_ime_with_hard_keyboard 0"):
                        self.sh(c, timeout=20)
                    time.sleep(10)
                    return
                time.sleep(3)
            else:
                last = "boot not completed in 600 s"
            self.log("boot failed: %s" % last)
            self.stop()
        raise RuntimeError("emulator did not boot: %s" % last)

    def stop(self):
        if self.proc and self.proc.poll() is None:
            self.adb("emu", "kill", timeout=30)
            try:
                self.proc.wait(30)
            except subprocess.TimeoutExpired:
                os.killpg(self.proc.pid, 9)

    def note_pids(self):
        for suffix in ("", ":browser"):
            for p in self.sh("pidof %s%s" % (APP, suffix), timeout=15).split():
                if p.isdigit():
                    self.pids.add(p)


# --------------------------------------------------------------------------------------------- UI helpers
def nodes_of(xml):
    try:
        root = ET.fromstring(xml)
    except (ET.ParseError, TypeError):
        return []
    out = []
    for n in root.iter("node"):
        m = re.match(r"\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]", n.get("bounds") or "")
        if not m:
            continue
        b = tuple(map(int, m.groups()))
        out.append({"text": (n.get("text") or "").strip(), "desc": (n.get("content-desc") or "").strip(),
                    "rid": n.get("resource-id") or "", "cls": n.get("class") or "", "pkg": n.get("package") or "",
                    "enabled": n.get("enabled") != "false", "clickable": n.get("clickable") == "true",
                    "checked": n.get("checked") == "true", "bounds": b})
    return out


def center(n):
    x1, y1, x2, y2 = n["bounds"]
    return (x1 + x2) // 2, (y1 + y2) // 2


def label(n):
    return n["text"] or n["desc"]


class Suite:
    def __init__(self, a):
        self.a = a
        os.makedirs(a.out, exist_ok=True)
        self.shots = os.path.join(a.out, "shots")
        os.makedirs(self.shots, exist_ok=True)
        self.logf = open(os.path.join(a.out, "driver.log"), "a", encoding="utf-8")
        self.d = Dev(a, self.log)
        self.steps = []
        self.n = 0
        self.routes = {}
        self.base = "http://10.0.2.2:%d" % a.port_http
        self.s = repo_strings(a.repo)
        self.dpr = 2.625
        self.notes = []

    def log(self, msg):
        line = "%s %s" % (utc(), msg)
        print(line, flush=True)
        self.logf.write(line + "\n")
        self.logf.flush()

    # ------------------------------------------------------------------ strings
    def lab(self, *keys):
        out = []
        for k in keys:
            out += sorted(self.s.get(k, []))
        return out

    def rx(self, *keys):
        return [re.compile(fmt_regex(t), re.I | re.S) for t in self.lab(*keys)]

    # ------------------------------------------------------------------ ui
    def dump(self):
        for _ in range(3):
            self.d.sh("rm -f /data/local/tmp/pf-ui.xml")
            self.d.sh("uiautomator dump /data/local/tmp/pf-ui.xml", timeout=45)
            rc, xml, _ = self.d.adb("exec-out", "cat", "/data/local/tmp/pf-ui.xml", timeout=20)
            if rc == 0 and "<hierarchy" in xml:
                return xml[xml.index("<hierarchy"):]
            time.sleep(1)
        return ""

    def nodes(self, xml=None):
        return nodes_of(xml if xml is not None else self.dump())

    def texts(self, nodes):
        return [label(n) for n in nodes if label(n)]

    def find(self, nodes, labels=(), regexes=(), contains=(), enabled=True):
        want = {l.lower() for l in labels}
        for n in nodes:
            if enabled and not n["enabled"]:
                continue
            for t in (n["text"], n["desc"]):
                if not t:
                    continue
                if t.lower() in want or any(r.search(t) for r in regexes) or any(c.lower() in t.lower() for c in contains):
                    return n
        return None

    def tap(self, n):
        x, y = center(n)
        self.d.sh("input tap %d %d" % (x, y), log=True)
        time.sleep(1.5)

    def wait_for(self, timeout, labels=(), regexes=(), contains=(), every=2.0):
        """Polls the UI until a node matches; returns (node, nodes, xml) or (None, last nodes, last xml)."""
        t0, nodes, xml = time.time(), [], ""
        while time.time() - t0 < timeout:
            xml = self.dump()
            nodes = nodes_of(xml)
            n = self.find(nodes, labels, regexes, contains)
            if n:
                return n, nodes, xml
            self.dismiss_system_dialogs(nodes)
            time.sleep(every)
        return None, nodes, xml

    def dismiss_system_dialogs(self, nodes):
        """System permission prompts / 'app isn't responding' would hide the app's UI: answer them, and record."""
        for n in nodes:
            if n["pkg"] in ("com.android.permissioncontroller", "com.google.android.permissioncontroller") and \
                    n["text"].lower() in ("allow", "while using the app"):
                self.log("system permission prompt: tapping %r" % n["text"])
                self.tap(n)
                return
            if n["pkg"] == "android" and n["text"].lower() in ("wait",):
                self.notes.append("system 'isn't responding' dialog seen at %s" % utc())
                self.tap(n)
                return

    def shot(self, tag, xml=None):
        self.n += 1
        base = "%02d_%s" % (self.n, re.sub(r"[^A-Za-z0-9_-]+", "_", tag)[:48])
        rc, png, _ = self.d.adb("exec-out", "screencap", "-p", timeout=60, binary=True)
        name = ""
        if rc == 0 and png[:4] == b"\x89PNG":
            raw = os.path.join(self.shots, base + ".full.png")
            open(raw, "wb").write(png)
            small = os.path.join(self.shots, base + ".png")
            r = subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", raw, "-vf", "scale=360:-1", small], capture_output=True)
            if r.returncode == 0:
                os.unlink(raw)
            else:
                os.replace(raw, small)
            name = "shots/" + base + ".png"
        if xml is None:
            xml = self.dump()
        if xml:
            open(os.path.join(self.shots, base + ".ui.xml"), "w", encoding="utf-8").write(xml)
        return name

    def logcat_excerpt(self, tag, lines=120):
        self.d.note_pids()
        _, text, _ = self.d.adb("logcat", "-d", "-v", "threadtime", "-t", "3000", timeout=90)
        keep = [redact(l) for l in text.splitlines() if self.relevant(l)]
        name = "logcat/%02d_%s.txt" % (self.n, re.sub(r"[^A-Za-z0-9_-]+", "_", tag)[:48])
        os.makedirs(os.path.join(self.a.out, "logcat"), exist_ok=True)
        open(os.path.join(self.a.out, name), "w", encoding="utf-8").write("\n".join(keep[-lines:]) + "\n")
        return name

    def relevant(self, l):
        parts = l.split(None, 5)
        pid = parts[2] if len(parts) > 2 else ""
        return pid in self.d.pids or re.search(r"powerfast|FATAL|AndroidRuntime|ANR in|CLEARTEXT|Pf[A-Z]\w+|ERR_", l)

    def record(self, sid, area, what, status, detail, xml=None):
        shot = self.shot(sid, xml)
        log = self.logcat_excerpt(sid) if status == "FAIL" else ""
        row = {"id": sid, "area": area, "step": what, "status": status, "detail": detail[:900], "shot": shot, "logcat": log}
        self.steps.append(row)
        self.log("STEP %s %s: %s — %s" % (sid, status, what, detail[:300]))
        with open(os.path.join(self.a.out, "steps.jsonl"), "a", encoding="utf-8") as f:
            f.write(json.dumps(row, ensure_ascii=False) + "\n")
        return status == "PASS"

    # ------------------------------------------------------------------ app helpers
    def home(self):
        self.d.sh("input keyevent 4")
        self.d.sh("input keyevent 4")
        self.d.sh("input keyevent 3")
        time.sleep(1)

    def open_browser(self, url):
        self.d.sh("am start -W -a android.intent.action.VIEW -d %s -n %s" % (shlex.quote(url), BROWSER), timeout=60, log=True)
        self.d.note_pids()

    def public_files(self):
        out = {}
        for line in self.d.sh("ls -la %s 2>/dev/null" % PUBLIC, timeout=30).splitlines():
            parts = line.split(None, 7)
            if len(parts) >= 8 and parts[0].startswith("-"):
                try:
                    out[parts[7]] = int(parts[4])
                except ValueError:
                    pass
        return out

    def device_sha(self, path):
        m = re.match(r"^([0-9a-f]{64})\s", self.d.sh("sha256sum %s" % shlex.quote(path), timeout=120).strip())
        return m.group(1) if m else ""

    def wait_file_sha(self, sha, timeout=120):
        """A file in Download/PowerFast whose SHA-256 equals `sha`: returns its name or None (and the listing)."""
        t0, seen = time.time(), {}
        checked = {}
        while time.time() - t0 < timeout:
            seen = self.public_files()
            for name, size in seen.items():
                if name.startswith(".") or checked.get(name) == size:
                    continue
                checked[name] = size
                if self.device_sha(PUBLIC + "/" + name) == sha:
                    return name, seen
            time.sleep(3)
        return None, seen

    def wait_new_file(self, before, timeout=240):
        """A new, size-stable, non-pending file in Download/PowerFast."""
        t0, last = time.time(), {}
        while time.time() - t0 < timeout:
            now = self.public_files()
            new = {k: v for k, v in now.items() if k not in before and not k.startswith(".") and v > 0}
            stable = [k for k, v in new.items() if last.get(k) == v]
            if stable:
                return stable[0], now
            last = new
            time.sleep(4)
        return None, self.public_files()

    def ffprobe(self, name, want_height=None):
        """Pulls the file and checks it is playable: ffprobe sees a video stream, duration, and a full decode is clean."""
        local = os.path.join(self.a.out, "pulled_" + re.sub(r"[^A-Za-z0-9_.-]+", "_", name))
        rc, _, e = self.d.adb("pull", PUBLIC + "/" + name, local, timeout=180)
        if rc != 0 or not os.path.exists(local):
            return False, "adb pull failed: %s" % e.strip()[:200]
        r = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "format=duration,format_name:stream=codec_type,codec_name,width,height",
                            "-of", "json", local], capture_output=True, timeout=120)
        try:
            info = json.loads(r.stdout.decode() or "{}")
        except ValueError:
            info = {}
        streams = info.get("streams", [])
        dur = float(info.get("format", {}).get("duration") or 0)
        dec = subprocess.run(["ffmpeg", "-v", "error", "-i", local, "-f", "null", "-"], capture_output=True, timeout=300)
        errs = dec.stderr.decode("utf-8", "replace").strip()
        vids = [s for s in streams if s.get("codec_type") == "video"]
        auds = [s for s in streams if s.get("codec_type") == "audio"]
        desc = "ffprobe: %s, %.1f s, video=%s, audio=%s, decode=%s" % (
            info.get("format", {}).get("format_name"), dur,
            ",".join("%s %sx%s" % (s.get("codec_name"), s.get("width"), s.get("height")) for s in vids) or "none",
            ",".join(s.get("codec_name", "?") for s in auds) or "none", "clean" if dec.returncode == 0 and not errs else "ERR " + errs[:160])
        ok = bool(vids) and dur >= 6.0 and dec.returncode == 0 and not errs
        if want_height and vids and vids[0].get("height") != want_height:
            desc += " (picked %sp, got %sp)" % (want_height, vids[0].get("height"))
        try:
            if os.path.getsize(local) > 3 << 20:  # small outputs stay with the results as evidence
                os.unlink(local)
        except OSError:
            pass
        return ok, desc

    # ------------------------------------------------------------------ setup
    def setup(self):
        self.routes = json.load(open(os.path.join(self.a.fixtures, "routes.json")))
        start_server(self.a.fixtures, self.a.port_http)
        self.d.boot()
        rc, o, e = self.d.adb("install", "-r", "-g", "-t", self.a.apk, timeout=300)
        self.log("install: rc=%s %s %s" % (rc, o.strip()[-200:], e.strip()[-300:]))
        if rc != 0:
            raise RuntimeError("install failed: %s" % e.strip()[-300:])
        self.d.sh("pm grant %s android.permission.POST_NOTIFICATIONS" % APP, log=True)
        self.d.sh("appops set %s SYSTEM_ALERT_WINDOW ignore" % APP)
        self.d.sh("cmd locale set-app-locales %s --locales en-US" % APP, log=True)
        self.d.sh("rm -rf %s; mkdir -p /sdcard/Download" % PUBLIC)
        dens = re.search(r"(\d+)", self.d.sh("wm density"))
        self.dpr = int(dens.group(1)) / 160.0 if dens else 2.625
        self.d.adb("logcat", "-c", timeout=30)
        self.d.adb("logcat", "-b", "crash", "-c", timeout=30)
        # Warm-up: open and close the app once so first-run work (DB, update check) is not inside a step.
        self.d.sh("am start -W -n %s" % MAIN, timeout=60, log=True)
        time.sleep(6)
        self.d.note_pids()
        self.shot("app_first_start")
        self.home()

    # ------------------------------------------------------------------ A: browser
    def media_list_rows(self, nodes):
        return [label(n) for n in nodes if label(n)]

    def tap_download_in_row(self, nodes, name):
        """Taps the Download button on the same row as the media item called `name`."""
        row = next((n for n in nodes if n["text"] == name or (n["text"].endswith(name) and len(n["text"]) < len(name) + 4)), None)
        if not row:
            return None
        y1, y2 = row["bounds"][1], row["bounds"][3]
        btns = [n for n in nodes if n["enabled"] and label(n).lower() in {l.lower() for l in self.lab("download")}]
        btns = [b for b in btns if b["bounds"][1] - 80 <= (y1 + y2) // 2 <= b["bounds"][3] + 140]
        if not btns:
            return None
        self.tap(btns[0])
        return btns[0]

    def confirm_browser_download(self):
        """The browser's confirmation sheet: tap its Download button (the lowest one on screen)."""
        n, nodes, xml = self.wait_for(20, labels=self.lab("download_confirm_title"))
        if not n:
            return False, "confirmation sheet %s did not appear (screen: %s)" % (self.lab("download_confirm_title"), self.texts(nodes)[:12])
        btns = [x for x in nodes if x["enabled"] and label(x).lower() in {l.lower() for l in self.lab("download")}]
        if not btns:
            return False, "no enabled Download button on the confirmation sheet (screen: %s)" % self.texts(nodes)[:14]
        self.tap(max(btns, key=lambda b: b["bounds"][1]))
        return True, "confirmed"

    def open_media_sheet(self, sid, what, page, expect_names, min_count=1):
        """Opens `page` in the browser, waits for the 'N media found' button; returns (ok, nodes after opening the list)."""
        before = len(Fx.log)
        self.open_browser(self.base + page)
        n, nodes, xml = self.wait_for(45, regexes=self.rx("media_found"))
        hits = [l for l in Fx.log[before:] if l["path"].startswith(page)]
        got = [l["path"] for l in Fx.log[before:]][:20]
        if not n:
            scan = self.find(nodes, labels=self.lab("media_scan"))
            self.record(sid + ".1", "A browser", "%s: '%s' button appears" % (what, (self.lab("media_found") or ["media found"])[0]), "FAIL",
                        "not shown in 45 s. Page requested by the guest: %s; host requests: %s; %s; screen: %s" % (
                            "yes" if hits else "NO", got, "only '%s' button shown" % label(scan) if scan else "no media button",
                            self.texts(nodes)[:15]), xml)
            return False, nodes
        m = re.search(r"\d+", label(n))
        count = int(m.group(0)) if m else 0
        self.record(sid + ".1", "A browser", "%s: '%s' button appears" % (what, (self.lab("media_found") or ["media found"])[0]),
                    "PASS" if count >= min_count else "FAIL", "button '%s' (expected at least %d)" % (label(n), min_count), xml)
        self.tap(n)
        title, nodes, xml = self.wait_for(15, regexes=self.rx("media_panel_title"))
        texts = self.texts(nodes)
        missing = [e for e in expect_names if not any(e in t for t in texts)]
        self.record(sid + ".2", "A browser", "%s: media list lists %s" % (what, ", ".join(expect_names)),
                    "PASS" if title and not missing else "FAIL",
                    ("list open" if title else "list sheet not found") + "; missing: %s; list: %s" % (missing or "none", texts[:30]), xml)
        return bool(title), nodes

    def browser(self):
        r = self.routes
        ok, nodes = self.open_media_sheet("A1", "media page", "/media.html", ["clip.mp4", "tone.mp3", "frameclip.mp4"], 2)
        # A1.3 download the found video
        if ok and self.tap_download_in_row(nodes, "clip.mp4"):
            c, why = self.confirm_browser_download()
            name, seen = self.wait_file_sha(r["/m/clip.mp4"]["sha256"], 120) if c else (None, {})
            self.record("A1.3", "A browser", "download the found video (clip.mp4) -> Download/PowerFast, SHA-256 matches",
                        "PASS" if name else "FAIL",
                        ("file %s, SHA-256 = fixture" % name) if name else "%s; Download/PowerFast: %s" % (why, seen or "empty/missing"))
        else:
            self.record("A1.3", "A browser", "download the found video (clip.mp4) -> Download/PowerFast, SHA-256 matches", "FAIL",
                        "no Download button on the clip.mp4 row (list not open or item missing)")
        self.home()

        # A2 long-press the image
        self.open_browser(self.base + "/media.html")
        time.sleep(6)
        nodes = self.nodes()
        img = self.find(nodes, labels=["pf-photo"])
        wv = next((n for n in nodes if n["cls"] == "android.webkit.WebView"), None)
        if img:
            x, y = center(img)
            how = "image node 'pf-photo' from the accessibility tree"
        elif wv:
            x, y = (wv["bounds"][0] + wv["bounds"][2]) // 2, wv["bounds"][1] + int(150 * self.dpr)
            how = "computed (WebView top + 150 CSS px)"
        else:
            x, y = 540, 600
            how = "fallback coordinates (no WebView node)"
        self.d.sh("input swipe %d %d %d %d 1500" % (x, y, x, y), log=True)
        n, nodes, xml = self.wait_for(10, labels=self.lab("download_image"))
        self.record("A2.1", "A browser", "long-press the image -> '%s' appears" % (self.lab("download_image") or ["Download image"])[0],
                    "PASS" if n else "FAIL", "pressed at (%d,%d), %s; screen: %s" % (x, y, how, self.texts(nodes)[:15]), xml)
        if n:
            self.tap(n)
            c, why = self.confirm_browser_download()
            name, seen = self.wait_file_sha(r["/m/photo.jpg"]["sha256"], 90) if c else (None, {})
            self.record("A2.2", "A browser", "download image -> Download/PowerFast, SHA-256 matches", "PASS" if name else "FAIL",
                        ("file %s, SHA-256 = fixture" % name) if name else "%s; Download/PowerFast: %s" % (why, seen or "empty/missing"))
        else:
            self.record("A2.2", "A browser", "download image -> Download/PowerFast, SHA-256 matches", "FAIL", "no 'Download image' action")
        self.home()

        # A3 HLS loaded by JS fetch -> found -> quality picker -> playable output
        ok, nodes = self.open_media_sheet("A3", "HLS page (JS fetch)", "/hlsjs.html", ["master.m3u8"], 1)
        if ok and self.tap_download_in_row(nodes, "master.m3u8"):
            c, why = self.confirm_browser_download()
            if c:
                self.picker_and_output("A3", "A browser", "HLS from the browser", 180, before=self.public_files())
                self.home()
                return
            self.record("A3.3", "A browser", "HLS from the browser: quality picker opens", "FAIL", why)
        else:
            self.record("A3.3", "A browser", "HLS from the browser: quality picker opens", "FAIL", "no Download button on the master.m3u8 row")
        self.record("A3.4", "A browser", "HLS from the browser: choose quality -> output file playable (ffprobe)", "N/A", "picker step failed")
        self.home()

    # ------------------------------------------------------------------ add sheet
    def open_add_and_type(self, url):
        """Opens the Add sheet (ACTION_ADD), taps the link field and types the link (what a paste does)."""
        self.d.sh("am start -W -a %s -n %s" % (ACTION_ADD, MAIN), timeout=60, log=True)
        n, nodes, xml = self.wait_for(20, labels=self.lab("add_title"))
        if not n:
            return False, "Add sheet %s not shown (screen: %s)" % (self.lab("add_title"), self.texts(nodes)[:12]), nodes
        field = next((x for x in nodes if x["cls"].endswith("EditText")), None)
        if not field:
            return False, "no text field in the Add sheet", nodes
        self.tap(field)
        self.d.sh("input text %s" % shlex.quote(url), timeout=30, log=True)
        time.sleep(1)
        self.d.sh("input keyevent 111")  # ESC: hide the keyboard, keep the sheet
        return True, "typed", nodes

    # Expected type words per fixture (word match, on non-editable text only: the link and name fields are excluded,
    # so a file name like doc.pdf cannot pass the step by itself).
    ADD_CASES = [
        ("B1", "/m/clip.mp4", "MP4 video", [r"\bmp4\b", r"\bvideo\b", r"\bmpeg-4\b"]),
        ("B2", "/m/tone.mp3", "MP3 audio", [r"\bmp3\b", r"\baudio\b"]),
        ("B3", "/m/photo.jpg", "JPEG image", [r"\bjpe?g\b", r"\bimage\b"]),
        ("B4", "/f/doc.pdf", "PDF document", [r"\bpdf\b"]),
        ("B5", "/f/archive.zip", "ZIP archive", [r"\bzip\b"]),
        ("B6", "/f/report.docx", "Word document (DOCX)", [r"\bdocx\b", r"\bword\b"]),
        ("B7", "/f/noext", "PDF by contents (no extension, octet-stream)", [r"\bpdf\b"]),
        ("B8", "/f/login.zip", "HTML / web page (login page served as .zip)", [r"\bhtml\b", r"web ?page", r"\blogin\b", r"sign.?in page"]),
    ]

    def add_sheet(self):
        anchors = [k for k in self.s if re.search(r"detect|identif|file_type|content_type|kind", k) and k.startswith(("add_", "disc", "pf_disc"))]
        anchor_rx = self.rx(*anchors)
        self.notes.append("Add-sheet type-line string keys found in the ref: %s" % (anchors or "none"))
        for sid, path, want, pats in self.ADD_CASES:
            url = self.base + path
            ok, why, _ = self.open_add_and_type(url)
            if not ok:
                self.record(sid, "B add sheet", "%s: detected-type line = %s" % (path, want), "FAIL", why)
                self.home()
                continue
            # wait for the probe to finish (the 'Checking…' line goes away), at most 25 s
            t0, nodes, xml = time.time(), [], ""
            probing = {l.lower() for l in self.lab("add_probing")}
            while time.time() - t0 < 25:
                xml = self.dump()
                nodes = nodes_of(xml)
                if not any(label(n).lower() in probing for n in nodes) and time.time() - t0 > 5:
                    break
                time.sleep(2)
            plain = [label(n) for n in nodes if label(n) and not n["cls"].endswith("EditText")]
            hit = [t for t in plain if any(re.search(p, t, re.I) for p in pats)]
            line = [t for t in plain if any(r.search(t) for r in anchor_rx)]
            wrong_zip = path.endswith("login.zip") and any(re.search(r"\bzip\b", t, re.I) for t in plain)
            status = "PASS" if hit and not wrong_zip else "FAIL"
            detail = "type line: %s; matching text: %s%s; sheet text: %s" % (
                line or "none found", hit or "none", "; WRONG: still claims ZIP" if wrong_zip else "", plain[:22])
            self.record(sid, "B add sheet", "%s: detected-type line = %s" % (path, want), status, detail, xml)
            self.home()

    # ------------------------------------------------------------------ streams
    def picker_and_output(self, sid, area, what, height, before, confirm_fallback=False):
        keys = self.lab("pf_streams_pick_title", "pf_streams_refused_title")
        n, nodes, xml = self.wait_for(20 if confirm_fallback else 40, labels=keys)
        via = ""
        if not n and confirm_fallback:
            c = self.find(nodes, labels=self.lab("add_confirm", "add_confirm_paused"))
            if c:
                self.tap(c)
                via = " (only after tapping '%s')" % label(c)
                n, nodes, xml = self.wait_for(30, labels=keys)
        picked = n and label(n).lower() in {l.lower() for l in self.lab("pf_streams_pick_title")}
        refusal = ""
        if n and not picked:
            refusal = " — refused: %s" % [t for t in self.texts(nodes)][:6]
        self.record(sid + ".3", area, "%s: quality picker opens" % what, "PASS" if picked else "FAIL",
                    ("'%s'%s%s; screen: %s" % (label(n), via, refusal, self.texts(nodes)[:20])) if n else
                    "neither %s appeared in 40 s; screen: %s" % (self.lab("pf_streams_pick_title"), self.texts(nodes)[:15]), xml)
        if not picked:
            self.record(sid + ".4", area, "%s: choose quality -> output file playable (ffprobe)" % what, "N/A", "no picker")
            return
        # choose the 180p variant (not the default) so the choice is visible in the output
        opt = self.find(nodes, regexes=[re.compile(r"(^|\D)180p?(\D|$)"), re.compile(r"320\s*[x×]\s*180")])
        chosen = label(opt) if opt else "default"
        if opt:
            self.tap(opt)
            nodes = self.nodes()
        dl = self.find(nodes, regexes=[re.compile("^" + re.escape(t)) for t in self.lab("pf_streams_download")])
        if not dl:
            self.d.sh("input swipe 540 1800 540 900 300")
            time.sleep(1)
            nodes = self.nodes()
            dl = self.find(nodes, regexes=[re.compile("^" + re.escape(t)) for t in self.lab("pf_streams_download")])
        if not dl:
            self.record(sid + ".4", area, "%s: choose quality -> output file playable (ffprobe)" % what, "FAIL",
                        "no Download button in the picker; screen: %s" % self.texts(nodes)[:20])
            return
        self.tap(dl)
        name, seen = self.wait_new_file(before, 240)
        xml = self.dump()
        if not name:
            self.record(sid + ".4", area, "%s: choose quality -> output file playable (ffprobe)" % what, "FAIL",
                        "chose '%s'; no output file in Download/PowerFast in 240 s (listing %s); screen: %s" % (
                            chosen, seen or "empty", self.texts(nodes_of(xml))[:20]), xml)
            return
        ok, desc = self.ffprobe(name, height if opt else None)
        self.record(sid + ".4", area, "%s: choose quality -> output file playable (ffprobe)" % what, "PASS" if ok else "FAIL",
                    "chose '%s'; output %s (%d bytes); %s" % (chosen, name, seen.get(name, 0), desc), xml)

    def streams(self):
        for sid, path, what in (("C1", "/hls/master.m3u8", "HLS (TS segments)"), ("C2", "/hlsf/master.m3u8", "HLS (fMP4 segments)"),
                                ("C3", "/dash/manifest.mpd", "DASH (MPD)")):
            before = self.public_files()
            ok, why, _ = self.open_add_and_type(self.base + path)
            if not ok:
                self.record(sid + ".3", "C streams", "%s: quality picker opens" % what, "FAIL", why)
                self.record(sid + ".4", "C streams", "%s: choose quality -> output file playable (ffprobe)" % what, "N/A", "no Add sheet")
            else:
                self.picker_and_output(sid, "C streams", what + " link in the Add sheet", 180, before, confirm_fallback=True)
            self.home()

    # ------------------------------------------------------------------ logcat
    def final_logcat(self):
        self.d.note_pids()
        _, crash, _ = self.d.adb("logcat", "-d", "-b", "crash", "-v", "threadtime", timeout=60)
        _, main, _ = self.d.adb("logcat", "-d", "-v", "threadtime", timeout=120)
        lines = main.splitlines()
        app = [redact(l) for l in lines if self.relevant(l)]
        open(os.path.join(self.a.out, "logcat_app.txt"), "w", encoding="utf-8").write("\n".join(app[-4000:]) + "\n")
        open(os.path.join(self.a.out, "logcat_crash.txt"), "w", encoding="utf-8").write(redact(crash))
        fatal = [l for l in crash.splitlines() + lines if APP in l and re.search(r"FATAL EXCEPTION|Process: " + re.escape(APP), l)]
        fatal += [l for l in lines if re.search(r"FATAL EXCEPTION", l) and l.split(None, 5)[2:3] and l.split(None, 5)[2] in self.d.pids]
        anr = [l for l in lines if re.search(r"ANR in " + re.escape(APP), l)]
        clear = [l for l in app if re.search(r"CLEARTEXT|Cleartext HTTP traffic", l, re.I)]
        self.record("L1", "logcat", "no FATAL exception / ANR of the app during the run", "PASS" if not fatal and not anr else "FAIL",
                    "FATAL: %d, ANR: %d%s%s" % (len(set(fatal)), len(anr), ("; first: " + redact(sorted(set(fatal))[0])[:300]) if fatal else "",
                                                ("; " + redact(anr[0])[:200]) if anr else ""))
        self.notes.append("cleartext-refusal lines in logcat: %d%s" % (len(clear), (" (first: %s)" % clear[0][:240]) if clear else ""))
        tags = {}
        for l in app:
            p = l.split(None, 6)
            if len(p) > 5:
                tags[p[5].rstrip(":")] = tags.get(p[5].rstrip(":"), 0) + 1
        self.notes.append("app log tags (lines): %s" % ", ".join("%s=%d" % kv for kv in sorted(tags.items(), key=lambda kv: -kv[1])[:20]))

    # ------------------------------------------------------------------ report
    def write(self, meta):
        json.dump(Fx.log, open(os.path.join(self.a.out, "host_access_log.json"), "w"), indent=0)
        counts = {s: sum(1 for r in self.steps if r["status"] == s) for s in ("PASS", "FAIL", "N/A")}
        L = ["# Media E2E — %s, API %s" % (meta["label"], self.a.api), "",
             "- Ref: `%s` (commit `%s`), cleartext shim: %s" % (meta["ref"], meta["sha"], meta["shim"]),
             "- Run: %s" % meta["run_url"], "- Finished: %s" % utc(), "- Evidence: %s" % EVIDENCE,
             "- Totals: PASS %d, FAIL %d, N/A %d" % (counts["PASS"], counts["FAIL"], counts["N/A"]), "",
             "| Step | Area | What | Result | Detail | Evidence |", "|---|---|---|---|---|---|"]
        for r in self.steps:
            ev = " ".join(x for x in ("[shot](%s)" % r["shot"] if r["shot"] else "", "[logcat](%s)" % r["logcat"] if r["logcat"] else "") if x)
            det = r["detail"].replace("|", "\\|").replace("\n", " ")
            L.append("| %s | %s | %s | **%s** | %s | %s |" % (r["id"], r["area"], r["step"].replace("|", "\\|"), r["status"], det, ev))
        L += ["", "## Notes", ""] + ["- " + n for n in self.notes + meta.get("notes", [])]
        L += ["", "Files: `steps.jsonl` (rows), `shots/` (360 px screenshots + UI dumps), `logcat_app.txt` (app pids and tags, "
              "secrets redacted), `logcat_crash.txt`, `host_access_log.json` (every request the guest made to the fixture server), "
              "`driver.log`."]
        open(os.path.join(self.a.out, "RESULTS.md"), "w", encoding="utf-8").write("\n".join(L) + "\n")
        json.dump({"meta": meta, "api": self.a.api, "counts": counts, "steps": self.steps},
                  open(os.path.join(self.a.out, "results.json"), "w"), indent=1, ensure_ascii=False)
        return counts

    def run(self, meta):
        try:
            self.setup()
            for part in self.a.parts.split(","):
                try:
                    {"A": self.browser, "B": self.add_sheet, "C": self.streams}[part.strip()]()
                except Exception as e:  # one broken area must not hide the others
                    self.log("area %s crashed: %r" % (part, e))
                    self.record(part + "-driver", "driver", "area %s ran to the end" % part, "FAIL", "driver error: %r" % e)
                    self.home()
            self.final_logcat()
        except Exception as e:
            self.log("setup failed: %r" % e)
            self.steps.append({"id": "S0", "area": "setup", "step": "emulator boot + install", "status": "FAIL",
                               "detail": repr(e)[:500], "shot": "", "logcat": ""})
        finally:
            counts = self.write(meta)
            self.d.stop()
        return counts


SECRET = re.compile(r"(?i)(cookie|set-cookie|authorization|proxy-authorization|x-api-key)(\s*[:=]\s*)([^\s,;]+[^\n]*)")
QSECRET = re.compile(r"(?i)([?&](?:token|access_token|sig|signature|key|auth|session|password)=)[^&\s]+")


def redact(s):
    return QSECRET.sub(r"\1<redacted>", SECRET.sub(r"\1\2<redacted>", s))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--api", required=True)
    ap.add_argument("--avd", required=True)
    ap.add_argument("--apk", required=True)
    ap.add_argument("--fixtures", required=True)
    ap.add_argument("--repo", required=True, help="checkout of the ref under test (strings)")
    ap.add_argument("--out", required=True)
    ap.add_argument("--port", type=int, default=5554)
    ap.add_argument("--port-http", type=int, default=8686)
    ap.add_argument("--parts", default="A,B,C")
    ap.add_argument("--meta", default="{}")
    a = ap.parse_args()
    a.out = os.path.abspath(a.out)
    meta = json.loads(a.meta)
    counts = Suite(a).run(meta)
    print("RESULT %s" % json.dumps(counts))
    return 0


if __name__ == "__main__":
    sys.exit(main())
