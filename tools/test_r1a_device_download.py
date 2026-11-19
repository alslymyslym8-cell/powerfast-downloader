"""Exercise the share sheet and verify bytes published by the installed APK on a fresh emulator."""
import hashlib
import json
import re
import shlex
import sqlite3
import subprocess
import sys
import tempfile
import time
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "com.powerfast.downloader"
DESTINATION = "/sdcard/Download/PowerFast"
EVIDENCE = Path("r1a-evidence")


def adb(*args, check=True):
    return subprocess.run(["adb", *args], check=check, stdout=subprocess.PIPE, timeout=30).stdout


def shell(*args, check=True):
    return adb("shell", shlex.join(args), check=check).decode().strip()


def snapshot():
    shell("uiautomator", "dump", "/sdcard/r1a-window.xml")
    xml = shell("cat", "/sdcard/r1a-window.xml")
    (EVIDENCE / "last-window.xml").write_text(xml)
    return ET.fromstring(xml)


def tap_node(node):
    left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds", "")))
    if right <= left or bottom <= top:
        return False
    shell("input", "tap", str((left + right) // 2), str((top + bottom) // 2))
    return True


def check_multi_share():
    links = ["https://example.test/item-one", "https://example.test/item-two"]
    shell("am", "start", "-W", "-p", PACKAGE, "-a",
          "android.intent.action.SEND_MULTIPLE", "-t", "text/plain", "--esal",
          "android.intent.extra.TEXT", ",".join(links))
    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        nodes = list(snapshot().iter("node"))
        for link in links:
            if not any(link in node.get("text", "") for node in nodes):
                break
        else:
            selected = next(node for node in nodes if links[1] in node.get("text", ""))
            if tap_node(selected):
                break
    else:
        raise AssertionError("Shared links did not appear as two selectable choices")

    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        if any(node.get("class") == "android.widget.EditText" and links[1] in node.get("text", "")
               for node in snapshot().iter("node")):
            print("Selected second shared link in download editor", flush=True)
            shell("input", "keyevent", "KEYCODE_BACK")
            return
    raise AssertionError("Selected link missing from download editor")


def confirm():
    width, height = map(int, re.findall(r"(\d+)x(\d+)", shell("wm", "size"))[-1])
    for _ in range(15):
        for node in snapshot().iter("node"):
            if node.get("text") not in {"Start download", "بدء التنزيل"}:
                continue
            if tap_node(node):
                return
        shell("input", "swipe", str(width // 2), str(height * 4 // 5),
              str(width // 2), str(height // 3), "400")
    raise AssertionError("Confirmation button missing from share sheet")


def task_diagnostic():
    # This isolated, fresh debug APK has only public test URLs. Keep explicitly selected state
    # fields, and discard the temporary Room snapshot rather than uploading the database.
    with tempfile.TemporaryDirectory() as tmp:
        for name in ("main.db", "main.db-wal"):
            cmd = ["adb", "exec-out", "run-as", PACKAGE, "cat", "databases/" + name]
            result = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, timeout=15)
            if result.returncode == 0:
                (Path(tmp) / name).write_bytes(result.stdout)
        db = sqlite3.connect(Path(tmp) / "main.db")
        try:
            fields = "id, state, stateReason, waitReason, errorDetail, doneBytes, totalBytes"
            rows = db.execute("SELECT " + fields + " FROM task ORDER BY id").fetchall()
            print("Task states: " + json.dumps(rows, ensure_ascii=False), flush=True)
        except sqlite3.Error as error:
            print("Could not read task diagnostic: " + str(error))
        finally:
            db.close()


def published():
    return set(shell("ls", "-1", DESTINATION, check=False).splitlines())


def digest(url):
    with urllib.request.urlopen(url, timeout=30) as response:
        return hashlib.file_digest(response, "sha256").hexdigest()


def check_download(url, expected, view=False):
    existing = published()
    if view:
        shell("am", "start", "-W", "-p", PACKAGE, "-a", "android.intent.action.VIEW",
              "-t", "application/octet-stream", "-d", url)
    else:
        shell("am", "start", "-W", "-p", PACKAGE, "-a", "android.intent.action.SEND",
              "-t", "text/plain", "--es", "android.intent.extra.TEXT", url)
    confirm()
    deadline = time.monotonic() + 240
    while time.monotonic() < deadline:
        for name in published() - existing:
            if name.startswith(".") or "/" in name:
                continue
            remote = DESTINATION + "/" + name
            result = shell("sha256sum", remote, check=False).split()
            if result and result[0] == expected:
                print(f"Verified {name}: SHA-256 {expected}", flush=True)
                return
        time.sleep(2)
    snapshot()
    task_diagnostic()
    raise AssertionError(f"Missing published SHA-256 {expected}")


if __name__ == "__main__":
    EVIDENCE.mkdir(exist_ok=True)
    # A public, versioned HTTPS artifact also exercises Android's normal certificate trust store.
    https = "https://raw.githubusercontent.com/gradle/gradle/v8.14.3/gradle/wrapper/gradle-wrapper.jar"
    if sys.argv[1] == "multi-share":
        check_multi_share()
    elif sys.argv[1] == "https":
        check_download(https, digest(https))
    elif sys.argv[1] == "interrupted-http":
        endpoint = "http://127.0.0.1:18080/f/r1a/33554432"
        expected = digest(endpoint)
        check_download(endpoint + "?dropOnceAt=25165824", expected, view=True)
        with urllib.request.urlopen("http://127.0.0.1:18080/stats", timeout=10) as response:
            stats = response.read().decode()
        (EVIDENCE / "fault-server-stats.txt").write_text(stats)
        if not re.search(r"inj_drop_once\D+1\b", stats):
            raise AssertionError("Reference file matched but interruption was never injected: " + stats)
    else:
        raise SystemExit("Expected https, interrupted-http, or multi-share")
