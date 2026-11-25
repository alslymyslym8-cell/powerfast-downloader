#!/usr/bin/env python3
"""
Emulator device-test driver for the PowerFast R0 spikes (one Android API level per call).

Runs the spikes app's debug-only AutomationActivity through adb, with no UI taps, and collects its
JSON/CSV results plus host-side logs into --out. Used by .github/workflows/device-tests.yml.

EVERY RESULT IS EMULATOR EVIDENCE (class D): not a real device. The "power cut" of S2 Mode B is a
host SIGKILL of the emulator's qemu process; the host page cache may retain writes that the guest
never flushed, so this is weaker than a battery pull. See README "Device tests on emulators".

Standard library only (Python 3.9+). Spikes in order: S1 S19 S2A S2B S8 S6 S7 S16 S15.
"""
import argparse
import csv
import glob
import io
import json
import os
import random
import re
import shlex
import shutil
import signal
import socket
import struct
import subprocess
import sys
import tarfile
import threading
import time
import xml.etree.ElementTree as ET
from datetime import datetime, timezone
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlparse, parse_qs

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))  # app_smoke.py lives next to this file

PKG = "com.powerfast.downloader.spikes"
ACT = PKG + "/.automation.AutomationActivity"
EVIDENCE = ("emulator, class D — not a real device; power cut = host kill of the emulator process, "
            "host page cache may retain writes the guest did not flush")
HETZNER = "https://fsn1-speed.hetzner.com/1GB.bin"
HOST_PORT = 18090
ALL_SPIKES = ["S1", "S19", "S2A", "S2B", "S8", "APP", "S6", "S7", "S9", "S16", "S15", "S17"]  # APP = real app smoke suite
CKPT_TIME, CKPT_TOB = "time", "time-or-bytes"
# Questions an emulator cannot answer, recorded with every run (D-103: these results are the R0 device evidence).
EMULATOR_LIMITS = {
    "S1": "FUSE/MediaStore/SAF cost on real UFS/eMMC flash and OEM storage stacks; SD/OTG exFAT media",
    "S2A": "fdatasync latency and checkpoint cost on real UFS/eMMC flash; OEM process killers",
    "S2B": "real flash power loss: the host keeps qemu's writes in its page cache, so data the guest wrote but did not "
           "flush can survive; no torn flash pages, no capacitor/FTL behaviour",
    "S6": "OEM job throttling (One UI, HyperOS, ColorOS, EMUI); Wi-Fi radio loss on real hardware",
    "S7": "OEM Doze variants and battery savers; whether the 6-hour window is sliding or fixed needs the real limit",
    "S8": "OEM background killing and 'swipe = force stop' skins (Xiaomi, Huawei, Samsung); AOSP Recents only",
    "S9": "OEM fonts and Samsung font replacement; the 30-screen sample set and candidate font are not in R0",
    "S15": "Play/OEM installer policies, developer-verification advanced flow (none on emulator images)",
    "S16": "real Wi-Fi/cellular paths and carrier middleboxes (emulator NAT on the CI host)",
    "S17": "Android 17 memory limiter: no API 37 image in this matrix and no browser/torrent/FFmpeg components in R0",
    "APP": "OEM skins, real radios and real flash; the UI was driven by adb input, not by a person",
    "S19": "real SD/OTG media; exFAT (the emulator SD image is formatted FAT32/vfat)",
}
# Rough minutes per spike, used to skip spikes that no longer fit the job's time budget.
ESTIMATE_MIN = {"APP": 28, "S1": 20, "S19": 5, "S8": 13, "S6": 16, "S9": 4, "S16": 9, "S15": 5, "S17": 0}


def utc():
    return datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


class Out:
    """Driver log, event stream (every step, cycle and verdict) and CSV tables."""

    def __init__(self, root):
        self.root = root
        os.makedirs(root, exist_ok=True)
        self.log_f = open(os.path.join(root, "driver.log"), "a", encoding="utf-8")
        self.ev_f = open(os.path.join(root, "events.jsonl"), "a", encoding="utf-8")
        self.lock = threading.Lock()
        self.log("evidence: " + EVIDENCE)

    def log(self, msg):
        line = "%s %s" % (utc(), msg)
        with self.lock:
            print(line, flush=True)
            self.log_f.write(line + "\n")
            self.log_f.flush()

    def event(self, kind, **kw):
        rec = {"time": utc(), "kind": kind, "evidence": EVIDENCE}
        rec.update(kw)
        with self.lock:
            self.ev_f.write(json.dumps(rec, ensure_ascii=False) + "\n")
            self.ev_f.flush()
        self.log("EVENT %s %s" % (kind, json.dumps(kw, ensure_ascii=False)[:600]))

    def table(self, name, row):
        path = os.path.join(self.root, name)
        row = dict([("evidence_class", EVIDENCE)] + list(row.items()))
        new = not os.path.exists(path)
        with self.lock, open(path, "a", newline="", encoding="utf-8") as f:
            w = csv.DictWriter(f, fieldnames=list(row.keys()), extrasaction="ignore")
            if new:
                w.writeheader()
            w.writerow(row)


# ---------------------------------------------------------------- host test server (S6, S7)

def _make_block():
    r = random.Random(20261119)
    return bytes(r.getrandbits(8) for _ in range(65536))


BLOCK = _make_block()  # the byte at absolute offset p of every generated file is BLOCK[p % 65536]


def blob_sha256(size):
    """SHA-256 of the generated file of `size` bytes (/blob/<size> and /f/<size>/<name>)."""
    import hashlib
    h, left = hashlib.sha256(), size
    while left > 0:
        k = min(left, len(BLOCK))
        h.update(BLOCK[:k])
        left -= k
    return h.hexdigest()


class BlobHandler(BaseHTTPRequestHandler):
    """
    GET /blob/<size>?rate=<bytes/s> and /f/<size>/<name>?rate=…: generated bytes (the same at every offset for
    every request), Range/206, per-connection rate limit. GET /static/<path>: files under STATIC_ROOT (HLS fixtures).
    Every request is appended to REQUESTS (path, range, client port) for the smoke suite's evidence.
    """
    protocol_version = "HTTP/1.1"
    STATIC_ROOT = None
    REQUESTS = []
    TYPES = {".m3u8": "application/vnd.apple.mpegurl", ".ts": "video/mp2t", ".mp4": "video/mp4", ".m4s": "video/iso.segment",
             ".mpd": "application/dash+xml", ".html": "text/html; charset=utf-8"}

    def log_message(self, fmt, *args):
        pass

    def do_HEAD(self):
        self._serve(head=True)

    def do_GET(self):
        self._serve(head=False)

    def _serve(self, head):
        u = urlparse(self.path)
        BlobHandler.REQUESTS.append((time.time(), self.command, self.path, self.headers.get("Range"), self.client_address[1]))
        if u.path.startswith("/static/") and BlobHandler.STATIC_ROOT:
            self._static(u.path[len("/static/"):], head)
            return
        m = re.match(r"^/blob/(\d+)$", u.path) or re.match(r"^/f/(\d+)/[^/]+$", u.path)
        if not m:
            self.send_error(404)
            return
        size = int(m.group(1))
        rate = int(parse_qs(u.query).get("rate", ["0"])[0] or 0)
        start, end, status = 0, size - 1, 200
        rng = self.headers.get("Range")
        if rng:
            r = re.match(r"bytes=(\d*)-(\d*)", rng)
            if r and r.group(1):
                start = int(r.group(1))
                if r.group(2):
                    end = min(int(r.group(2)), size - 1)
                status = 206
            if start >= size:
                self.send_response(416)
                self.send_header("Content-Range", "bytes */%d" % size)
                self.send_header("Content-Length", "0")
                self.end_headers()
                return
        n = end - start + 1
        self.send_response(status)
        self.send_header("Content-Type", "application/octet-stream")
        self.send_header("Accept-Ranges", "bytes")
        self.send_header("ETag", '"pf-blob-%d"' % size)
        self.send_header("Content-Length", str(n))
        if status == 206:
            self.send_header("Content-Range", "bytes %d-%d/%d" % (start, end, size))
        self.end_headers()
        if head:
            return
        sent, t0 = 0, time.monotonic()
        try:
            while sent < n:
                o = (start + sent) % len(BLOCK)
                k = min(len(BLOCK) - o, n - sent)
                self.wfile.write(BLOCK[o:o + k])
                sent += k
                if rate > 0:
                    ahead = sent / rate - (time.monotonic() - t0)
                    if ahead > 0:
                        time.sleep(ahead)
        except (BrokenPipeError, ConnectionResetError, socket.timeout):
            pass


def _static_impl(self, rel, head):
    root = os.path.realpath(BlobHandler.STATIC_ROOT)
    path = os.path.realpath(os.path.join(root, rel))
    if not path.startswith(root + os.sep) or not os.path.isfile(path):
        self.send_error(404)
        return
    data = open(path, "rb").read()
    start, end, status = 0, len(data) - 1, 200
    r = re.match(r"bytes=(\d+)-(\d*)", self.headers.get("Range") or "")
    if r:
        start = int(r.group(1))
        end = min(int(r.group(2)), end) if r.group(2) else end
        status = 206
    self.send_response(status)
    self.send_header("Content-Type", BlobHandler.TYPES.get(os.path.splitext(path)[1], "application/octet-stream"))
    self.send_header("Accept-Ranges", "bytes")
    self.send_header("Content-Length", str(max(0, end - start + 1)))
    if status == 206:
        self.send_header("Content-Range", "bytes %d-%d/%d" % (start, end, len(data)))
    self.end_headers()
    if not head:
        try:
            self.wfile.write(data[start:end + 1])
        except (BrokenPipeError, ConnectionResetError, socket.timeout):
            pass


BlobHandler._static = _static_impl


def start_host_server(port):
    srv = ThreadingHTTPServer(("127.0.0.1", port), BlobHandler)
    srv.daemon_threads = True
    threading.Thread(target=srv.serve_forever, daemon=True).start()
    return srv


# ---------------------------------------------------------------- local HTTPS + HTTP/2 server (S16)

TLS_PORT = 18443
NGINX_CONF = """daemon off;
pid {d}/nginx.pid;
error_log {d}/error.log warn;
worker_processes 2;
events {{ worker_connections 256; }}
http {{
  log_format pf '$connection $connection_requests $server_protocol $status $request_method $uri "$http_range" $remote_port $bytes_sent';
  access_log {d}/access.log pf;
  client_body_temp_path {d}/t1; proxy_temp_path {d}/t2; fastcgi_temp_path {d}/t3; uwsgi_temp_path {d}/t4; scgi_temp_path {d}/t5;
  server {{
    listen 127.0.0.1:{port} ssl http2;
    ssl_certificate {cert};
    ssl_certificate_key {key};
    root {d}/www;
    limit_rate {rate};
    keepalive_timeout 30s;
  }}
}}
"""


