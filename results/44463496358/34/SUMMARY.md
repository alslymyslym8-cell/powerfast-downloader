# Device tests — API 34 (emulator)

> **Evidence: emulator, class D — not a real device; power cut = host kill of the emulator process, host page cache may retain writes the guest did not flush**

| Spike | Run status | Verdict |
|---|---|---|
| S1 | DONE | NOT EVALUABLE: SAF folder could not be granted through the picker with adb input (needs a person) |
| S19 | ERROR | RECORDED (behaviour matrix; FAT32 from the emulator SD image, no exFAT medium) |
| S2A | time=DONE,time-or-bytes=DONE | PASS (emulator), both triggers, 0 byte differences — time-only 2000 ms: 300 kills, 10 verified, lost p95 58064896 B, ckpt cost max 0.0876; time-or-bytes 2000 ms or 16 MiB: 300 kills, 18 verified, lost p95 15425536 B, ckpt cost max 0.1182 |
| S2B | ERROR | INCOMPLETE: 50 power cuts (need 50), 0 downloads verified, 0 mismatches |
| S8 | DONE | FAIL or incomplete: see rows; swipe simulated by input/am stack, see s8_trials.csv |
| S6 | DONE | target reached screen-off in Doze; job restored after reboot without opening the app: yes (0.1s) |
| S7 | DONE | N/A for the timeout part (6-hour dataSync limit exists from Android 15); Doze part: yes (5 of 5 Doze minutes moved bytes) |
| S9 | DONE | PARTIAL: 6 screenshots for visual review (no automatic clipping check; the 30 sample screens and the candidate font are not in R0) |
| S15 | DONE | FAIL: versionCode still 1 after 180 s |
| S17 | N/A | N/A on this matrix: needs an Android 17 (API 37) image and the browser, torrent and FFmpeg components, none of which exist in R0 |
| S16 | DONE | NOT PROVEN: pcap shows 0 TLS flows / 0 SYNs to proof.ovh.net, app counted 24; per-segment mode 8 connects for N=4; server protocol h2 |
