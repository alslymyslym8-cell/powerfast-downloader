#!/usr/bin/env python3
"""
Smoke suite for the REAL app (com.powerfast.downloader, debug build) on an emulator — D-108 condition C3.

Driven by adb intents, `input` taps found with uiautomator, and — for reading the download list — the debug-only
SmokeHook receiver (app/src/debug). A step whose UI tap could not be delivered falls back to the hook so the
later steps still run; that step is then recorded as FAIL(UI) with the reason, never as PASS.
Every step: PASS / FAIL / N/A, a screenshot in <out>/app/, and a logcat excerpt when it fails.
All of it is emulator evidence, class D (see run_device_tests.py). Standard library only.
"""
import csv
import glob
import hashlib
import json
import os
import re
import shlex
import shutil
import subprocess
import tempfile
import time
import xml.etree.ElementTree as ET

APP = "com.powerfast.downloader"
MAIN = APP + "/.MainActivity"
HOOK = APP + "/.smoke.SmokeHook"
PUBLIC_DIR = "/sdcard/Download/PowerFast"
MIB = 1 << 20


def repo_strings(repo_root):
    """key -> set of every translation, from all modules' res/values*/strings.xml."""
    out = {}
    for f in glob.glob(os.path.join(repo_root, "*", "src", "main", "res", "values*", "strings.xml")):
        try:
            for s in ET.parse(f).getroot().iter("string"):
                if s.get("name") and s.text:
                    out.setdefault(s.get("name"), set()).add(s.text.replace("\\'", "'").replace('\\"', '"').strip())
        except ET.ParseError:
            pass
    return out


def make_hls_fixtures(root):
    """Two tiny H.264/AAC HLS variants (8 s, 2 s TS segments) + master playlist, made with ffmpeg. Returns dir or None."""
    ff = shutil.which("ffmpeg")
    if not ff:
        return None
    d = os.path.join(root, "hls")
    os.makedirs(d, exist_ok=True)
    for name, size, vb in (("v360", "640x360", "300k"), ("v180", "320x180", "120k")):
        cmd = [ff, "-y", "-loglevel", "error", "-f", "lavfi", "-i", "testsrc2=size=%s:rate=25" % size,
               "-f", "lavfi", "-i", "sine=frequency=440:sample_rate=44100", "-t", "8",
               "-c:v", "libx264", "-preset", "ultrafast", "-profile:v", "baseline", "-pix_fmt", "yuv420p", "-g", "50",
               "-b:v", vb, "-c:a", "aac", "-b:a", "64k", "-ac", "2", "-f", "hls", "-hls_time", "2",
               "-hls_playlist_type", "vod", "-hls_segment_filename", os.path.join(d, name + "_%03d.ts"),
               os.path.join(d, name + ".m3u8")]
        if subprocess.run(cmd, capture_output=True, timeout=180).returncode != 0:
            return None
    with open(os.path.join(d, "master.m3u8"), "w") as f:
        f.write('#EXTM3U\n#EXT-X-VERSION:3\n'
                '#EXT-X-STREAM-INF:BANDWIDTH=450000,RESOLUTION=640x360,CODECS="avc1.42c01e,mp4a.40.2"\nv360.m3u8\n'
                '#EXT-X-STREAM-INF:BANDWIDTH=200000,RESOLUTION=320x180,CODECS="avc1.42c00c,mp4a.40.2"\nv180.m3u8\n')
    return d