def start_tls_server(work, cert, key, size_mib=160, rate="6m"):
    """
    nginx on 127.0.0.1:18443 (guest: https://10.0.2.2:18443/s16.bin): TLS, HTTP/2 and HTTP/1.1, ranges, per-connection
    rate limit, access log with the connection id of every request. Returns (process, url, access_log) or (None, reason, None).
    """
    import ssl
    nginx = shutil.which("nginx") or ("/usr/sbin/nginx" if os.path.exists("/usr/sbin/nginx") else None)
    if not nginx:
        return None, "nginx not installed on the host", None
    if not (cert and key and os.path.exists(cert) and os.path.exists(key)):
        return None, "no TLS certificate/key given (--tls-cert/--tls-key)", None
    work = os.path.abspath(work)
    os.makedirs(os.path.join(work, "www"), exist_ok=True)
    with open(os.path.join(work, "www", "s16.bin"), "wb") as f:
        for _ in range(size_mib * 16):
            f.write(BLOCK)
    conf = os.path.join(work, "nginx.conf")
    open(conf, "w").write(NGINX_CONF.format(d=work, port=TLS_PORT, cert=os.path.abspath(cert), key=os.path.abspath(key), rate=rate))
    proc = subprocess.Popen([nginx, "-c", conf, "-p", work], stdout=subprocess.DEVNULL, stderr=open(os.path.join(work, "stderr.log"), "wb"))
    ctx = ssl.create_default_context()
    ctx.check_hostname = False
    ctx.verify_mode = ssl.CERT_NONE
    for _ in range(30):
        try:
            with socket.create_connection(("127.0.0.1", TLS_PORT), timeout=2) as raw, ctx.wrap_socket(raw):
                return proc, "https://10.0.2.2:%d/s16.bin" % TLS_PORT, os.path.join(work, "access.log")
        except OSError:
            if proc.poll() is not None:
                break
            time.sleep(0.5)
    err = open(os.path.join(work, "stderr.log"), errors="replace").read()[-300:]
    return None, "nginx did not start: %s" % err.strip(), None


# ---------------------------------------------------------------- pcap analysis (S16)

def _sni(payload):
    """Server name from a TLS ClientHello at the start of a TCP payload, or None."""
    try:
        if len(payload) < 43 or payload[0] != 0x16 or payload[5] != 0x01:
            return None
        p = 9 + 2 + 32  # record hdr 5 + hs hdr 4, version, random
        p += 1 + payload[p]
        p += 2 + struct.unpack(">H", payload[p:p + 2])[0]
        p += 1 + payload[p]
        end = p + 2 + struct.unpack(">H", payload[p:p + 2])[0]
        p += 2
        while p + 4 <= end:
            et, el = struct.unpack(">HH", payload[p:p + 4])
            if et == 0:
                q = p + 4 + 2
                if payload[q] == 0:
                    ln = struct.unpack(">H", payload[q + 1:q + 3])[0]
                    return payload[q + 3:q + 3 + ln].decode("ascii", "replace")
            p += 4 + el
    except (IndexError, struct.error):
        return None
    return None


def analyze_pcap(path, host, headers_out=None, snap=160, ip_port=None):
    """
    Counts TCP SYNs and TLS flows toward `host` (SNI or resolved IP), and — with ip_port=(ip, port) — the SYNs
    toward that exact address (an IP literal sends no SNI). Optionally writes a header-only copy of the capture.
    """
    try:
        ips = [] if ip_port else sorted({a[4][0] for a in socket.getaddrinfo(host, 443, socket.AF_INET)})
    except OSError:
        ips = []
    res = {"pcap": os.path.basename(path), "host": host, "hostIpsResolvedOnHost": ips}
    if not os.path.exists(path):
        res["error"] = "no pcap"
        return res
    syns, sni_flows, packets = [], {}, 0
    out = open(headers_out, "wb") if headers_out else None
    with open(path, "rb") as f:
        gh = f.read(24)
        if len(gh) < 24:
            res["error"] = "empty pcap"
            return res
        magic = struct.unpack("<I", gh[:4])[0]
        en = "<" if magic in (0xA1B2C3D4, 0xA1B23C4D) else ">"
        link = struct.unpack(en + "I", gh[20:24])[0]
        if out:
            out.write(gh[:16] + struct.pack(en + "I", snap) + gh[20:24])
        while True:
            ph = f.read(16)
            if len(ph) < 16:
                break
            ts, frac, incl, orig = struct.unpack(en + "IIII", ph)
            data = f.read(incl)
            packets += 1
            if out:
                cut = data[:snap]
                out.write(struct.pack(en + "IIII", ts, frac, len(cut), orig) + cut)
            off = None
            if link == 1 and len(data) >= 14:
                et = struct.unpack(">H", data[12:14])[0]
                off = 14
                if et == 0x8100 and len(data) >= 18:
                    et = struct.unpack(">H", data[16:18])[0]
                    off = 18
                if et != 0x0800:
                    continue
            elif link in (101, 228):
                off = 0
            elif link == 113 and len(data) >= 16:
                off = 16
            if off is None or len(data) < off + 20:
                continue
            ip = data[off:]
            if ip[0] >> 4 != 4 or ip[9] != 6:
                continue
            ihl = (ip[0] & 15) * 4
            tcp = ip[ihl:]
            if len(tcp) < 20:
                continue
            sport, dport = struct.unpack(">HH", tcp[:4])
            flags = tcp[13]
            dst = socket.inet_ntoa(ip[16:20])
            key = (socket.inet_ntoa(ip[12:16]), sport, dst, dport)
            if flags & 0x02 and not flags & 0x10:
                syns.append((ts, key))
            payload = tcp[(tcp[12] >> 4) * 4:]
            if payload[:1] == b"\x16" and key not in sni_flows:
                s = _sni(payload)
                if s:
                    sni_flows[key] = s
    if out:
        out.close()
    target = [k for k, s in sni_flows.items() if s == host]
    tips = sorted({k[2] for k in target} | set(ips))
    res.update({
        "packets": packets,
        "linktype": link,
        "tlsFlowsWithTargetSni": len(target),
        "targetIpsSeen": sorted({k[2] for k in target}),
        "tcpSynToTargetIp443": sum(1 for _, k in syns if k[2] in tips and k[3] == 443),
        "distinctClientPortsToTarget": len({k[1] for _, k in syns if k[2] in tips and k[3] == 443}),
    })
    if ip_port:
        mine = [k for _, k in syns if k[2] == ip_port[0] and k[3] == ip_port[1]]
        res.update({"target": "%s:%d" % ip_port, "tcpSynToTarget": len(mine), "distinctClientPortsToTarget": len({k[1] for k in mine}),
                    "tcpSynTotal": len(syns)})
    return res


# ---------------------------------------------------------------- adb / emulator

