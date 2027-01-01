#!/usr/bin/env python3
"""
Test-harness shim, applied to the CHECKOUT under test only (never committed): a DEBUG-only network security config
that allows cleartext HTTP to 10.0.2.2 (the emulator's alias for the runner, where the fixture server listens).
  --mode off   do nothing (what the sponsor's build does: on 0.3.0 / 1d96cdd every http:// link is refused);
  --mode on    always add it;
  --mode auto  add it only when the app manifest does not already allow cleartext (D-113, main 7be4d76 does).
Prints one line "shim=<applied|not-needed|off>" for the results.
"""
import argparse
import os
import re

NSC = """<?xml version="1.0" encoding="utf-8"?>
<!-- E2E harness (tools/e2e-media/cleartext_shim.py), debug build of the run only: cleartext to the runner. -->
<network-security-config>
    <base-config>
        <trust-anchors><certificates src="system" /></trust-anchors>
    </base-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="false">10.0.2.2</domain>
    </domain-config>
</network-security-config>
"""


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--target", required=True)
    ap.add_argument("--mode", choices=("off", "on", "auto"), default="auto")
    a = ap.parse_args()
    if a.mode == "off":
        print("shim=off")
        return
    main_manifest = open(os.path.join(a.target, "app/src/main/AndroidManifest.xml"), encoding="utf-8").read()
    has_nsc = "networkSecurityConfig" in main_manifest
    allows = has_nsc or re.search(r'usesCleartextTraffic="true"', main_manifest)
    if a.mode == "auto" and allows:
        print("shim=not-needed")
        return
    res = os.path.join(a.target, "app/src/debug/res/xml")
    os.makedirs(res, exist_ok=True)
    open(os.path.join(res, "pf_e2e_cleartext.xml"), "w", encoding="utf-8").write(NSC)
    mf = os.path.join(a.target, "app/src/debug/AndroidManifest.xml")
    attr = 'android:networkSecurityConfig="@xml/pf_e2e_cleartext"' + (' tools:replace="android:networkSecurityConfig"' if has_nsc else "")
    if os.path.exists(mf):
        s = open(mf, encoding="utf-8").read()
        s = re.sub(r'\s+android:networkSecurityConfig="[^"]*"', "", s)
        if "xmlns:tools" not in s:
            s = s.replace("<manifest ", '<manifest xmlns:tools="http://schemas.android.com/tools" ', 1)
        if re.search(r"<application\b", s):
            s = re.sub(r"<application\b", "<application " + attr, s, count=1)
        else:
            s = s.replace("</manifest>", "    <application %s />\n</manifest>" % attr)
    else:
        s = ('<?xml version="1.0" encoding="utf-8"?>\n<manifest xmlns:android="http://schemas.android.com/apk/res/android"\n'
             '    xmlns:tools="http://schemas.android.com/tools">\n    <application %s />\n</manifest>\n' % attr)
    open(mf, "w", encoding="utf-8").write(s)
    print("shim=applied")


if __name__ == "__main__":
    main()
