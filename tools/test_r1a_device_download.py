"""Exercise the share sheet and verify bytes published by the installed APK on a fresh emulator."""
import hashlib
import re
import shlex
import subprocess
import sys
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


def confirm():
    width, height = map(int, re.findall(r"(\d+)x(\d+)", shell("wm", "size"))[-1])
    for _ in range(15):
        for node in snapshot().iter("node"):
            if node.get("text") not in {"Start download", "بدء التنزيل"}:
                continue
            left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds", "")))
            if right > left and bottom > top:
                shell("input", "tap", str((left + right) // 2), str((top + bottom) // 2))
                return
        shell("input", "swipe", str(width // 2), str(height * 4 // 5),
              str(width // 2), str(height // 3), "400")
    raise AssertionError("Confirmation button missing from share sheet")


def published():
    return set(shell("ls", "-1", DESTINATION, check=False).splitlines())


def digest(url):
    with urllib.request.urlopen(url, timeout=30) as response:
        return hashlib.file_digest(response, "sha256").hexdigest()


def check_share(url, expected):
    existing = published()
    shell("am", "start", "-W", "-n", PACKAGE + "/.MainActivity", "-a",
          "android.intent.action.SEND", "-t", "text/plain", "--es", "android.intent.extra.TEXT", url)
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
    raise AssertionError(f"Missing published SHA-256 {expected}")


if __name__ == "__main__":
    EVIDENCE.mkdir(exist_ok=True)
    # A public, versioned HTTPS artifact also exercises Android's normal certificate trust store.
    https = "https://raw.githubusercontent.com/gradle/gradle/v8.14.3/gradle/wrapper/gradle-wrapper.jar"
    if sys.argv[1] == "https":
        check_share(https, digest(https))
    elif sys.argv[1] == "interrupted-http":
        endpoint = "http://127.0.0.1:18080/f/r1a/33554432"
        expected = digest(endpoint)
        check_share(endpoint + "?dropOnceAt=25165824", expected)
        with urllib.request.urlopen("http://127.0.0.1:18080/stats", timeout=10) as response:
            stats = response.read().decode()
        (EVIDENCE / "fault-server-stats.txt").write_text(stats)
        if not re.search(r"inj_drop_once\D+1\b", stats):
            raise AssertionError("Reference file matched but interruption was never injected: " + stats)
    else:
        raise SystemExit("Expected https or interrupted-http")