class Device:
    def __init__(self, args, out):
        self.a = args
        self.out = out
        self.serial = "emulator-%d" % args.port
        sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT") or ""
        self.adb_bin = shutil.which("adb") or os.path.join(sdk, "platform-tools", "adb")
        self.emu_bin = os.path.join(sdk, "emulator", "emulator")
        self.avd_dir = os.path.join(os.environ.get("ANDROID_AVD_HOME") or os.path.expanduser("~/.android/avd"),
                                    args.avd + ".avd")
        self.proc = None
        self.emu_log = None
        self.boots = 0
        self.extra = []
        self.run_n = 0

    # adb ------------------------------------------------------------
    def adb(self, *args, timeout=60, binary=False):
        try:
            r = subprocess.run([self.adb_bin, "-s", self.serial] + list(args), capture_output=True, timeout=timeout)
            o = r.stdout if binary else r.stdout.decode("utf-8", "replace")
            e = r.stderr.decode("utf-8", "replace")
            return r.returncode, o, e
        except subprocess.TimeoutExpired:
            return -1, (b"" if binary else ""), "timeout after %ss" % timeout

    def sh(self, cmd, timeout=60, log=False):
        rc, o, e = self.adb("shell", cmd, timeout=timeout)
        if log:
            self.out.log("$ %s -> rc=%s %s %s" % (cmd, rc, o.strip()[:800], e.strip()[:300]))
        return o

    def read_data(self, rel, timeout=30):
        """A file under the app's data dir (/data/data/PKG/<rel>) via run-as (debug build)."""
        rc, o, _ = self.adb("exec-out", "run-as", PKG, "cat", rel, timeout=timeout, binary=True)
        return o if rc == 0 else b""

    def status(self, run):
        raw = self.read_data("files/automation/status/%s.json" % run)
        try:
            return json.loads(raw.decode("utf-8")) if raw else None
        except ValueError:
            return None

    def app(self, spike, wait=True, timeout=900, until=None, **extras):
        """As app_once; if the app answers "busy" (an earlier run never ended), force-stops it and retries once."""
        st = self.app_once(spike, wait=wait, timeout=timeout, until=until, **extras)
        if wait and st.get("state") == "ERROR" and str(st.get("message", "")).startswith("busy"):
            self.out.event("app-busy-retry", spike=spike, message=st.get("message"))
            self.sh("am force-stop %s" % PKG, log=True)
            time.sleep(2)
            st = self.app_once(spike, wait=wait, timeout=timeout, until=until, **extras)
        return st

    def app_once(self, spike, wait=True, timeout=900, until=None, **extras):
        """Starts AutomationActivity with string extras; waits for DONE/ERROR (or `until(status)`)."""
        self.run_n += 1
        run = "%s-%d-%d" % (spike, self.run_n, int(time.time()))
        cmd = ["am", "start", "-W", "-n", ACT, "--es", "spike", spike, "--es", "run", run]
        for k, v in extras.items():
            if v is None:
                continue
            cmd += ["--es", k, str(v).lower() if isinstance(v, bool) else str(v)]
        line = " ".join(shlex.quote(x) for x in cmd)
        self.out.event("app-start", spike=spike, run=run, extras={k: str(v) for k, v in extras.items()})
        self.sh(line, timeout=60, log=True)
        if not wait:
            return {"run": run, "state": "STARTED"}
        t0 = time.time()
        st = None
        while time.time() - t0 < timeout:
            st = self.status(run)
            if st and (st.get("state") in ("DONE", "ERROR") or (until and until(st))):
                break
            time.sleep(2)
        else:
            st = dict(st or {}, state="TIMEOUT", run=run)
        self.out.event("app-end", spike=spike, run=run, state=st.get("state"), message=st.get("message"),
                       seconds=round(time.time() - t0, 1))
        return st

    def pidof(self):
        return self.sh("pidof %s" % PKG).strip()

    # emulator ---------------------------------------------------------
    def configure_avd(self):
        cfg = os.path.join(self.avd_dir, "config.ini")
        want = {"hw.ramSize": "4096", "disk.dataPartition.size": "12G", "hw.cpu.ncore": "4",
                "hw.lcd.width": "1080", "hw.lcd.height": "2400", "hw.lcd.density": "420",
                "hw.keyboard": "yes", "hw.gpu.enabled": "yes", "hw.gpu.mode": "swiftshader_indirect",
                "hw.sdCard": "yes" if self.a.sdcard else "no", "fastboot.forceColdBoot": "yes"}
        lines = open(cfg, encoding="utf-8").read().splitlines() if os.path.exists(cfg) else []
        kept = [l for l in lines if l.split("=", 1)[0].strip() not in want]
        kept += ["%s=%s" % kv for kv in want.items()]
        with open(cfg, "w", encoding="utf-8") as f:
            f.write("\n".join(kept) + "\n")
        self.out.log("AVD config: %s" % want)

    def clear_locks(self):
        for p in glob.glob(os.path.join(self.avd_dir, "*.lock")):
            shutil.rmtree(p, ignore_errors=True) if os.path.isdir(p) else os.unlink(p)

    def start(self, extra=None):
        """Cold boot: -no-snapshot (no quick-boot load or save), headless, swiftshader GPU."""
        self.extra = list(extra or [])
        self.clear_locks()
        cmd = [self.emu_bin, "-avd", self.a.avd, "-port", str(self.a.port), "-no-snapshot", "-no-window",
               "-no-audio", "-no-boot-anim", "-gpu", "swiftshader_indirect", "-accel", "on",
               "-camera-back", "none", "-camera-front", "none", "-netdelay", "none", "-netspeed", "full"]
        if self.a.sdcard:
            cmd += ["-sdcard", os.path.abspath(self.a.sdcard)]
        cmd += self.extra
        self.emu_log = open(os.path.join(self.out.root, "emulator-console.log"), "ab")
        self.out.log("start emulator: " + " ".join(cmd))
        self.proc = subprocess.Popen(cmd, stdout=self.emu_log, stderr=subprocess.STDOUT, start_new_session=True)

    def wait_boot(self, timeout=600):
        t0 = time.time()
        self.adb("wait-for-device", timeout=timeout)
        while time.time() - t0 < timeout:
            if self.proc and self.proc.poll() is not None:
                raise RuntimeError("emulator exited with %s during boot" % self.proc.returncode)
            if self.sh("getprop sys.boot_completed", timeout=15).strip() == "1" and \
                    "package:" in self.sh("pm path android", timeout=15):
                return time.time() - t0
            time.sleep(2)
        raise RuntimeError("boot not completed in %ss" % timeout)

    def boot(self, extra=None, tries=3):
        """Starts the emulator and waits for boot; returns seconds from start to sys.boot_completed."""
        last = None
        for i in range(tries):
            t0 = time.time()
            self.start(extra)
            try:
                self.wait_boot(self.a.boot_timeout)
                self.boots += 1
                secs = time.time() - t0
                self.post_boot()
                self.out.event("boot", n=self.boots, seconds=round(secs, 1), attempt=i + 1, extra=" ".join(self.extra))
                return secs
            except RuntimeError as e:
                last = e
                self.out.event("boot-failed", attempt=i + 1, error=str(e))
                self.kill_hard(record=False)
        raise RuntimeError("emulator did not boot after %d attempts: %s" % (tries, last))

    def post_boot(self):
        for c in ("settings put global window_animation_scale 0", "settings put global transition_animation_scale 0",
                  "settings put global animator_duration_scale 0", "settings put system screen_off_timeout 1800000",
                  "svc power stayon true", "input keyevent 224", "wm dismiss-keyguard", "input keyevent 82"):
            self.sh(c, timeout=20)

    def emulator_pids(self):
        """(qemu pids, other pids) of this AVD's emulator, from /proc."""
        qemu, other = [], []
        for d in os.listdir("/proc"):
            if not d.isdigit():
                continue
            try:
                argv = open("/proc/%s/cmdline" % d, "rb").read().split(b"\0")
            except OSError:
                continue
            if not argv or not argv[0]:
                continue
            if int(d) in (os.getpid(), os.getppid()):
                continue
            a0 = os.path.basename(argv[0].decode("utf-8", "replace"))
            toks = [t.decode("utf-8", "replace") for t in argv]
            # exact tokens only: the driver's own "--avd <name>" must never match
            mine = ("@" + self.a.avd) in toks or any(toks[i] == "-avd" and toks[i + 1] == self.a.avd
                                                      for i in range(len(toks) - 1))
            if not mine:
                continue
            (qemu if a0.startswith("qemu-system") else other).append(int(d))
        return qemu, other

    @staticmethod
    def descendants(root):
        kids = {}
        for d in os.listdir("/proc"):
            if d.isdigit():
                try:
                    ppid = int(open("/proc/%s/stat" % d).read().rsplit(")", 1)[1].split()[1])
                except (OSError, IndexError, ValueError):
                    continue
                kids.setdefault(ppid, []).append(int(d))
        out, todo = [], [root]
        while todo:
            for c in kids.get(todo.pop(), []):
                out.append(c)
                todo.append(c)
        return out

    def kill_hard(self, record=True):
        """The 'power cut': SIGKILL of the qemu process (then of the launcher). Returns the qemu pids."""
        qemu, other = self.emulator_pids()
        if not qemu and self.proc:
            # no qemu-system* process recognised: kill everything the launcher started, and say so
            other = sorted(set(other) | set(self.descendants(self.proc.pid)) | {self.proc.pid})
            if record:
                self.out.event("power-cut-warning", note="no qemu-system process found; killed launcher descendants",
                               pids=other)
        t = time.time()
        for pid in qemu + other:
            try:
                os.kill(pid, signal.SIGKILL)
            except ProcessLookupError:
                pass
        if self.proc:
            try:
                self.proc.kill()
                self.proc.wait(timeout=30)
            except (subprocess.TimeoutExpired, OSError):
                pass
        for _ in range(60):
            q, o = self.emulator_pids()
            if not q and not o:
                break
            time.sleep(0.5)
        self.clear_locks()
        if record:
            self.out.event("power-cut", method="SIGKILL qemu", qemuPids=qemu, otherPids=other, at=t)
        self.proc = None
        return qemu

    def stop(self):
        """Graceful shutdown (flushes the guest and the -tcpdump file)."""
        if not self.proc:
            return
        self.adb("emu", "kill", timeout=30)
        try:
            self.proc.wait(timeout=120)
        except subprocess.TimeoutExpired:
            self.kill_hard(record=False)
        self.proc = None
        self.clear_locks()

    # device state helpers --------------------------------------------
    def wakefulness(self):
        m = re.search(r"mWakefulness=(\w+)", self.sh("dumpsys power", timeout=20))
        return m.group(1) if m else "?"

    def screen_off(self):
        self.sh("svc power stayon false")
        if self.wakefulness() == "Awake":
            self.sh("input keyevent 26")
            time.sleep(2)
        if self.wakefulness() == "Awake":
            self.sh("input keyevent 223")
            time.sleep(2)
        w = self.wakefulness()
        self.out.event("screen-off", wakefulness=w)
        return w

    def screen_on(self):
        self.sh("input keyevent 224")
        time.sleep(1)
        self.sh("wm dismiss-keyguard")
        self.sh("input keyevent 82")
        self.sh("svc power stayon true")

    def doze_on(self):
        self.sh("dumpsys battery unplug")
        self.sh("dumpsys deviceidle enable", log=True)
        o = self.sh("dumpsys deviceidle force-idle", log=True).strip()
        d = self.sh("dumpsys deviceidle get deep").strip()
        self.out.event("doze-on", forceIdle=o, deep=d)
        return d

    def doze_off(self):
        self.sh("dumpsys deviceidle unforce")
        self.sh("dumpsys battery reset")

    def screen_size(self):
        m = re.search(r"(\d+)x(\d+)", self.sh("wm size"))
        return (int(m.group(1)), int(m.group(2))) if m else (1080, 2400)

    # results ---------------------------------------------------------
    def pull(self, dest):
        """Copies files/automation/{results,status}, files/events and S2 rows from the app (run-as)."""
        os.makedirs(dest, exist_ok=True)
        rc, data, err = self.adb("exec-out", "run-as", PKG, "tar", "-cf", "-", "-C", "files",
                                 "automation/results", "automation/status", "events", "s2/rows.jsonl",
                                 "s2/progress.properties", timeout=180, binary=True)
        n = 0
        if data:
            try:
                with tarfile.open(fileobj=io.BytesIO(data)) as tf:
                    for m in tf.getmembers():
                        name = os.path.normpath(m.name)
                        if not m.isfile() or name.startswith("..") or os.path.isabs(name):
                            continue
                        target = os.path.join(dest, name)
                        os.makedirs(os.path.dirname(target), exist_ok=True)
                        with tf.extractfile(m) as src, open(target, "wb") as dst:
                            shutil.copyfileobj(src, dst)
                        n += 1
            except tarfile.TarError as e:
                self.out.log("tar pull failed (%s); falling back to cat" % e)
                n = 0
        if n == 0:
            for d in ("automation/results", "automation/status", "events"):
                for name in self.sh("run-as %s ls files/%s" % (PKG, d)).split():
                    raw = self.read_data("files/%s/%s" % (d, name))
                    if raw:
                        os.makedirs(os.path.join(dest, d), exist_ok=True)
                        open(os.path.join(dest, d, name), "wb").write(raw)
                        n += 1
        self.out.log("pulled %d file(s) to %s" % (n, dest))
        return n

    def save_logcat(self, tag):
        _, crash, _ = self.adb("logcat", "-d", "-b", "crash", timeout=60)
        _, main, _ = self.adb("logcat", "-d", "-v", "threadtime", timeout=120)
        keep = [l for l in main.splitlines() if re.search(r"PFAuto|powerfast|FATAL|ForegroundService|JobScheduler.*6006|PackageInstaller", l)]
        d = os.path.join(self.out.root, "logcat")
        os.makedirs(d, exist_ok=True)
        open(os.path.join(d, "crash-%s.log" % tag), "w").write(crash[-1_000_000:])
        open(os.path.join(d, "app-%s.log" % tag), "w").write("\n".join(keep)[-1_500_000:])