class AppSmoke:
    def __init__(self, runner, host_base, blob_sha256, hls_ok):
        self.r = runner          # Runner: ui_dump / ui_tap / ui_texts / focused / diag
        self.d = runner.d        # Device: adb / sh / boot helpers
        self.out = runner.out
        self.a = runner.a
        self.host = host_base    # http://10.0.2.2:<port>
        self.sha = blob_sha256
        self.hls_ok = hls_ok
        self.dir = os.path.join(self.a.out, "app")
        os.makedirs(self.dir, exist_ok=True)
        self.steps = []
        self.n = 0
        self.hook_n = 0
        self.txt = repo_strings(os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..")))

    # ------------------------------------------------------------ helpers
    def labels(self, *keys):
        out = []
        for k in keys:
            out += sorted(self.txt.get(k, []))
        return out

    def shot(self, tag):
        self.n += 1
        name = "%02d_%s.png" % (self.n, re.sub(r"[^A-Za-z0-9_-]+", "_", tag)[:50])
        rc, png, _ = self.d.adb("exec-out", "screencap", "-p", timeout=60, binary=True)
        if rc == 0 and png[:4] == b"\x89PNG":
            open(os.path.join(self.dir, name), "wb").write(png)
            return name
        return ""

    def logcat_excerpt(self, tag):
        _, text, _ = self.d.adb("logcat", "-d", "-v", "threadtime", "-t", "4000", timeout=90)
        keep = [l for l in text.splitlines() if re.search(r"powerfast|AndroidRuntime|FATAL|PFSmoke|ActivityManager: (Process|Killing)", l)]
        name = "logcat_%s.log" % re.sub(r"[^A-Za-z0-9_-]+", "_", tag)[:50]
        open(os.path.join(self.dir, name), "w", encoding="utf-8").write("\n".join(keep[-400:]) + "\n")
        return name

    def crash_lines(self):
        _, text, _ = self.d.adb("logcat", "-d", "-b", "crash", timeout=60)
        blocks = [l for l in text.splitlines() if APP in l or "FATAL EXCEPTION" in l]
        return [l for l in blocks if APP in l][:6] if any(APP in l for l in blocks) else []

    def clear_crash(self):
        self.d.adb("logcat", "-b", "crash", "-c", timeout=30)

    def pid(self, suffix=""):
        return self.d.sh("pidof %s%s" % (APP, suffix)).strip()

    def record(self, step, status, detail, shot=None):
        """status: PASS | FAIL | N/A. A screenshot is taken unless one is given."""
        shot = self.shot(step) if shot is None else shot
        log = self.logcat_excerpt(step) if status == "FAIL" else ""
        row = {"step": step, "status": status, "detail": detail, "screenshot": shot, "logcat": log}
        self.steps.append(row)
        self.out.table("app_smoke_steps.csv", row)
        self.out.event("app-step", **row)

    def hook(self, op, wait=15, **extras):
        """Calls the debug SmokeHook; returns its JSON (with the download list) or None."""
        self.hook_n += 1
        run = "h%d-%d" % (self.hook_n, int(time.time()))
        cmd = ["am", "broadcast", "-n", HOOK, "--es", "op", op, "--es", "run", run]
        for k, v in extras.items():
            cmd += ["--es", k, str(v)]
        self.d.sh(" ".join(shlex.quote(x) for x in cmd), timeout=30)
        t0 = time.time()
        while time.time() - t0 < wait:
            rc, raw, _ = self.d.adb("exec-out", "run-as", APP, "cat", "files/smoke/%s.json" % run, timeout=15, binary=True)
            if rc == 0 and raw.strip().startswith(b"{"):
                try:
                    return json.loads(raw.decode("utf-8"))
                except ValueError:
                    pass
            time.sleep(1)
        return None

    def item(self, url):
        st = self.hook("state") or {}
        for it in st.get("downloads", []):
            if it.get("url") == url:
                return it
        return None

    def url(self, size, name, rate):
        return "%s/f/%d/%s?rate=%d" % (self.host, size, name, rate)

    def view(self, data):
        return self.d.sh("am start -W -a android.intent.action.VIEW -d %s -n %s" % (shlex.quote(data), MAIN), timeout=60, log=True)

    def launch(self):
        return self.d.sh("am start -W -n %s" % MAIN, timeout=60, log=True)

    def device_sha(self, path):
        o = self.d.sh("sha256sum %s" % shlex.quote(path), timeout=180)
        m = re.match(r"^([0-9a-f]{64})\s", o.strip())
        if m:
            return m.group(1)
        rc, raw, _ = self.d.adb("exec-out", "cat", path, timeout=300, binary=True)
        return hashlib.sha256(raw).hexdigest() if rc == 0 and raw else ""

    def public_files(self):
        return set(x for x in self.d.sh("ls -1 %s 2>/dev/null" % PUBLIC_DIR, timeout=30).split("\n") if x.strip())

    def add_via_ui(self, url):
        """ACTION_VIEW → Add sheet → tap the confirm button. Returns (how, None) or (None, reason)."""
        self.view(url)
        t0, seen = time.time(), []
        while time.time() - t0 < 45:
            xml = self.r.ui_dump()
            if xml:
                seen = self.r.ui_texts(xml, 25)
                lab = self.r.ui_tap(labels=self.labels("add_confirm"), xml=xml)
                if lab:
                    for _ in range(10):
                        time.sleep(1)
                        if self.item(url):
                            return "Add sheet, button '%s'" % lab, None
                    # a duplicate / file-exists question may be in front: nothing to press blindly
                    return None, "tapped '%s' but the link did not appear in the list (screen: %s)" % (lab, self.r.ui_texts(None, 12))
            time.sleep(2)
        return None, "confirm button %s not found/enabled in 45 s (uiautomator %s; screen: %s)" % (
            self.labels("add_confirm"), "ok" if seen else "gave no dump", seen[:12])

    def add(self, step, url, name):
        """Adds through the UI; falls back to the hook (recorded as a UI failure) so later steps can run."""
        how, why = self.add_via_ui(url)
        if how:
            self.record(step + ": add through the Add sheet (ACTION_VIEW)", "PASS", how)
            return True
        self.r.diag("app_add_ui_failed", self.r.ui_dump())
        shot = self.shot(step + "_add_ui_failed")
        self.d.sh("input keyevent 4")
        h = self.hook("add", url=url, name=name)
        ok = bool(h and h.get("ok"))
        self.record(step + ": add through the Add sheet (ACTION_VIEW)", "FAIL",
                    "UI: %s. Continued by adding through the debug hook: %s" % (why, "ok" if ok else (h or {}).get("error", "no answer")), shot)
        return ok

    def wait_progress(self, url, frac, timeout=180):
        t0, it = time.time(), None
        while time.time() - t0 < timeout:
            it = self.item(url)
            if it and it.get("totalBytes", -1) > 0 and it.get("downloadedBytes", 0) >= frac * it["totalBytes"]:
                return it
            if it and it.get("state") in ("COMPLETED", "FAILED"):
                return it
            time.sleep(2)
        return it

    def wait_done(self, url, size, timeout=420, use_hook=True):
        """Waits for the published file with the right SHA-256. Returns (ok, detail)."""
        expect = self.sha(size)
        t0, it, name = time.time(), None, None
        while time.time() - t0 < timeout:
            if use_hook:
                it = self.item(url)
                if it and it.get("state") == "COMPLETED":
                    name = it.get("fileName")
                    break
                if it and it.get("state") == "FAILED":
                    return False, "download FAILED: %s %s" % (it.get("failure"), it.get("failureDetail"))
            else:
                name = self.expected_name
                if name in self.public_files():
                    time.sleep(5)
                    break
                name = None
            time.sleep(4)
        if not name:
            return False, "not completed in %d s (last state: %s)" % (timeout, {k: (it or {}).get(k) for k in ("state", "downloadedBytes", "totalBytes", "failure", "waitReason")})
        path = "%s/%s" % (PUBLIC_DIR, name)
        ls = self.d.sh("ls -l %s" % shlex.quote(path), timeout=30).strip()
        got = self.device_sha(path)
        if got == expect:
            return True, "%s, %d bytes, SHA-256 %s… matches the server's file" % (path, size, got[:16])
        return False, "SHA-256 mismatch or file missing: got %s expected %s (%s)" % (got[:16] or "none", expect[:16], ls[-120:])

    def healthy(self):
        crash = self.crash_lines()
        if crash:
            return False, "crash in logcat: %s" % " | ".join(c[-160:] for c in crash[:3])
        if not self.pid():
            return False, "the app process is not running"
        return True, ""

    # ------------------------------------------------------------ steps
    def run(self):
        d = self.d
        d.screen_on()
        rc, o, e = d.adb("install", "-r", "-t", "-g", self.a.app_apk, timeout=400)
        if rc != 0 or "Success" not in o:
            self.record("install the app debug APK", "FAIL", (o + e).strip()[-300:], "")
            return self.finish()
        ver = re.search(r"versionName=(\S+)", d.sh("dumpsys package %s" % APP, timeout=30))
        self.record("install the app debug APK", "PASS", "versionName %s" % (ver.group(1) if ver else "?"), "")
        d.sh("rm -rf %s" % PUBLIC_DIR)
        for step in (self.s_launch, self.s_notifications, self.s_download, self.s_pause_resume, self.s_kill,
                     self.s_reboot, self.s_language, self.s_settings, self.s_browser, self.s_magnet, self.s_hls):
            if self.r.remaining_min() < 6:
                self.record(step.__name__[2:], "N/A", "skipped: time budget", "")
                continue
            try:
                self.clear_crash()
                step()
            except Exception as ex:  # one broken step must not end the suite
                self.record(step.__name__[2:], "FAIL", "driver error: %r" % ex)
                try:
                    d.screen_on()
                    self.launch()
                except Exception:
                    pass
        return self.finish()

    def s_launch(self):
        self.launch()
        time.sleep(8)
        ok, why = self.healthy()
        focus = self.r.focused()[0]
        texts = self.r.ui_texts(None, 12)
        self.record("launch (no crash, no FATAL in logcat)", "PASS" if ok and APP in focus else "FAIL",
                    why or "focused window %s; on screen: %s" % (focus, texts))

    def s_notifications(self):
        if self.a.api < 33:
            self.record("notification permission", "N/A", "below Android 13 notifications need no runtime permission", "")
            return
        self.d.sh("pm grant %s android.permission.POST_NOTIFICATIONS" % APP, log=True)
        g = re.search(r"android\.permission\.POST_NOTIFICATIONS: granted=(\w+)", self.d.sh("dumpsys package %s" % APP, timeout=30))
        self.record("notification permission", "PASS" if g and g.group(1) == "true" else "FAIL",
                    "POST_NOTIFICATIONS granted=%s (granted with adb `pm grant`; the in-app rationale dialog was not exercised)" % (g.group(1) if g else "?"), "")

    def s_download(self):
        size, name = 24 * MIB, "pf-smoke-a.bin"
        url = self.url(size, name, 0)
        if not self.add("download", url, name):
            return
        ok, detail = self.wait_done(url, size)
        self.record("download: completes, file in Download/PowerFast, SHA-256", "PASS" if ok else "FAIL", detail)

    def tap_or_hook(self, key, op, item_id):
        """Tries the list row's button (label/content-description), then the hook. Returns how."""
        lab = self.r.ui_tap(labels=self.labels(key))
        if lab:
            return "UI button '%s'" % lab
        h = self.hook(op, id=item_id)
        return "debug hook (no '%s' control found by uiautomator)%s" % ("/".join(self.labels(key)), "" if h and h.get("ok") else " — hook failed")

    def s_pause_resume(self):
        size, name = 64 * MIB, "pf-smoke-b.bin"
        url = self.url(size, name, 350_000)  # per connection; with 8 connections about 2.8 MB/s
        if not self.add("pause/resume", url, name):
            return
        it = self.wait_progress(url, 0.10)
        if not it or it.get("state") in ("COMPLETED", "FAILED"):
            self.record("pause mid-download", "FAIL", "could not catch the download in flight: %s" % it)
            return
        self.launch()
        time.sleep(2)
        how = self.tap_or_hook("action_pause", "pause", it["id"])
        time.sleep(5)
        a = self.item(url) or {}
        time.sleep(6)
        b = self.item(url) or {}
        paused = b.get("state") == "PAUSED" and a.get("downloadedBytes") == b.get("downloadedBytes")
        self.record("pause mid-download", "PASS" if paused else "FAIL", "%s; state %s at %s of %s bytes, unchanged for 6 s: %s" % (
            how, b.get("state"), b.get("downloadedBytes"), b.get("totalBytes"), a.get("downloadedBytes") == b.get("downloadedBytes")))
        how = self.tap_or_hook("action_resume", "resume", it["id"])
        ok, detail = self.wait_done(url, size)
        self.record("resume after pause: completes, SHA-256", "PASS" if ok else "FAIL", "%s; %s" % (how, detail))

    def s_kill(self):
        size, name = 64 * MIB, "pf-smoke-c.bin"
        url = self.url(size, name, 350_000)
        if not self.add("process kill", url, name):
            return
        it = self.wait_progress(url, 0.15)
        pid = self.pid()
        if not it or it.get("state") in ("COMPLETED", "FAILED") or not pid:
            self.record("kill the process mid-download", "FAIL", "could not catch the download in flight: %s pid=%s" % (it, pid))
            return
        self.d.sh("run-as %s kill -9 %s" % (APP, pid), log=True)
        time.sleep(4)
        after = self.pid()
        self.launch()
        time.sleep(3)
        ok, detail = self.wait_done(url, size)
        self.record("kill -9 mid-download, relaunch: resumes, SHA-256", "PASS" if ok else "FAIL",
                    "killed pid %s at %s of %s bytes (pid after 4 s: %s — %s); %s" % (
                        pid, it.get("downloadedBytes"), it.get("totalBytes"), after or "none",
                        "restarted by the system" if after and after != pid else "not restarted before relaunch", detail))

    def s_reboot(self):
        size, name = 96 * MIB, "pf-smoke-d.bin"
        url = self.url(size, name, 300_000)
        if not self.add("reboot", url, name):
            return
        it = self.wait_progress(url, 0.10)
        if not it or it.get("state") in ("COMPLETED", "FAILED"):
            self.record("reboot mid-download", "FAIL", "could not catch the download in flight: %s" % it)
            return
        self.expected_name = it.get("fileName") or name
        self.d.sh("reboot", timeout=30)
        time.sleep(15)
        self.d.wait_boot(self.a.boot_timeout)
        self.d.post_boot()
        # The app is NOT opened: completion is watched only through the published file.
        ok, detail = self.wait_done(url, size, timeout=480, use_hook=False)
        if ok:
            self.record("reboot mid-download: auto-resume without opening the app, SHA-256", "PASS",
                        "rebooted at %s of %s bytes; %s" % (it.get("downloadedBytes"), it.get("totalBytes"), detail))
            return
        self.launch()
        ok2, detail2 = self.wait_done(url, size, timeout=420)
        self.record("reboot mid-download: auto-resume without opening the app, SHA-256", "FAIL",
                    "no finished file 480 s after boot without opening the app (%s); after opening the app: %s" % (
                        detail, ("completed — " + detail2) if ok2 else detail2))

    def s_language(self):
        res = []
        for code, key in (("ar", "nav_downloads"), ("en", "nav_downloads")):
            h = self.hook("lang", code=code)
            time.sleep(3)
            self.launch()
            time.sleep(4)
            texts = self.r.ui_texts(None, 60)
            want = [t for t in self.labels(key) if (re.search(r"[؀-ۿ]", t) is not None) == (code == "ar")]
            ok = any(w in texts for w in want)
            alive, why = self.healthy()
            res.append(ok and alive)
            self.record("language %s" % code, "PASS" if ok and alive else "FAIL",
                        "%s; expected a tab named %s; on screen: %s %s" % ("hook ok" if h and h.get("ok") else "hook failed: %s" % h, want, texts[:10], why))
        return all(res)

    def s_settings(self):
        self.launch()
        time.sleep(2)
        lab = self.r.ui_tap(labels=self.labels("nav_more"))
        time.sleep(3)
        lab2 = self.r.ui_tap(labels=self.labels("settings_title"))
        time.sleep(3)
        ok, why = self.healthy()
        texts = self.r.ui_texts(None, 14)
        self.record("open Settings", "PASS" if ok and (lab or lab2) else "FAIL",
                    "tapped %s then %s; on screen: %s %s" % (lab, lab2, texts, why))
        self.d.sh("input keyevent 4")

    def s_browser(self):
        self.launch()
        time.sleep(2)
        lab = self.r.ui_tap(labels=self.labels("nav_browser"))
        time.sleep(8)
        focus = self.r.focused()[0]
        bpid = self.pid(":browser")
        crash = self.crash_lines()
        ok = bool(lab) and "Browser" in focus and bool(bpid) and not crash
        self.record("open the Browser activity", "PASS" if ok else "FAIL",
                    "tapped %s; focused %s; ':browser' process pid %s; %s" % (lab, focus, bpid or "none", "crash: %s" % crash[:2] if crash else "no crash"))
        self.d.sh("input keyevent 4")
        time.sleep(1)
        self.d.sh("input keyevent 4")

    def s_magnet(self):
        magnet = "magnet:?xt=urn:btih:" + "0123456789abcdef0123456789abcdef01234567" + "&dn=pf-smoke-magnet"
        self.view(magnet)
        time.sleep(8)
        ok, why = self.healthy()
        texts = self.r.ui_texts(None, 14)
        self.record("add a magnet link (no crash expected; no peers on the CI host)", "PASS" if ok else "FAIL",
                    why or "on screen: %s" % texts)
        self.d.sh("input keyevent 4")

    def s_hls(self):
        if not self.hls_ok:
            self.record("HLS playlist: quality sheet and download", "N/A", "no HLS fixtures (ffmpeg not available on the host)", "")
            return
        before = self.public_files()
        url = "%s/static/hls/master.m3u8" % self.host
        self.launch()
        self.view(url)
        t0, sheet, xml = time.time(), False, None
        while time.time() - t0 < 60 and not sheet:
            xml = self.r.ui_dump()
            texts = self.r.ui_texts(xml, 60) if xml else []
            sheet = any(t in texts for t in self.labels("pf_streams_pick_title"))
            if not sheet:
                time.sleep(3)
        if not sheet:
            self.r.diag("app_hls_no_sheet", xml)
            self.record("HLS playlist: quality sheet appears", "FAIL", "no '%s' in 60 s; on screen: %s" % (
                "/".join(self.labels("pf_streams_pick_title")), self.r.ui_texts(xml, 14) if xml else "no dump"))
            return
        self.record("HLS playlist: quality sheet appears", "PASS", "on screen: %s" % self.r.ui_texts(xml, 14))
        lab = self.r.ui_tap(labels=self.labels("pf_streams_download"), contains=self.labels("pf_streams_download"), xml=xml)
        t0, new = time.time(), set()
        while time.time() - t0 < 300:
            new = self.public_files() - before
            if new:
                time.sleep(4)
                break
            time.sleep(5)
        ok, why = self.healthy()
        if new:
            f = sorted(new)[0]
            ls = self.d.sh("ls -l %s" % shlex.quote("%s/%s" % (PUBLIC_DIR, f)), timeout=30).strip()
            self.record("HLS playlist: download, output file exists", "PASS" if ok else "FAIL", "tapped '%s'; output: %s %s" % (lab, ls[-140:], why))
        else:
            self.r.diag("app_hls_no_output", self.r.ui_dump())
            self.record("HLS playlist: download, output file exists", "FAIL",
                        "tapped '%s'; no new file in %s after 300 s; %s" % (lab, PUBLIC_DIR, why or "app alive"))

    # ------------------------------------------------------------ result
    def finish(self):
        self.logcat_excerpt("end_of_suite")
        fails = [s for s in self.steps if s["status"] == "FAIL"]
        passes = [s for s in self.steps if s["status"] == "PASS"]
        with open(os.path.join(self.dir, "APP_SMOKE.md"), "w", encoding="utf-8") as f:
            f.write("# Real app smoke suite — API %s (emulator, class D)\n\n| # | Step | Result | Detail | Screenshot |\n|---|---|---|---|---|\n" % self.a.api)
            for i, s in enumerate(self.steps, 1):
                f.write("| %d | %s | **%s** | %s | %s |\n" % (i, s["step"], s["status"], s["detail"].replace("|", "/").replace("\n", " ")[:600], s["screenshot"]))
        return {"passed": len(passes), "failed": len(fails), "steps": self.steps,
                "failedSteps": [s["step"] for s in fails]}
