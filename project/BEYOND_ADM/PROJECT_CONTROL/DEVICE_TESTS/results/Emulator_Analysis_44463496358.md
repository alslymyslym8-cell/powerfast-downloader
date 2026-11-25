# Emulator device tests — run 44463496358 (API 30 / 34 / 35) — analysis and R0 exit evaluation

Evidence class D (emulator, not a real device; "power cut" = host kill of the emulator process). Raw results: branch `device-results`, `results/44463496358/`; verdict files copied to `emulator_44463496358/`. Analysed 2026-11-25.

## Results
| Spike | API 30 | API 34 | API 35 | Reading |
|---|---|---|---|---|
| S2 Mode A (process kill) | PASS | PASS | PASS | 600 kills per level (300 per trigger), every finished file SHA-identical, 0 byte differences. Lost bytes p95: time-only ≈ 55–58 MB; time-or-16 MiB ≈ 14–15 MB. **The 2 s-or-16 MiB trigger is confirmed (about 4× less re-download).** |
| S2 checkpoint cost (limit ≤ 5 % of run time) | 3.3 % / 5.3 % | 8.8 % / 11.8 % | 4.9 % / 7.3 % | (time-only / time-or-bytes, worst download). Over the limit on the emulator with the byte trigger. Emulator disk sync is not representative; must be re-measured on a phone. Open. |
| S2 Mode B (power cut) | INCOMPLETE | INCOMPLETE | INCOMPLETE | All 50 cuts were made and the app resumed each time, but the final uncut run and SHA check produced no result file (harness fault). **Not proven.** |
| S1 storage | PASS (SAF ≥ 70 % of direct) | not evaluable | not evaluable | On 34/35 the folder picker could not be driven by adb. |
| S6 background job (Android 14+) | n/a | PASS | PASS | Download continued screen-off in Doze; job restored after reboot without opening the app. |
| S7 foreground service | Doze PASS | Doze PASS | PASS: 20 timeouts, no crash | Android 15 time-limit handling works. |
| S8 swipe / force-stop / kill | incomplete | incomplete | incomplete | Swipe trial recorded no method and no heartbeat (harness); rebuild after force-stop 1.28 s (target ≤ 1 s). Not proven. |
| S15 self-update | PASS (one tap) | FAIL | FAIL | On 34/35 the system dialog needed a tap the harness did not deliver; version stayed 1. Not proven on 14/15. |
| S16 connections / proxy | not proven | not proven | not proven | Test server answered HTTP 429 (rate limit) to the CI address; packet capture saw no flow to the target. |
| S19 SD card | error | error | error | SD volume mounted (FAT32) but the test wrote no rows. |
| S9 Arabic screens | 6 screenshots | 6 | 6 | Visual review only. |
| S17 | n/a | n/a | n/a | Needs Android 17 image. |

Tab S7+ (real device, Android 13) earlier: S1 measured, S2 Mode A 200 kills 0 differences, S7 inconclusive (network).

## R0 exit evaluation (lead, under D-103 / sponsor delegation)
- Proven: data integrity under process kill on 3 Android versions + 1 real device; checkpoint trigger choice; background continuation (UIDT on 14/15, FGS in Doze on 11/14/15); Android 15 timeout handling; storage approach on API 30 and the Tab S7+.
- Not proven (harness faults, not product failures observed): power-cut final verification, swipe-away recovery, self-update on Android 14/15, connection counting / proxy leak, SD card, SAF on 14/15.
- Open measurement: checkpoint cost > 5 % on the emulator with the byte trigger.
- Cannot be answered on emulators (residual risk): OEM background killing, real flash power loss, OEM storage speed.

**Verdict: R0 exit PASSED WITH CONDITIONS.** The conditions move to the R1a exit: (C1) fix the harness and re-run S2B, S8, S15, S16, S19, S1-SAF; (C2) checkpoint cost on a real phone or tune the byte threshold; (C3) run the real app (0.3.0+) on the emulators — it has never been run.
