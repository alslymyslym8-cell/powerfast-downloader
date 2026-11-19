# Device tests run

> **Evidence: emulator, class D — not a real device; power cut = host kill of the emulator process, host page cache may retain writes the guest did not flush**

- Run: https://github.com/alslymyslym8-cell/powerfast-downloader/actions/runs/44463496358
- Commit: 03469428d91d50cec69db3acd9b198cbe7a0b76f
- Inputs: `{}`
- API levels with results: 30, 34, 35

| API | Spike | Run status | Verdict |
|---|---|---|---|
| 30 | S1 | DONE | PASS (emulator): SAF >= 70 % of direct at 8/16/32 writers |
| 30 | S19 | ERROR | RECORDED (behaviour matrix; FAT32 from the emulator SD image, no exFAT medium) |
| 30 | S2A | time=DONE,time-or-bytes=DONE | PASS (emulator), both triggers, 0 byte differences — time-only 2000 ms: 300 kills, 12 verified, lost p95 57425920 B, ckpt cost max 0.0326; time-or-bytes 2000 ms or 16 MiB: 300 kills, 19 verified, lost p95 14761984 B, ckpt cost max 0.0532 |
| 30 | S2B | ERROR | INCOMPLETE: 50 power cuts (need 50), 0 downloads verified, 0 mismatches |
| 30 | S8 | DONE | FAIL or incomplete: see rows; swipe simulated by input/am stack, see s8_trials.csv |
| 30 | S6 | N/A | N/A: user-initiated data transfer jobs need Android 14 (API 34) |
| 30 | S7 | DONE | N/A for the timeout part (6-hour dataSync limit exists from Android 15); Doze part: yes (5 of 5 Doze minutes moved bytes) |
| 30 | S9 | DONE | PARTIAL: 6 screenshots for visual review (no automatic clipping check; the 30 sample screens and the candidate font are not in R0) |
| 30 | S15 | DONE | PASS (emulator): one-tap update — the installer dialog appeared and was accepted with adb input |
| 30 | S17 | N/A | N/A on this matrix: needs an Android 17 (API 37) image and the browser, torrent and FFmpeg components, none of which exist in R0 |
| 30 | S16 | DONE | NOT PROVEN: pcap shows 0 TLS flows / 0 SYNs to proof.ovh.net, app counted 24; per-segment mode 8 connects for N=4; server protocol h2 |
| 34 | S1 | DONE | NOT EVALUABLE: SAF folder could not be granted through the picker with adb input (needs a person) |
| 34 | S19 | ERROR | RECORDED (behaviour matrix; FAT32 from the emulator SD image, no exFAT medium) |
| 34 | S2A | time=DONE,time-or-bytes=DONE | PASS (emulator), both triggers, 0 byte differences — time-only 2000 ms: 300 kills, 10 verified, lost p95 58064896 B, ckpt cost max 0.0876; time-or-bytes 2000 ms or 16 MiB: 300 kills, 18 verified, lost p95 15425536 B, ckpt cost max 0.1182 |
| 34 | S2B | ERROR | INCOMPLETE: 50 power cuts (need 50), 0 downloads verified, 0 mismatches |
| 34 | S8 | DONE | FAIL or incomplete: see rows; swipe simulated by input/am stack, see s8_trials.csv |
| 34 | S6 | DONE | target reached screen-off in Doze; job restored after reboot without opening the app: yes (0.1s) |
| 34 | S7 | DONE | N/A for the timeout part (6-hour dataSync limit exists from Android 15); Doze part: yes (5 of 5 Doze minutes moved bytes) |
| 34 | S9 | DONE | PARTIAL: 6 screenshots for visual review (no automatic clipping check; the 30 sample screens and the candidate font are not in R0) |
| 34 | S15 | DONE | FAIL: versionCode still 1 after 180 s |
| 34 | S17 | N/A | N/A on this matrix: needs an Android 17 (API 37) image and the browser, torrent and FFmpeg components, none of which exist in R0 |
| 34 | S16 | DONE | NOT PROVEN: pcap shows 0 TLS flows / 0 SYNs to proof.ovh.net, app counted 24; per-segment mode 8 connects for N=4; server protocol h2 |
| 35 | S1 | DONE | NOT EVALUABLE: SAF folder could not be granted through the picker with adb input (needs a person) |
| 35 | S19 | ERROR | RECORDED (behaviour matrix; FAT32 from the emulator SD image, no exFAT medium) |
| 35 | S2A | time=DONE,time-or-bytes=DONE | PASS (emulator), both triggers, 0 byte differences — time-only 2000 ms: 300 kills, 11 verified, lost p95 55558144 B, ckpt cost max 0.0493; time-or-bytes 2000 ms or 16 MiB: 300 kills, 18 verified, lost p95 14155776 B, ckpt cost max 0.0729 |
| 35 | S2B | ERROR | INCOMPLETE: 50 power cuts (need 50), 0 downloads verified, 0 mismatches |
| 35 | S8 | DONE | FAIL or incomplete: see rows; swipe simulated by input/am stack, see s8_trials.csv |
| 35 | S6 | DONE | target reached screen-off in Doze; job restored after reboot without opening the app: yes (0.2s) |
| 35 | S7 | DONE | PASS: 20 timeouts, no crash |
| 35 | S9 | DONE | PARTIAL: 6 screenshots for visual review (no automatic clipping check; the 30 sample screens and the candidate font are not in R0) |
| 35 | S15 | DONE | FAIL: versionCode still 1 after 180 s |
| 35 | S17 | N/A | N/A on this matrix: needs an Android 17 (API 37) image and the browser, torrent and FFmpeg components, none of which exist in R0 |
| 35 | S16 | DONE | NOT PROVEN: pcap shows 0 TLS flows / 0 SYNs to proof.ovh.net, app counted 24; per-segment mode 8 connects for N=4; server protocol h2 |
