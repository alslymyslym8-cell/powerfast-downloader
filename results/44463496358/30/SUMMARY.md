# Device tests — API 30 (emulator)

> **Evidence: emulator, class D — not a real device; power cut = host kill of the emulator process, host page cache may retain writes the guest did not flush**

| Spike | Run status | Verdict |
|---|---|---|
| S1 | DONE | PASS (emulator): SAF >= 70 % of direct at 8/16/32 writers |
| S19 | ERROR | RECORDED (behaviour matrix; FAT32 from the emulator SD image, no exFAT medium) |
| S2A | time=DONE,time-or-bytes=DONE | PASS (emulator), both triggers, 0 byte differences — time-only 2000 ms: 300 kills, 12 verified, lost p95 57425920 B, ckpt cost max 0.0326; time-or-bytes 2000 ms or 16 MiB: 300 kills, 19 verified, lost p95 14761984 B, ckpt cost max 0.0532 |
| S2B | ERROR | INCOMPLETE: 50 power cuts (need 50), 0 downloads verified, 0 mismatches |
| S8 | DONE | FAIL or incomplete: see rows; swipe simulated by input/am stack, see s8_trials.csv |
| S6 | N/A | N/A: user-initiated data transfer jobs need Android 14 (API 34) |
| S7 | DONE | N/A for the timeout part (6-hour dataSync limit exists from Android 15); Doze part: yes (5 of 5 Doze minutes moved bytes) |
| S9 | DONE | PARTIAL: 6 screenshots for visual review (no automatic clipping check; the 30 sample screens and the candidate font are not in R0) |
| S15 | DONE | PASS (emulator): one-tap update — the installer dialog appeared and was accepted with adb input |
| S17 | N/A | N/A on this matrix: needs an Android 17 (API 37) image and the browser, torrent and FFmpeg components, none of which exist in R0 |
| S16 | DONE | NOT PROVEN: pcap shows 0 TLS flows / 0 SYNs to proof.ovh.net, app counted 24; per-segment mode 8 connects for N=4; server protocol h2 |