# ---------------------------------------------------------------- spikes

class Runner:
    def __init__(self, args):
        self.a = args
        self.out = Out(args.out)
        self.d = Device(args, self.out)
        self.t0 = time.time()
        self.verdicts = {}
        self.pulled = os.path.join(args.out, "device")
        self.host_url = None

    # helpers -----------------------------------------------------------
    def remaining_min(self):
        return self.a.budget_min - (time.time() - self.t0) / 60

    def verdict(self, spike, status, verdict, **details):
        v = {"status": status, "verdict": verdict, "evidence": EVIDENCE,
             "emulatorCannotAnswer": EMULATOR_LIMITS.get(spike, ""),
             "details": details}
        self.verdicts[spike] = v
        self.out.event("verdict", spike=spike, status=status, verdict=verdict)
        self.write_verdicts()

    def write_verdicts(self):
        doc = {"evidence": EVIDENCE, "api": self.a.api, "avd": self.a.avd, "startedAt": self.started,
               "elapsedMin": round((time.time() - self.t0) / 60, 1), "deviceProps": getattr(self, "props", {}),
               "emulatorCannotAnswer": EMULATOR_LIMITS, "spikes": self.verdicts}
        with open(os.path.join(self.a.out, "verdicts.json"), "w", encoding="utf-8") as f:
            json.dump(doc, f, indent=2, ensure_ascii=False)

    def pull(self):
        try:
            self.d.pull(self.pulled)
        except Exception as e:  # keep going: results of earlier pulls stay on disk
            self.out.log("pull failed: %s" % e)

    def latest(self, spike, pred=None):
        """Newest app result JSON for a spike (optionally filtered), as a dict."""
        files = sorted(glob.glob(os.path.join(self.pulled, "automation", "results", "%s_*.json" % spike)))
        for f in reversed(files):
            try:
                j = json.load(open(f, encoding="utf-8"))
            except ValueError:
                continue
            if pred is None or pred(j):
                j["_file"] = os.path.basename(f)
                return j
        return None

    def log_count(self, name, needle):
        raw = self.d.read_data("files/events/%s.log" % name).decode("utf-8", "replace")
        return sum(1 for l in raw.splitlines() if needle in l)

    def prefs_long(self, prefs, key):
        raw = self.d.read_data("shared_prefs/%s.xml" % prefs).decode("utf-8", "replace")
        m = re.search(r'<long name="%s" value="(-?\d+)"' % re.escape(key), raw)
        return int(m.group(1)) if m else 0

    # setup -------------------------------------------------------------
    def setup(self):
        self.started = utc()
        self.d.configure_avd()
        self.d.boot()
        self.props = {k: self.d.sh("getprop " + k).strip() for k in (
            "ro.build.fingerprint", "ro.build.version.release", "ro.build.version.sdk", "ro.product.model",
            "ro.kernel.qemu", "ro.boot.qemu")}
        self.out.event("device", **self.props)
        rc, o, e = self.d.adb("install", "-r", "-t", "-g", self.a.apk, timeout=300)
        self.out.event("install", apk=os.path.basename(self.a.apk), rc=rc, out=(o + e).strip()[-400:])
        if rc != 0 or "Success" not in o:
            raise RuntimeError("install failed: %s %s" % (o, e))
        self.d.sh("pm grant %s android.permission.POST_NOTIFICATIONS" % PKG)
        self.d.sh("device_config set_sync_disabled_for_tests persistent", log=True)
        st = self.d.app("STATUS", timeout=60)
        self.out.event("app-alive", status=st)
        if self.a.host_server:
            start_host_server(HOST_PORT)
            self.host_url = "http://10.0.2.2:%d/blob/%d" % (HOST_PORT, 1 << 30)
            self.host_base = "http://10.0.2.2:%d" % HOST_PORT
            import tempfile
            import app_smoke
            static = self.a.hls_dir and os.path.dirname(os.path.abspath(self.a.hls_dir.rstrip("/"))) or tempfile.mkdtemp(prefix="pf-static-")
            self.hls_ok = bool(self.a.hls_dir and os.path.exists(os.path.join(self.a.hls_dir, "master.m3u8"))) or \
                bool(app_smoke.make_hls_fixtures(static))
            BlobHandler.STATIC_ROOT = static
            self.out.log("static root %s (HLS fixtures: %s)" % (static, self.hls_ok))
            self.out.log("host test server on 127.0.0.1:%d (guest: %s)" % (HOST_PORT, self.host_url))

    def prepare_sd(self):
        """Makes the emulator's SD card image a mounted public volume (S19/S1); records how."""
        d = self.d
        how = "already mounted"
        vols = d.sh("sm list-volumes all", log=True)
        if not re.search(r"public:\S+ mounted", vols):
            disks = d.sh("sm list-disks", log=True).split()
            if disks:
                d.sh("sm partition %s public" % disks[0], timeout=180, log=True)
                how = "sm partition %s public (emulator -sdcard image, formatted by Android)" % disks[0]
            else:
                d.sh("sm set-virtual-disk true", log=True)
                time.sleep(10)
                disks = d.sh("sm list-disks", log=True).split()
                if disks:
                    d.sh("sm partition %s public" % disks[0], timeout=180, log=True)
                how = "sm set-virtual-disk true (file-backed virtual disk inside the guest, not the -sdcard image)"
            time.sleep(10)
            vols = d.sh("sm list-volumes all", log=True)
        mounts = d.sh("grep -E ' /storage/| /mnt/media_rw/' /proc/mounts", log=True)
        self.sd = {"method": how, "volumes": vols.strip(), "mounts": mounts.strip()}
        self.out.event("sd-card", **self.sd)

    # S1 ---------------------------------------------------------------
    # UI automation ----------------------------------------------------
    def ui_dump(self):
        """Window hierarchy XML from uiautomator (file, then /dev/tty), or None. Never returns a stale dump."""
        d, last = self.d, ""
        for _ in range(3):
            d.sh("rm -f /data/local/tmp/pf-ui.xml")
            out = d.sh("uiautomator dump /data/local/tmp/pf-ui.xml", timeout=45)
            rc, xml, _e = d.adb("exec-out", "cat", "/data/local/tmp/pf-ui.xml", timeout=20)
            if rc == 0 and "<hierarchy" in xml:
                return xml[xml.index("<hierarchy"):]
            rc, xml, _e = d.adb("exec-out", "uiautomator", "dump", "/dev/tty", timeout=45)
            if "<hierarchy" in xml and "</hierarchy>" in xml:
                return xml[xml.index("<hierarchy"):xml.rindex("</hierarchy>") + len("</hierarchy>")]
            last = (out + " | " + xml).strip()[:300]
            time.sleep(1)
        self.out.log("uiautomator dump failed 3 times: %s" % last)
        return None

    @staticmethod
    def ui_nodes(xml):
        try:
            root = ET.fromstring(xml)
        except (ET.ParseError, TypeError):
            return []
        nodes = []
        for n in root.iter("node"):
            m = re.match(r"\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]", n.get("bounds") or "")
            if not m:
                continue
            nodes.append({"text": (n.get("text") or "").strip(), "desc": (n.get("content-desc") or "").strip(),
                          "rid": n.get("resource-id") or "", "pkg": n.get("package") or "", "cls": n.get("class") or "",
                          "enabled": n.get("enabled") != "false", "bounds": tuple(map(int, m.groups()))})
        return nodes

    @staticmethod
    def ui_match(nodes, labels=(), ids=(), contains=()):
        want = [l.strip().lower() for l in labels if l]
        for n in nodes:
            if not n["enabled"] or n["bounds"][2] <= n["bounds"][0]:
                continue
            t, c = n["text"].lower(), n["desc"].lower()
            if (t and t in want) or (c and c in want) or any(n["rid"].endswith(i) for i in ids) or \
                    any(x.lower() in t or x.lower() in c for x in contains if x):
                return n
        return None

    def tap_xy(self, x, y):
        self.d.sh("input tap %d %d" % (x, y), log=True)

    def ui_tap(self, labels=(), ids=(), contains=(), xml=None):
        """Taps the first enabled node matching a label (text or content-desc), id suffix or substring."""
        xml = xml or self.ui_dump()
        n = self.ui_match(self.ui_nodes(xml), labels, ids, contains) if xml else None
        if not n:
            return None
        x1, y1, x2, y2 = n["bounds"]
        self.tap_xy((x1 + x2) // 2, (y1 + y2) // 2)
        return n["text"] or n["desc"] or n["rid"]

    def ui_texts(self, xml=None, limit=40):
        xml = xml or self.ui_dump()
        return [n["text"] or n["desc"] for n in self.ui_nodes(xml) if n["text"] or n["desc"]][:limit] if xml else []

    def focused(self):
        """(window name, frame) of the focused window from dumpsys window; frame may be None."""
        out = self.d.sh("dumpsys window", timeout=40)
        m = re.search(r"mCurrentFocus=Window\{(\w+) \S+ ([^}]+)\}", out)
        if not m:
            return "", None
        i = out.find("Window{%s " % m.group(1))
        blk = out[i:i + 6000] if i >= 0 else ""
        f = re.search(r"(?:mFrame|\bframe)=\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]", blk)
        return m.group(2), (tuple(map(int, f.groups())) if f else None)

    def top_view_bounds(self, rid, component=""):
        """Screen bounds of a View with resource id `rid` in the top activity (dumpsys activity top), or None."""
        out = self.d.sh("dumpsys activity top", timeout=40)
        blocks = re.split(r"\n(?=\s*ACTIVITY )", out)
        blk = next((b for b in blocks if component and component.split("/")[-1].lstrip(".") in b.split("\n", 1)[0]), blocks[-1])
        stack, found = [], None
        for line in blk.splitlines():
            m = re.match(r"^(\s+)[\w.$]+\{[0-9a-f]+ \S+ \S+ (-?\d+),(-?\d+)-(-?\d+),(-?\d+)", line)
            if not m:
                continue
            ind, l, t, r, b = len(m.group(1)), int(m.group(2)), int(m.group(3)), int(m.group(4)), int(m.group(5))
            while stack and stack[-1][0] >= ind:
                stack.pop()
            px, py = (stack[-1][1], stack[-1][2]) if stack else (0, 0)
            stack.append((ind, px + l, py + t))
            if line.rstrip().rstrip("}").endswith(rid) and r > l and b > t:
                found = (px + l, py + t, px + r, py + b)
        return found

    def diag(self, tag, xml=None):
        """Screenshot + UI dump into <out>/diag/ (at most 60), for the lead to see what the screen showed."""
        dd = os.path.join(self.a.out, "diag")
        os.makedirs(dd, exist_ok=True)
        if len(os.listdir(dd)) >= 120:
            return None
        self.diag_n = getattr(self, "diag_n", 0) + 1
        base = os.path.join(dd, "%03d_%s" % (self.diag_n, re.sub(r"[^A-Za-z0-9_.-]+", "_", tag)[:60]))
        rc, png, _e = self.d.adb("exec-out", "screencap", "-p", timeout=60, binary=True)
        if rc == 0 and png[:4] == b"\x89PNG":
            open(base + ".png", "wb").write(png)
        if xml:
            open(base + ".xml.txt", "w", encoding="utf-8").write(xml)
        return os.path.basename(base) + ".png"

    def tap_positive(self, labels, what):
        """
        Presses the positive button of a system dialog/picker. Chain: (1) uiautomator by label or android:id/button1;
        (2) the button1 View of the top activity from `dumpsys activity top`; (3) the bottom-end corner of a focused
        dialog window. Returns "method: label" or None. Each attempt is logged.
        """
        xml = self.ui_dump()
        if xml:
            lab = self.ui_tap(labels=labels, ids=(":id/button1",), xml=xml)
            if lab:
                return "uiautomator: %s" % lab
        name, frame = self.focused()
        w, h = self.d.screen_size()
        ox, oy = (frame[0], frame[1]) if frame else (0, 0)
        b = self.top_view_bounds("android:id/button1", name)
        if b:
            self.tap_xy(ox + (b[0] + b[2]) // 2, oy + (b[1] + b[3]) // 2)
            return "dumpsys activity top: android:id/button1 of %s" % name
        if frame and (frame[2] - frame[0] < w or frame[3] - frame[1] < h * 0.9):
            self.tap_xy(frame[2] - 170, frame[3] - 105)
            return "dialog corner of %s %s" % (name, frame)
        self.out.log("%s: nothing to tap (focus=%s frame=%s, uiautomator=%s, texts=%s)" % (
            what, name, frame, "ok" if xml else "FAILED", self.ui_texts(xml)[:15] if xml else []))
        return None

    def grant_saf_tree(self):
        """Opens the system folder picker on /sdcard/Documents/pf-saf and accepts it with adb input."""
        d = self.d
        d.screen_on()
        d.sh("mkdir -p /sdcard/Documents/pf-saf", log=True)
        init = "content://com.android.externalstorage.documents/document/primary%3ADocuments%2Fpf-saf"
        st = d.app("SAFPICK", wait=False, initialUri=init)
        run, taps, t0 = st["run"], [], time.time()
        while time.time() - t0 < 90:
            s2 = d.status(run)
            if s2 and s2.get("state") in ("DONE", "ERROR"):
                self.out.event("saf-pick", state=s2.get("state"), tree=s2.get("tree"), taps=taps)
                return s2.get("tree") if s2.get("state") == "DONE" else None
            name, _f = self.focused()
            if "documentsui" in name.lower() or "DocumentsActivity" in name or "PickActivity" in name:
                lab = self.tap_positive(["use this folder", "select", "allow", "استخدام هذا المجلد", "سماح", "السماح"], "SAF picker")
                if lab:
                    taps.append(lab)
                elif len(taps) == 0 and time.time() - t0 > 20:
                    self.diag("saf_picker_no_tap", self.ui_dump())
            time.sleep(3)
        self.diag("saf_picker_timeout", self.ui_dump())
        self.out.event("saf-pick", state="TIMEOUT", taps=taps, focus=self.focused()[0])
        d.sh("input keyevent 4")
        return None

    def s1(self):
        tree = None
        try:
            tree = self.grant_saf_tree()
        except Exception as e:
            self.out.log("SAF picker automation failed: %r" % e)
        st = self.d.app("S1", timeout=60 * 60, sizeMiB=self.a.s1_mib, saf=bool(tree),
                        medium="internal (emulator virtual disk)")
        self.pull()
        j = self.latest("S1")
        rows = (j or {}).get("rows", [])
        table = {"%s x%s" % (r.get("backend"), r.get("writers")): r.get("MBps") or r.get("error") for r in rows}
        ratios = {k: v for k, v in (j or {}).get("summary", {}).items() if k.startswith(("safToDirectRatio", "verdict_x"))}
        if not tree:
            v = "NOT EVALUABLE: SAF folder could not be granted through the picker with adb input (needs a person)"
        elif ratios:
            fails = [k for k, x in ratios.items() if k.startswith("verdict") and str(x).startswith("FAIL")]
            v = ("FAIL (emulator): SAF < 70 %% of direct at %s" % ", ".join(fails)) if fails else \
                "PASS (emulator): SAF >= 70 % of direct at 8/16/32 writers"
        else:
            v = "NOT EVALUABLE: SAF rows missing (see result rows)"
        self.verdict("S1", st.get("state"), v, throughputMBps=table, safTree=tree, ratios=ratios,
                     resultFile=(j or {}).get("_file"))

    # S19 --------------------------------------------------------------
    def s19(self):
        self.prepare_sd()
        st = self.d.app("S19", timeout=30 * 60, allocMiB=1024, big=True)
        self.pull()
        j = self.latest("S19")
        rows = (j or {}).get("rows", [])
        big = {r.get("volume"): r.get("result") for r in rows if r.get("test") == ">4 GiB write"}
        self.verdict("S19", st.get("state"), "RECORDED (behaviour matrix; FAT32 from the emulator SD image, no exFAT medium)",
                     sdCard=self.sd, over4GiB=big, rows=len(rows), resultFile=(j or {}).get("_file"))

    # S2 Mode A --------------------------------------------------------
    def s2a(self):
        """Mode A twice: checkpoint trigger time-only (2 s), then time-or-bytes (2 s or 16 MiB); one result file."""
        kills = self.a.kills
        states = {}
        for i, mode in enumerate((CKPT_TIME, CKPT_TOB)):
            if i and self.remaining_min() < kills * 0.08 + 8 + self.a.cycles * 2.4 + 12:
                self.out.event("s2a-trigger-skipped", trigger=mode, reason="time budget")
                break
            st = self.d.app("S2", timeout=kills * 25 + 2400, mode="A", cycles=kills, sizeMiB=self.a.s2_mib, rate=8_000_000,
                            ckptMode=mode, ckptIntervalMs=2000, ckptEveryMiB=16, killMinMs=500, killMaxMs=4000,
                            reset=(i == 0))
            states[mode] = st.get("state")
            self.pull()
        j = self.latest("S2", lambda x: x.get("summary", {}).get("mode") == "kill")
        s = (j or {}).get("summary", {})
        mism = int(s.get("sha256Mismatches", 0) or 0)
        per = {}
        for k, val in s.items():
            m = re.match(r"^(kills|downloadsVerified|lostBytesMedian|lostBytesP95|lostBytesMax|checkpointCostFractionMax|"
                         r"checkpointCostVerdict|checkpointP95MicrosMax)\[(.+)\]$", k)
            if m:
                per.setdefault(m.group(2), {})[m.group(1)] = val
        parts = []
        ok = mism == 0 and len(per) >= 1
        for trig, d in per.items():
            k_, v_ = int(d.get("kills", 0) or 0), int(d.get("downloadsVerified", 0) or 0)
            ok = ok and k_ >= max(300, kills) and v_ > 0
            parts.append("%s: %d kills, %d verified, lost p95 %s B, ckpt cost max %s" % (
                trig, k_, v_, d.get("lostBytesP95"), d.get("checkpointCostFractionMax")))
        if mism > 0:
            v = "FAIL: %d SHA-256 mismatch(es)" % mism
        elif ok and len(per) >= 2:
            v = "PASS (emulator), both triggers, 0 byte differences — " + "; ".join(parts)
        else:
            v = "INCOMPLETE — " + ("; ".join(parts) or "no kill rows")
        self.verdict("S2A", ",".join("%s=%s" % kv for kv in states.items()), v, perTrigger=per, summary=s,
                     resultFile=(j or {}).get("_file"))

    # S2 Mode B --------------------------------------------------------
    def s2b(self):
        a, d = self.a, self.d
        req = max(50, a.cycles)
        self.d.save_logcat("before-s2b")

        def supervising(st):
            return st.get("supervising") == "true" and st.get("workerStatus") in ("RUNNING", "COMPLETE")

        first = d.app("S2", timeout=180, until=supervising, mode="B", action="start", sizeMiB=a.s2_mib,
                      rate=a.s2b_rate, reset=True, ckptMode=a.s2b_ckpt, ckptIntervalMs=2000, ckptEveryMiB=16)
        if first.get("state") not in ("RUNNING",):
            self.out.log("S2B start status: %s" % first)
        done = 0
        for cycle in range(1, a.cycles + 1):
            per_cycle = 2.5
            if self.remaining_min() < a.reserve_min + per_cycle + 6:
                self.out.event("s2b-stopped-early", cycle=cycle, reason="time budget", remainingMin=round(self.remaining_min(), 1))
                break
            wait = random.uniform(a.cut_min_s, a.cut_max_s)
            time.sleep(wait)
            pr = d.read_data("files/s2/progress.properties", timeout=10).decode("utf-8", "replace")
            seen = dict(re.findall(r"^(\w+)=(.*)$", pr, re.M))
            t_cut = time.time()
            d.kill_hard()
            try:
                boot_s = d.boot()
            except RuntimeError as e:
                self.out.table("s2b_cycles.csv", {"cycle": cycle, "note": "BOOT FAILED: %s" % e})
                self.verdict("S2B", "ERROR", "FAIL: emulator did not boot after power cut %d (%s)" % (cycle, e))
                return
            t_launch = time.time()
            st = d.app("S2", timeout=240, until=supervising, mode="B", action="auto", sizeMiB=a.s2_mib, rate=a.s2b_rate,
                       ckptMode=a.s2b_ckpt, ckptIntervalMs=2000, ckptEveryMiB=16)
            done = cycle
            self.out.table("s2b_cycles.csv", {
                "cycle": cycle, "cutAtUtc": datetime.fromtimestamp(t_cut, timezone.utc).strftime("%H:%M:%S"),
                "waitBeforeCutS": round(wait, 1), "taskBeforeCut": seen.get("task", ""),
                "workerStatusBeforeCut": seen.get("status", ""), "committedSeenBeforeCut": seen.get("committed", ""),
                "receivedSeenBeforeCut": seen.get("received", ""), "bootS": round(boot_s, 1),
                "relaunchToSupervisingS": round(time.time() - t_launch, 1), "appState": st.get("state"),
                "taskAfter": st.get("task", ""), "interruptions": st.get("interruptions", ""),
                "committedAfterResume": st.get("committed", ""), "workerStatusAfter": st.get("workerStatus", ""),
            })
            if st.get("state") == "ERROR":
                self.out.log("S2B cycle %d app error: %s" % (cycle, st.get("message")))
        # Final boot: let the pending download finish uncut, verify it, save the S2 result.
        st = d.app("S2", timeout=1500, mode="B", action="final", sizeMiB=a.s2_mib, rate=a.s2b_rate, finishTimeoutS=1200,
                   ckptMode=a.s2b_ckpt, ckptIntervalMs=2000, ckptEveryMiB=16)
        if st.get("state") != "DONE":
            self.out.event("s2b-final-not-done", status=st)
        self.pull()
        j = self.latest("S2", lambda x: x.get("summary", {}).get("mode") == "powercut")
        s = (j or {}).get("summary", {})
        rows = (j or {}).get("rows", [])
        source = "app result file"
        if not j:
            # No result file (final run failed): count from the app's own row log, which survives every cut.
            source = "s2/rows.jsonl (no final result file: %s %s)" % (st.get("state"), st.get("message"))
            try:
                for line in open(os.path.join(self.pulled, "s2", "rows.jsonl"), encoding="utf-8"):
                    if line.strip() and not line.startswith("#"):
                        rows.append(json.loads(line))
            except (OSError, ValueError) as e:
                source += " — unreadable: %s" % e
            comp = [r for r in rows if r.get("kind") == "download-complete"]
            s = {"mode": "powercut (from rows.jsonl)", "powerCuts": sum(1 for r in rows if r.get("kind") == "power-cut-resume"),
                 "downloadsVerified": len(comp), "sha256Mismatches": sum(1 for r in comp if str(r.get("sha256Match")) == "false")}
        mism = int(s.get("sha256Mismatches", 0) or 0)
        ver = int(s.get("downloadsVerified", 0) or 0)
        costs = [float(r["checkpointCostFraction"]) for r in rows
                 if r.get("kind") == "download-complete" and re.match(r"^[0-9.]+$", r.get("checkpointCostFraction") or "")]
        if mism > 0:
            v = "FAIL: %d SHA-256 mismatch(es) after emulator power cuts" % mism
        elif done >= req and ver > 0:
            v = "PASS (emulator): %d power cuts, %d downloads verified, 0 byte differences" % (done, ver)
        else:
            v = "INCOMPLETE: %d power cuts (need %d), %d downloads verified, %d mismatches" % (done, req, ver, mism)
        self.d.sh("am force-stop %s" % PKG, log=True)  # nothing of S2 may still be running when the next spike starts
        self.verdict("S2B", st.get("state"), v, powerCuts=done, required=req, checkpointTrigger=a.s2b_ckpt, summary=s,
                     countedFrom=source, downloadsVerified=ver, sha256Mismatches=mism,
                     checkpointCostFractions=costs, criterionCheckpointCost="<= 0.05 of run time (reported by the app; "
                     "0 means the worker did not report it)", powerCutMethod="SIGKILL of the emulator qemu process + cold boot "
                     "(-no-snapshot); NOT a battery pull", resultFile=(j or {}).get("_file"))

    # S8 ---------------------------------------------------------------
    def recents_has_app(self):
        return bool(re.search(r"Recent #\d+:.*%s" % re.escape(PKG), self.d.sh("dumpsys activity recents", timeout=30)))

    def swipe_away(self):
        d = self.d
        d.sh("input keyevent KEYCODE_APP_SWITCH")
        time.sleep(3)
        w, h = d.screen_size()
        d.sh("input swipe %d %d %d %d 300" % (w // 2, int(h * 0.5), w // 2, int(h * 0.05)))
        time.sleep(3)
        d.sh("input keyevent 3")
        if not self.recents_has_app():
            return "gesture: Recents + swipe up (input)"
        listing = d.sh("am stack list", log=True)
        sid = None
        cur = None
        for line in listing.splitlines():
            m = re.match(r"\s*(?:Stack|RootTask) id=(\d+)", line)
            if m:
                cur = m.group(1)
            if PKG in line and cur:
                sid = cur
                break
        if sid:
            d.sh("am stack remove %s" % sid, log=True)
            time.sleep(2)
            if not self.recents_has_app():
                return "am stack remove %s (gesture did not remove the task)" % sid
        return "FAILED: task still in Recents after gesture and am stack remove"

    def s8(self):
        d = self.d
        for method in ("swipe", "force-stop", "am-kill"):
            d.screen_on()
            st = d.app("S8", timeout=120, action="arm", method=method, clearLogs="s8")
            beats, t_arm = 0, time.time()
            while time.time() - t_arm < 45:  # the heartbeat service writes one line every 5 s: wait for real work
                beats = self.log_count("s8", "heartbeat")
                if beats >= 3:
                    break
                time.sleep(3)
            if st.get("state") != "DONE" or beats < 2:
                self.out.table("s8_trials.csv", {"method": method, "how": "NOT RUN: arm %s, %d heartbeat(s) — trial not counted" % (
                    st.get("state"), beats), "armState": st.get("state"), "heartbeatsBeforeAction": beats})
                continue
            pid_before = d.pidof()
            d.sh("input keyevent 3")
            time.sleep(2)
            if method == "swipe":
                how = self.swipe_away()
            elif method == "force-stop":
                d.sh("am force-stop %s" % PKG, log=True)
                how = "am force-stop"
            else:
                d.sh("am kill %s" % PKG, log=True)
                how = "am kill (kills only if the process is in the background and killable)"
            time.sleep(3)
            pid_after = d.pidof()
            time.sleep(self.a.s8_wait_s)
            pid_late = d.pidof()
            rec = d.app("S8", timeout=120, action="record")
            self.out.table("s8_trials.csv", {"method": method, "how": how, "armState": st.get("state"),
                                             "heartbeatsBeforeAction": beats, "pidBefore": pid_before, "pidAfterAction": pid_after,
                                             "pidAfterWait": pid_late, "waitS": self.a.s8_wait_s,
                                             "recordState": rec.get("state")})
        self.pull()
        j = self.latest("S8")
        rows = [r for r in (j or {}).get("rows", []) if r.get("method")][-3:]
        got = {r.get("method"): r for r in rows}
        times = "; ".join("%s: rebuild %s ms, heartbeats %s, alarm away %s, job away %s, exit %s" % (
            m, r.get("rebuildMs") or "?", r.get("heartbeats"), r.get("alarmFiredWhileAway"), r.get("jobRanWhileAway"),
            r.get("lastExitReason")) for m, r in got.items())
        complete = all(m in got and got[m].get("rebuildMs") for m in ("swipe", "force-stop", "am-kill"))
        ok = complete and all(r.get("rebuildWithin1s") == "true" for r in rows)
        slow = [m for m, r in got.items() if r.get("rebuildMs") and r.get("rebuildWithin1s") != "true"]
        v = "PASS (emulator): alarms and jobs rebuilt within 1 s in all three trials" if ok else (
            "FAIL: rebuild above 1 s after %s (measured from process start; cold start on a software-GPU emulator)" % ", ".join(slow)
            if complete else "INCOMPLETE: trial(s) missing: %s" % ", ".join(m for m in ("swipe", "force-stop", "am-kill") if m not in got or not got[m].get("rebuildMs")))
        self.verdict("S8", "DONE", v + " — " + times + "; swipe = Recents gesture or task removal, see s8_trials.csv",
                     trials=rows, resultFile=(j or {}).get("_file"))

    # S6 ---------------------------------------------------------------
    def s6(self):
        d, a = self.d, self.a
        if a.api < 34:
            self.verdict("S6", "N/A", "N/A: user-initiated data transfer jobs need Android 14 (API 34)")
            return
        target = a.s6_gb * 1_000_000_000
        url = "%s?rate=%d" % (self.host_url, a.s6_rate)
        d.screen_on()
        st = d.app("S6", timeout=120, action="schedule", targetBytes=target, url=url, clearLogs="s6")
        self.out.event("s6-scheduled", message=st.get("message"))
        d.sh("input keyevent 3")
        d.screen_off()
        d.doze_on()
        t0 = time.time()
        limit = target / max(a.s6_rate, 1) * 3 + 900
        step = "running"

        def total():
            return self.prefs_long("transfer_s6", "total")

        def wait_total(frac, tmax):
            t = time.time()
            while time.time() - t < tmax and total() < target * frac and self.log_count("s6", "TARGET REACHED") == 0:
                time.sleep(10)
            self.out.table("s6_timeline.csv", {"t_s": round(time.time() - t0), "step": step, "totalBytes": total(),
                                               "jobStarts": self.log_count("s6", "onStartJob"),
                                               "jobStops": self.log_count("s6", "onStopJob")})

        wait_total(0.3, limit / 3)
        step = "network off 20 s (svc wifi/data disable)"
        d.sh("svc wifi disable", log=True)
        d.sh("svc data disable", log=True)
        time.sleep(20)
        d.sh("svc wifi enable", log=True)
        d.sh("svc data enable", log=True)
        wait_total(0.6, limit / 3)
        step = "reboot (app not opened afterwards)"
        starts_before = self.log_count("s6", "onStartJob")
        d.sh("reboot", timeout=30)
        time.sleep(15)
        try:
            d.wait_boot(a.boot_timeout)
            d.post_boot()
            d.sh("input keyevent 3")
            d.screen_off()
            d.doze_on()
        except RuntimeError as e:
            self.out.event("s6-reboot-failed", error=str(e))
        tb = time.time()
        restored = None
        while time.time() - tb < 420:
            if self.log_count("s6", "onStartJob") > starts_before:
                restored = round(time.time() - tb, 1)
                break
            time.sleep(5)
        self.out.event("s6-restore", restoredWithoutOpeningAppAfterS=restored)
        step = "after reboot"
        wait_total(1.01, max(60, limit - (time.time() - t0)))
        d.doze_off()
        d.screen_on()
        reached = self.log_count("s6", "TARGET REACHED") > 0
        d.app("S6", timeout=120, action="summarize")
        d.app("S6", timeout=60, action="cancel")
        self.pull()
        j = self.latest("S6")
        self.verdict("S6", "DONE", "%s; job restored after reboot without opening the app: %s" % (
            "target reached screen-off in Doze" if reached else "target NOT reached", "yes (%ss)" % restored if restored is not None else "no"),
                     targetBytes=target, rateBytesPerS=a.s6_rate, summary=(j or {}).get("summary"),
                     resultFile=(j or {}).get("_file"))

    # S7 ---------------------------------------------------------------
    def s7(self):
        d, a = self.d, self.a
        url = "%s?rate=%d" % (self.host_url, a.s7_rate)
        has_limit = a.api >= 35
        cfg = {}
        if has_limit:
            d.sh("device_config put activity_manager data_sync_fgs_timeout_duration %d" % a.s7_timeout_ms, log=True)
            cfg["data_sync_fgs_timeout_duration"] = d.sh("device_config get activity_manager data_sync_fgs_timeout_duration").strip()
        n = a.s7_timeouts if has_limit else 1
        misses = 0
        for i in range(1, n + 1):
            if self.remaining_min() < a.reserve_min * 0.5:
                self.out.event("s7-stopped-early", cycle=i, reason="time budget")
                break
            before = self.log_count("s7", "onTimeout") if i > 1 else 0
            d.screen_on()
            d.app("S7", timeout=120, action="start", url=url, finish=True, clearLogs="s7" if i == 1 else None)
            d.sh("input keyevent 3")
            d.screen_off()
            d.doze_on()
            t = time.time()
            seen = None
            if has_limit:
                while time.time() - t < a.s7_timeout_ms / 1000 + 150:
                    if self.log_count("s7", "onTimeout") > before:
                        seen = round(time.time() - t, 1)
                        break
                    time.sleep(5)
            else:
                time.sleep(a.s7_doze_min * 60)
            d.doze_off()
            d.screen_on()
            if not has_limit:
                d.app("S7", timeout=60, action="stop")
            self.out.table("s7_cycles.csv", {"cycle": i, "timeoutLimitPresent": has_limit, "onTimeoutAfterS": seen,
                                             "heartbeats": self.log_count("s7", "heartbeat"),
                                             "onTimeoutTotal": self.log_count("s7", "onTimeout")})
            if has_limit and seen is None:
                misses += 1
                if misses >= 2:
                    self.out.event("s7-no-timeout", note="no onTimeout twice in a row: the adb key may not apply on this image")
                    break
            else:
                misses = 0
        st = d.app("S7", timeout=120, action="summarize")
        if has_limit:
            d.sh("device_config delete activity_manager data_sync_fgs_timeout_duration")
        self.pull()
        j = self.latest("S7")
        s = (j or {}).get("summary", {})
        self.verdict("S7", st.get("state"), s.get("verdictSoFar", "no summary") if has_limit else
                     "N/A for the timeout part (6-hour dataSync limit exists from Android 15); Doze part: " +
                     str(s.get("q1_networkUpUnderFgsInDoze")),
                     deviceConfig=cfg, summary=s, windowQuestion="sliding vs fixed cannot be answered with a shortened "
                     "limit on an emulator; see README", resultFile=(j or {}).get("_file"))

    # APP: real app smoke suite (D-108 C3) -------------------------------
    def app(self):
        import app_smoke
        if not self.a.app_apk or not os.path.exists(self.a.app_apk):
            self.verdict("APP", "SKIPPED", "no app APK given (--app-apk)")
            return
        res = app_smoke.AppSmoke(self, self.host_base, blob_sha256, getattr(self, "hls_ok", False)).run()
        total = res["passed"] + res["failed"]
        v = ("PASS (emulator): all %d checked steps passed" % total) if res["failed"] == 0 and total else \
            "FAIL: %d of %d steps failed — %s" % (res["failed"], total, "; ".join(res["failedSteps"]))
        self.verdict("APP", "DONE", v, steps=[{k: s[k] for k in ("step", "status", "detail", "screenshot")} for s in res["steps"]],
                     report="app/APP_SMOKE.md")
        self.d.sh("am force-stop com.powerfast.downloader")

    # S9 / S17 ---------------------------------------------------------
    def s9(self):
        """Arabic text: screenshots of the spikes app's Arabic-first list screen at font scale 1.0, 1.5 and 2.0."""
        d = self.d
        d.screen_on()
        shots = []
        sd = os.path.join(self.a.out, "s9")
        os.makedirs(sd, exist_ok=True)
        for scale in ("1.0", "1.5", "2.0"):
            d.sh("settings put system font_scale %s" % scale)
            d.sh("am force-stop %s" % PKG)
            d.sh("am start -W -n %s/.MainActivity" % PKG, timeout=60)
            time.sleep(4)
            for part in ("top", "scrolled"):
                if part == "scrolled":
                    w, h = d.screen_size()
                    d.sh("input swipe %d %d %d %d 400" % (w // 2, int(h * 0.75), w // 2, int(h * 0.25)))
                    time.sleep(2)
                rc, png, _ = d.adb("exec-out", "screencap", "-p", timeout=60, binary=True)
                if rc == 0 and png[:4] == b"\x89PNG":
                    name = "S9_font%s_%s.png" % (scale, part)
                    open(os.path.join(sd, name), "wb").write(png)
                    shots.append(name)
        d.sh("settings put system font_scale 1.0")
        d.sh("am force-stop %s" % PKG)
        self.verdict("S9", "DONE", "PARTIAL: %d screenshots for visual review (no automatic clipping check; the 30 "
                     "sample screens and the candidate font are not in R0)" % len(shots), screenshots=shots)

    def s17(self):
        self.verdict("S17", "N/A", "N/A on this matrix: needs an Android 17 (API 37) image and the browser, torrent and "
                     "FFmpeg components, none of which exist in R0")

    # S16 + S15 (own boot with -tcpdump) -------------------------------
    PUBLIC_URLS = [HETZNER, "https://proof.ovh.net/files/1Gb.dat", "https://speed.cloudflare.com/__down?bytes=1073741824"]

    def s16(self):
        """
        Connection-count proof against the host's own HTTPS + HTTP/2 server (10.0.2.2:18443, nginx), because public
        speed-test hosts rate-limit CI addresses (HTTP 429 in run 44463496358). One more run against the public
        URLs is kept as information only.
        """
        d = self.d
        proc, url, access = start_tls_server(os.path.join(self.a.out, "s16-server"), self.a.tls_cert, self.a.tls_key)
        self.s16_local = url if proc else None
        self.s16_reason = None if proc else url
        self.s16_access = access
        self.out.event("s16-local-server", ok=bool(proc), detail=url)
        st = {"state": "SKIPPED"}
        if proc:
            st = d.app("S16", timeout=20 * 60, url=url, n=4, segMiB=8)
            self.pull()
        pub = d.app("S16", timeout=20 * 60, urls=",".join(self.PUBLIC_URLS), n=4, segMiB=8)
        self.pull()
        if proc:
            proc.terminate()
        j = self.latest("S16")
        self.s16_rows = (j or {}).get("rows", [])
        self.s16_state = "local=%s public=%s" % (st.get("state"), pub.get("state"))
        self.s16_file = (j or {}).get("_file")

    def s16_verdict(self, pcap):
        rows = getattr(self, "s16_rows", [])
        local = getattr(self, "s16_local", None)
        mine = [r for r in rows if local and r.get("url") == local]
        public = [{k: r.get(k) for k in ("url", "mode", "httpCodes", "tcpConnects", "protocols", "MBps")}
                  for r in rows if str(r.get("part")) == "1" and r.get("url") != local]
        if local:
            cap = analyze_pcap(pcap, "10.0.2.2", headers_out=os.path.join(self.a.out, "s16-headers.pcap"), ip_port=("10.0.2.2", TLS_PORT))
        else:
            used = next((r.get("url") for r in rows if r.get("url")), HETZNER)
            cap = analyze_pcap(pcap, urlparse(used).hostname, headers_out=os.path.join(self.a.out, "s16-headers.pcap"))
        try:
            os.unlink(pcap)  # the full capture is large; the header-only copy stays in the artifact
        except OSError:
            pass
        server = {}
        try:
            conns, protos, codes = set(), {}, {}
            for line in open(self.s16_access, errors="replace"):
                f = line.split()
                if len(f) >= 4:
                    conns.add(f[0])
                    protos[f[2]] = protos.get(f[2], 0) + 1
                    codes[f[3]] = codes.get(f[3], 0) + 1
            server = {"distinctConnections": len(conns), "requestsByProtocol": protos, "requestsByStatus": codes}
            shutil.copyfile(self.s16_access, os.path.join(self.a.out, "s16-server-access.log"))
            shutil.rmtree(os.path.join(self.a.out, "s16-server"), ignore_errors=True)
        except (OSError, TypeError) as e:
            server = {"error": str(e)}
        part1 = [r for r in (mine if local else rows) if str(r.get("part")) == "1"]
        app_connects = sum(int(r.get("tcpConnects") or 0) for r in part1)
        per_seg = next((r for r in part1 if r.get("mode") == "POOL_PER_SEGMENT"), {})
        shared = next((r for r in part1 if r.get("mode") == "SHARED_MULTIPLEXED"), {})
        h2 = "h2" in (shared.get("protocols") or "")
        socks = {r.get("test"): r for r in rows if str(r.get("part")) == "2"}
        syn = cap.get("tcpSynToTarget") if local else cap.get("tlsFlowsWithTargetSni")
        # Besides the counted segments the app opens a 1-byte URL probe and one request through its SOCKS5 proxy.
        ok = bool(local) and per_seg.get("connectionsEqualN") == "true" and app_connects > 0 and \
            syn is not None and app_connects <= syn <= app_connects + 3
        codes_ok = all(str(r.get("httpCodes")) == "206" for r in part1) and bool(part1)
        v = ("PASS (emulator): " if ok and h2 and codes_ok else "NOT PROVEN: ") + \
            "target %s; packet capture: %s TCP SYNs; app counted %d connects in the three modes (+ probe and SOCKS5 request); " \
            "per-segment mode %s connects for N=%s; shared mode %s connect(s), protocol %s; HTTP codes %s; server log: %s" % (
                local or cap.get("host"), syn, app_connects, per_seg.get("tcpConnects"), per_seg.get("segments"),
                shared.get("tcpConnects"), shared.get("protocols"), sorted({str(r.get("httpCodes")) for r in part1}), server)
        if not local:
            v += "; local HTTPS server unavailable (%s)" % getattr(self, "s16_reason", None)
        self.verdict("S16", getattr(self, "s16_state", "?"), v, pcap=cap, serverLog=server, part1=part1, socks5=socks,
                     publicUrlAttemptInformational=public, resultFile=getattr(self, "s16_file", None))

    def ui_tap_install(self):
        """If the package installer's confirmation is in front, presses Update/Install. Returns how, or None."""
        name, _f = self.focused()
        if "packageinstaller" not in name.lower() and "InstallStart" not in name and "PackageInstallerActivity" not in name:
            return None
        return self.tap_positive(["update", "install", "ok", "continue", "تحديث", "تثبيت", "موافق", "متابعة"], "S15 installer")

    def version_code(self):
        m = re.search(r"versionCode=(\d+)", self.d.sh("dumpsys package %s" % PKG, timeout=30))
        return int(m.group(1)) if m else -1

    def s15(self):
        d = self.d
        if not self.a.update_apk or not os.path.exists(self.a.update_apk):
            self.verdict("S15", "SKIPPED", "no update APK given")
            return
        d.screen_on()
        v0 = self.version_code()
        d.adb("push", self.a.update_apk, "/data/local/tmp/pf-update.apk", timeout=120)
        d.sh("cat /data/local/tmp/pf-update.apk | run-as %s sh -c 'mkdir -p files/s15 && cat > files/s15/update.apk'" % PKG,
             timeout=120, log=True)
        d.sh("run-as %s ls -l files/s15/update.apk" % PKG, log=True)
        d.sh("appops set %s REQUEST_INSTALL_PACKAGES allow" % PKG, log=True)
        st = d.app("S15", timeout=180, action="install", apk="s15/update.apk", flow="emulator: not shown")
        taps, t0, v1 = [], time.time(), v0
        while time.time() - t0 < 180:
            v1 = self.version_code()
            if v1 > v0:
                break
            label = self.ui_tap_install()
            if label:
                taps.append({"afterS": round(time.time() - t0, 1), "button": label})
            elif time.time() - t0 > 30 and not getattr(self, "_s15_diag", False):
                self._s15_diag = True
                self.diag("s15_no_tap", self.ui_dump())
            time.sleep(3)
        if v1 <= v0:
            self.diag("s15_still_old_version", self.ui_dump())
        time.sleep(5)
        summ = d.app("S15", timeout=120, action="summarize")
        self.pull()
        j = self.latest("S15")
        s = (j or {}).get("summary", {})
        if v1 <= v0:
            v = "FAIL: versionCode still %s after 180 s" % v1
        elif taps:
            v = "PASS (emulator): one-tap update — the installer dialog appeared and was accepted with adb input"
        else:
            v = "PASS (emulator): silent update — no confirmation dialog"
        self.verdict("S15", summ.get("state"), v, versionBefore=v0, versionAfter=v1, adbTaps=taps, installState=st.get("state"),
                     installerOfRecord="adb (the spikes app was installed by adb, not by itself)", summary=s,
                     resultFile=(j or {}).get("_file"))

    # main ---------------------------------------------------------------
    def run(self):
        wanted = [s.strip().upper() for s in self.a.spikes.split(",") if s.strip()]
        try:
            self.setup()
        except Exception as e:
            self.started = getattr(self, "started", utc())
            self.verdict("SETUP", "ERROR", "setup failed: %s" % e)
            self.finish()
            return 1
        cycles_est = self.a.cycles * 2.4 + 12
        est = dict(ESTIMATE_MIN, S2A=self.a.kills * 0.08 + 8, S2B=cycles_est,  # S2A: first trigger; the second checks again
                   S7=(self.a.s7_timeouts * (self.a.s7_timeout_ms / 60000 + 1.0) + 3) if self.a.api >= 35 else self.a.s7_doze_min + 4)
        tcpdump_booted = False
        for spike in [s for s in ALL_SPIKES if s in wanted]:
            need = est.get(spike, 10)
            if spike == "S2B":
                need = min(need, 6 * 2.4 + 12)  # S2B shrinks its cycle count to the budget instead of being skipped
            if self.remaining_min() < need:
                self.verdict(spike, "SKIPPED", "SKIPPED: time budget (%.0f min left, needs ~%.0f)" % (self.remaining_min(), need))
                continue
            self.out.event("spike-start", spike=spike, remainingMin=round(self.remaining_min(), 1))
            try:
                if spike in ("S16", "S15") and not tcpdump_booted:
                    self.d.save_logcat("before-tcpdump-boot")
                    self.d.stop()
                    self.pcap = os.path.abspath(os.path.join(self.a.out, "s16-full.pcap"))
                    self.d.boot(extra=["-tcpdump", self.pcap])
                    tcpdump_booted = True
                getattr(self, spike.lower())()
            except Exception as e:
                self.out.log("spike %s crashed in the driver: %r" % (spike, e))
                self.verdict(spike, "ERROR", "driver error: %r" % e)
                try:
                    if not self.d.proc or self.d.proc.poll() is not None:
                        self.d.boot()
                except Exception as e2:
                    self.out.log("re-boot failed: %r" % e2)
            self.pull()
        self.finish()
        return 0

    def finish(self):
        try:
            if self.d.proc:
                self.pull()
                self.d.save_logcat("end")
                self.d.stop()
        except Exception as e:
            self.out.log("final pull/stop failed: %r" % e)
        if getattr(self, "pcap", None) and hasattr(self, "s16_rows"):  # after the graceful stop: pcap is flushed
            try:
                self.s16_verdict(self.pcap)
            except Exception as e:
                self.verdict("S16", "ERROR", "pcap analysis failed: %r" % e)
        self.write_verdicts()
        label_tree(self.a.out)
        write_summary(self.a.out, self.a.api, self.verdicts)


# ---------------------------------------------------------------- labelling and summary

def label_tree(root):
    """Puts the evidence label into every JSON, CSV and log file of the result tree."""
    for dirpath, _, files in os.walk(root):
        for name in files:
            p = os.path.join(dirpath, name)
            try:
                if name.endswith(".json"):
                    j = json.load(open(p, encoding="utf-8"))
                    if isinstance(j, dict) and j.get("evidence") != EVIDENCE:
                        j = dict([("evidence", EVIDENCE)] + list(j.items()))
                        json.dump(j, open(p, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
                elif name.endswith(".csv"):
                    rows = list(csv.reader(open(p, encoding="utf-8", newline="")))
                    if rows and rows[0] and rows[0][0] != "evidence_class":
                        with open(p, "w", encoding="utf-8", newline="") as f:
                            w = csv.writer(f)
                            w.writerow(["evidence_class"] + rows[0])
                            for r in rows[1:]:
                                w.writerow([EVIDENCE] + r)
                elif name.endswith((".log", ".txt", ".jsonl")) and name not in ("events.jsonl", "driver.log"):
                    body = open(p, encoding="utf-8", errors="replace").read()
                    if not body.startswith("# evidence:"):
                        open(p, "w", encoding="utf-8").write("# evidence: %s\n%s" % (EVIDENCE, body))
            except (ValueError, OSError, csv.Error) as e:
                print("label skipped for %s: %s" % (p, e))
    open(os.path.join(root, "EVIDENCE.txt"), "w", encoding="utf-8").write(EVIDENCE + "\n")


def write_summary(root, api, verdicts):
    lines = ["# Device tests — API %s (emulator)" % api, "", "> **Evidence: %s**" % EVIDENCE, "",
             "| Spike | Run status | Verdict |", "|---|---|---|"]
    for k, v in verdicts.items():
        lines.append("| %s | %s | %s |" % (k, v.get("status"), str(v.get("verdict")).replace("|", "/")))
    text = "\n".join(lines) + "\n"
    open(os.path.join(root, "SUMMARY.md"), "w", encoding="utf-8").write(text)
    if os.environ.get("GITHUB_STEP_SUMMARY"):
        open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8").write(text)


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--api", type=int, required=True)
    p.add_argument("--avd", required=True)
    p.add_argument("--apk", required=True)
    p.add_argument("--update-apk")
    p.add_argument("--sdcard", help="emulator SD card image (mksdcard) for S19/S1")
    p.add_argument("--out", required=True)
    p.add_argument("--spikes", default=",".join(ALL_SPIKES))
    p.add_argument("--cycles", type=int, default=50, help="S2 Mode B power cuts (request: >= 50)")
    p.add_argument("--kills", type=int, default=300, help="S2 Mode A process kills (request: >= 300)")
    p.add_argument("--budget-min", type=float, default=250, help="driver time budget; later spikes are skipped past it")
    p.add_argument("--reserve-min", type=float, default=30, help="minutes S2B leaves for the spikes after it")
    p.add_argument("--port", type=int, default=5554)
    p.add_argument("--boot-timeout", type=int, default=600)
    p.add_argument("--s1-mib", type=int, default=2048)
    p.add_argument("--s2-mib", type=int, default=1024)
    p.add_argument("--s2b-rate", type=int, default=2_000_000, help="loopback server bytes/s per connection in Mode B")
    p.add_argument("--s2b-ckpt", default=CKPT_TOB, choices=[CKPT_TIME, CKPT_TOB], help="checkpoint trigger for Mode B")
    p.add_argument("--cut-min-s", type=float, default=3)
    p.add_argument("--cut-max-s", type=float, default=40)
    p.add_argument("--s6-gb", type=float, default=2)
    p.add_argument("--s6-rate", type=int, default=8_000_000)
    p.add_argument("--s7-rate", type=int, default=1_000_000)
    p.add_argument("--s7-timeouts", type=int, default=20)
    p.add_argument("--s7-timeout-ms", type=int, default=90_000)
    p.add_argument("--s7-doze-min", type=float, default=5)
    p.add_argument("--s8-wait-s", type=int, default=180)
    p.add_argument("--no-host-server", dest="host_server", action="store_false")
    p.add_argument("--tls-cert", help="certificate chain (PEM) for the local HTTPS server, signed by the CA built into the spikes debug APK")
    p.add_argument("--tls-key", help="private key (PEM) for --tls-cert")
    p.add_argument("--app-apk", help="PowerFast Downloader debug APK for the APP smoke suite")
    p.add_argument("--hls-dir", help="directory with HLS fixtures (master.m3u8 …) served at /static/hls/")
    p.add_argument("--seed", type=int, default=None)
    a = p.parse_args()
    random.seed(a.seed)
    return Runner(a).run()


if __name__ == "__main__":
    sys.exit(main())
