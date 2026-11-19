# Browser notices (R1b :browser) — NFR-COMP-08, DR7

| Component | Where | Licence | Shipped in APK |
|---|---|---|---|
| androidx.webkit:webkit 1.14.0 | :browser (profiles, proxy override, document-start scripts) | Apache-2.0 | yes |
| androidx.room 2.8.3 (runtime, ktx; compiler at build time) | :browser browser.db | Apache-2.0 | yes (compiler: no) |
| androidx.compose material-icons-core (BOM) | :browser UI | Apache-2.0 | yes |
| Android System WebView | system component, not bundled | Apache-2.0 / BSD (Chromium) | no |
| PowerFast starter hosts list (`browser/src/main/res/raw/pf_hosts_starter.txt`) | bundled fallback list | PowerFast's own compilation (host names only) | yes |
| AdAway default hosts (`https://adaway.org/hosts.txt`) | downloaded on the device by the ad-block updater, not bundled | CC BY 3.0 — attribution: "AdAway, adaway.org" shown in the ad-block screen and About | no |
| Steven Black base entries (`data/StevenBlack/hosts`) | downloaded on the device, not bundled | MIT (Steven Black) | no |

Not used: AdblockAndroid (LGPL, rejected in ADR-018), adblock-rust (R2), Steven Black *unified* lists (they include
non-commercial sources such as MVPS, CC BY-NC-SA; only the author's own MIT entries are a default source).

Gap: the build workspace had no internet, so the AdAway snapshot could not be bundled. When the lead has network
access, `res/raw/pf_hosts_starter.txt` can be replaced by an AdAway snapshot (keep the CC BY 3.0 attribution here
and in `notices_body`).
