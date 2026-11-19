"""Drive the two Android system confirmations; success is proven by installed code and retained state."""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "com.powerfast.downloader"

def adb(*args, check=True, timeout=20, **options):
    return subprocess.run(["adb", *args], check=check, timeout=timeout, **options)

def output(*args):
    return adb(*args, stdout=subprocess.PIPE, text=True).stdout

def tap_installer(accepted):
    until = time.monotonic() + 110
    while time.monotonic() < until:
        try:
            adb("shell", "uiautomator", "dump", "/sdcard/pf-update-ui.xml", stdout=subprocess.DEVNULL)
            root = ET.fromstring(output("exec-out", "cat", "/sdcard/pf-update-ui.xml"))
        except (subprocess.SubprocessError, ET.ParseError):
            time.sleep(1)
            continue
        for node in root.iter("node"):
            fields = node.attrib
            if "packageinstaller" not in fields.get("package", "") and "permissioncontroller" not in fields.get("package", ""):
                continue
            label = fields.get("text", "").strip().lower()
            expected = {"install", "update", "تثبيت", "تحديث"} if accepted else {"cancel", "إلغاء"}
            if label in expected and fields.get("enabled") == "true":
                x1, y1, x2, y2 = map(int, re.findall(r"\d+", fields["bounds"]))
                adb("shell", "input", "tap", str((x1+x2)//2), str((y1+y2)//2))
                return
        time.sleep(1)
    raise RuntimeError("Android installer confirmation did not appear")

def main():
    baseline, candidate, probe = sys.argv[1:]
    adb("install", "-r", "-t", baseline)
    adb("install", "-r", "-t", probe)
    adb("shell", "appops", "set", PACKAGE, "REQUEST_INSTALL_PACKAGES", "allow")
    with Path(candidate).open("rb") as stream:
        adb("shell", "-T", f"run-as {PACKAGE} sh -c 'mkdir -p files && cat > files/candidate.apk'", stdin=stream, timeout=120)
    with Path("updater-instrumentation.log").open("w") as log:
        proc = subprocess.Popen(["adb", "shell", "am", "instrument", "-w", PACKAGE + ".test/com.powerfast.downloader.update.UpdateInstallerProbe"], stdout=log, stderr=log)
        try:
            tap_installer(False)
            deadline = time.monotonic() + 90
            while adb("shell", "run-as", PACKAGE, "test", "-f", "files/refusal-proven", check=False).returncode:
                if time.monotonic() >= deadline:
                    raise RuntimeError("no persisted refusal evidence after the platform cancellation")
                time.sleep(1)
            tap_installer(True)
            end = time.monotonic() + 100
            while time.monotonic() < end:
                if re.search(r"versionCode=2\b", output("shell", "dumpsys", "package", PACKAGE)):
                    witness = output("shell", "run-as", PACKAGE, "cat", "files/refusal-proven")
                    assert witness.strip() == "kept version 1; one refusal notification"
                    print("PASS: cancelled update retained v1 and posted one notice; confirmed update installed v2 with app data intact")
                    return
                time.sleep(1)
            raise RuntimeError("installed version did not advance")
        except Exception:
            # This runner contains only generated APKs and an isolated empty app profile.
            print(output("shell", "dumpsys", "activity", "activities")[-12000:])
            print(output("exec-out", "cat", "/sdcard/pf-update-ui.xml")[-12000:])
            print(output("logcat", "-d", "-s", "AndroidRuntime:E", "ActivityTaskManager:W")[-12000:])
            raise
        finally:
            proc.terminate()
            proc.wait(timeout=20)

if __name__ == "__main__":
    main()
