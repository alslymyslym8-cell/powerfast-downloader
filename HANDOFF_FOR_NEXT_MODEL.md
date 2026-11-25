# HANDOFF FOR THE NEXT MODEL — PowerFast Downloader (Project BEYOND ADM)

Written 2026-11-19 ~03:05 Asia/Aden by the lead (Claude) at the sponsor's request: "Send me everything in one zip as backup … if I want to continue in another model … not forget or miss or skip anything."
Read this file first, then `BEYOND_ADM_FULL/AUTONOMOUS_PLAN.md` (minute-by-minute log of everything done) and `BEYOND_ADM/00_GOVERNANCE/Decision_Log.md` (every decision, D-001…D-096).

---

## 1. What the sponsor (user) wants — in his own words and rules

- Build an Android download manager "better 1000 times than ADM", containing every feature of ADM (Android and desktop) and of every other download app/program "from the smallest to the biggest", plus innovations found in no app.
- Work as a senior with a **Board of Directors** and many specialist **teams**; each team analyses an app and reports to a **strict Board**; a baseline team consolidates all market features as the minimum; an innovation team proposes new features; a complete build plan from all angles.
- **"لا تجعلهم يبدئو بال coding حتى الانتهاء من كل شيئ"** — no coding until everything is finished. This held until Phase 11 approval (D-095). Coding is now allowed for **R0 only**.
- Reports in **Arabic and English**. Distribution: **APK outside the store** (D-012); **skip Google developer registration** for now (D-077).
- **Skip the security and payment** — payment out of scope; security limited to the six essential items of Research_Standards §24 (credential storage, safe connections, authentication compatibility, basic data protection, file integrity, safe archive extraction). Everything else in §25 is DEFERRED.
- Circumvention of access controls / DRM / anti-bot is **never** a feature (sponsor requirements §3, §7; D-082, D-084, D-085, D-091).
- Standing working style: "Do what you and your team recommend" (D-076); "don't stop and wait for me"; "work in parallel"; he asks "What are the remaining?" often — answer with a short list of what's running and what's next.
- He writes short messages, sometimes with typos; confirm spellings of permanent things (name, package).

## 2. Current state (2026-11-19 03:00)

- **Phases 0–11 done.** Phase 11 package `14_FINAL_BOARD_APPROVAL/Phase11_Board_Package.md`; decision sheet `Sponsor_Decision_Sheet_FINAL.md` filled with the recommended answers on the sponsor's instruction (D-095).
- **Sponsor decisions:** D-073 (Phase 0 approved, Phase 1 authorised), D-076 (delegation: do what the team recommends), D-077 (skip Google registration), D-078 (approve overnight choices), D-094 (name **PowerFast Downloader**, package **com.powerfast.downloader**), D-095 (Phase 11 APPROVED WITH CONDITIONS — R0 only; all Board rulings D-079…D-093 confirmed; SD-12 narrowed to Tier 1; ByeDPI OUT; counsel during R0; phone tests will be done), D-096 (test devices: Samsung Galaxy Tab S7+, S23 Ultra, S24 Ultra), D-097 (testing on Xiaomi, Oppo, Huawei and other non-Samsung brands SKIPPED — do not seek devices or testers for them).
- **Board rulings under delegation:** D-079…D-093 (evidence classes, inadmissible cracked APK, circumvention exclusions, discovery closure, Tier 1 list, dossier rules, verbatim-read rule D-090, safety fixes D-093). Read them in the Decision_Log.
- **Key numbers:** master 2,845 features (classes A 279 / C 255 / D 1,289 / E 107 / F 915); T0 467 (13 recorded exceptions); draft baseline 1,271; prioritised 2,690 (P0 438, P1 1,447, P2 610, P3 98, P4 97); releases R1a 343, R1b 100, R2 669 (R2a 439/R2b 230), R3 537, R4 173, R5 25, R5+ 63; held pending genuine-1DM evidence 665; legal review 18; FRs 383 active; NFRs 80; tests 1,151 (798 active); apps 630; technologies 144; discovery records 661; Tier 1 = 20 products (all with dossiers; 5 documentation-only); counsel questions 34; screens 132 artboards (coverage R1a 98%, R1b 97%, all 99%, 0 missing).
- **Reviews:** final independent reviews IR-07 (`Final_Independent_Review_2.md`), IR-08 (`_3.md`), IR-09 fill check (`Package_Fill_Check.md`). After IR-09 the lead corrected a few package lines himself — not re-read by an independent reviewer (optional task).

## 3. Open items

**Sponsor only:** SD-08 (Windows PC for IDM screenshots? unanswered); create an empty private GitHub repository **powerfast-downloader** under account `alslymyslym8-cell` and say "done" (needed for builds, see §5); run phone tests (`PROJECT_CONTROL/DEVICE_TESTS/Sponsor_Phone_Test_Guide.md`, ~6–10 h) with the genuine 1DM from Google Play; engage counsel with `07_FEASIBILITY/Counsel_Brief.md`; Arabic display name of the app (optional).
**Tracked gaps:** full FDM desktop audit; genuine 1DM evidence (DT-002); IDM trial-install decision; Tier 2 dossiers (Wave 1 re-run); Chinese stores NOT INVESTIGATED; non-Samsung OEM background behaviour SKIPPED by sponsor (D-097); D-093 F-7 (UA-1 auth matrix, Digest licence — before R2), F-9/F-11 partly; SOURCE_REGISTRY / evidence manifest / traceability matrix not populated (IR7-04 c); some screen controls sit in generic sections below each screen — refine before coding each screen.
**Next step:** R0 (Development_Roadmap §4.1): key custody (generate release key once, back up in two places, test recovery), device spikes S1, S2-device, S6, S7, S8, S15, S16-device/OkHttp OT-1…OT-6, S18, S19, licence scan, velocity pilot, engineering base. R1a needs a new approval at R0 exit.

## 4. Where everything is (zip layout)

| Folder in zip | Content |
|---|---|
| `BEYOND_ADM/` | The governed project: 00_GOVERNANCE (Research_Standards, Decision_Log) … 14_FINAL_BOARD_APPROVAL, IMPORT_PRE_PHASE1, PROJECT_CONTROL (status, registries, device tests, batch reports). 11_UI_UX/Screen_Designs holds the 132 screen files |
| `SPIKES/` | JVM/server spike results (S2, S16, X2–X6), device spike requests |
| `AUTONOMOUS_PLAN.md`, `FAST_TRACK_BRIEF.md`, `MORNING_SUMMARY.md` | Lead's log, the shared brief given to every agent, overnight summary |
| `feature_list/` | `baseline_master.csv` (the master, built by merge.py) and `download-manager-features.xlsx` |
| `research_workspace/` | Original team reports (team1…team8), Board reviews, baseline CSVs, APK readings and merge maps (`*_merge_map.csv`, reviews), innovations, requirements trace, build_plan.md |
| `build_scripts/` = `/home/claude/work` | merge.py (+ master_overrides.csv, accepted_staging_rows.csv), build_xlsx.py, and every correction round's scripts and backups (d084, d088, d091, d093, ir701, p34, p8fix, sync …) |
| `pkgtools/` | fill_tokens.py (fills the Phase 11 package numbers), make_zip.sh |
| `screen_designs/` + `design_tools/` | The design canvas files (canvas.json + 132 .dc.html) and layout.py; plus the design forks' generator scripts |
| `apk_extractions/` | Text extractions of the ADM, 1DM+ (repackaged), FDM, Turbo, Flud, tTorrent APKs (manifest, strings, prefs, QML). Includes the extracted binaries (.dex, .so) as well, at the sponsor's request |
| `apk_tools/` | androguard dump script |
| `powerfast_R0_code/` | R0 code (Gradle project: :core, :app, :spikes, CI) — **in progress at zip time**; see its README and docs/R0_PLAN.md |
| `uploads_non_apk/` | The sponsor's uploaded documents (requirements, Phase 0 report, author decisions, verification report, earlier handoff zip) |
| `incoming/` | The other conversation's original BEYOND_ADM zip and reports, unchanged |
| `scratch_and_agent_work/` | Every other working folder agents used (audit, review, verifier, scratch dirs), for traceability |
| `scratch_and_agent_work/tmp_agent_work/` | Every agent's temporary scripts and outputs from /tmp (review scripts IR-04…IR-09, fixes, checks), files under 3 MB, no binaries |
| `uploads_apks/` | The sponsor's 6 uploaded APK files, included at his request (03:24): ADM 14.0.38, FDM (armv8), Turbo DM 8.05, tTorrent Lite, Flud, and the third-party repackaged "Premium" 1DM 20.0. The 1DM file is a cracked copy: inadmissible as evidence (D-082), never install or redistribute it; use the genuine 1DM from Google Play (DT-002) |
| `CLONES_LIST.csv` | Read-only third-party git clones used as evidence (repo URL + exact commit). The copies themselves are in the second zip BEYOND_ADM_SOURCE_COPIES_2026-11-19.zip |

Source-code copies (clones, /tmp/src, /tmp/ir05_src) are in the SECOND zip, BEYOND_ADM_SOURCE_COPIES_2026-11-19.zip, without their .git folders (URL + commit listed). Not included: /tmp/dl (generated download test data), the Python venv, spike_work data blobs (1.4 GB of generated test files; results are in SPIKES/), older zips (pkg, pkg2, pkg3 — earlier subsets of this same material). The chat conversation itself is not a file; its content is reflected in AUTONOMOUS_PLAN.md, the Decision_Log and this handoff.

## 5. How to rebuild / continue

- **Master feature list:** `cd build_scripts && python3 merge.py && python3 build_xlsx.py` (paths inside point to /home/claude/...; adjust). merge.py reads the research maps, `accepted_staging_rows.csv` and `master_overrides.csv` (Board rulings applied as overrides). Output SHA at zip time: ba17d035… (see `BEYOND_ADM/04_MASTER_FEATURE_DATABASE/Registry_Source_Manifest.csv`).
- **Package numbers:** `python3 -I pkgtools/fill_tokens.py --dry|--apply --final-review <review file>`.
- **Screen designs** are a Claude "Design" artifact: https://claude.ai/artifact/PV7MyGDT9ucpmWfv4Xon4y (owner: sponsor). Layout: `design_tools/layout.py` builds canvas.json from the .dc.html files.
- **Builds:** the Claude workspace cannot reach Maven Central, Google Maven or the Gradle server (proxy policy 403). Plan: push `powerfast_R0_code` to the sponsor's private GitHub repo and let GitHub Actions build (`.github/workflows/ci.yml`); the sponsor downloads the APK artifacts onto his Samsung devices. Release signing reads repository secrets; never commit a key.
- **Governance rules to keep:** every deliverable reviewed by a fresh independent reviewer who did not write it (§15); evidence classes per D-079/D-090 (class A/C only with a verbatim read); Arabic first; no circumvention; payment out; security only §24; record every decision in the Decision_Log with an ID; the sponsor can overrule any Board ruling.

## 6. People/roles used

Board (BD-01 … BD-06 Chief Architect), PM-1, PR (product requirements), AR (architecture), RD (roadmap), CB (consolidation), CQO/QC, Verifiers (VR-B2, VR-C2, VR-D1), independent reviewers IR-01…IR-09, Red Team, Team P (legal), Team H/M (UI/UX), discovery teams (1X, 1Y, 1Z), audit teams A/B/C, design forks. All were Claude sub-agents.


## 7. Secrets

No password, signing key, keystore or access token has been created or stored anywhere in this project (the release key is generated only in R0 key custody, and must never be put in a zip or a repository). Scans of both zips (2026-11-19 03:27) found no secret of this project. They found only public or test files that belong to other projects: FDM's public key `apk_extractions/fdm/extracted/qrc/qrc0/key.pub.pem` (a public key read from the FDM APK), and test certificates/keys published inside the yt-dlp and Motrix repositories' test folders (in the source-copies zip). None is a password or key of ours.

## Update 2026-11-19 07:30 (Aden) — state for a new model
- Decisions D-101…D-104: R1a started (D-101), signing key on private branch `signing-key` (D-102), sponsor does NO device tests — emulator results are the evidence (D-103), R1b started (D-104). Sponsor: "do what you recommend", full push permission, push everything to GitHub immediately.
- GitHub (private) alslymyslym8-cell/powerfast-downloader branches: main (R0 + S2/S7 fixes, CI green 73a3bad), project-docs (all records; sync with /home/claude/pkgtools/sync_docs.sh), signing-key (never merge), powercut-emulator (emulator device-tests workflow; runs on push; results to branch device-results), r1a (contract :model), r1a-engine (:downloads service, in progress), r1a-ui (screens, green; swap FakeDownloadsApi → Downloads.api in PowerFastApp.onCreate), r1b (base), r1b-torrent, r1b-browser, r1b-streams (in progress).
- Next: when r1a-engine is green, merge r1a-engine + r1a-ui into r1a, swap the API, add :downloads dependency, CI, merge to main, send APK. Analyse device-results, close R0. Then integrate R1b modules. Then R1a increments 2–3.
- Device results so far: PROJECT_CONTROL/DEVICE_TESTS/results (S1, S2 Mode A, S7 analyses).

## Update 2026-11-19 08:20 (Aden)
- main = R1a increment 1 (engine + UI, real API), CI green 44462646973, APK published (release r0-test-latest) and sent to sponsor (0.1.0-r1a.1).
- Done, green, not yet merged: r1b-torrent (44460843661), r1b-streams (44461465980), r1b-browser (44462917778).
- In progress: branch `integrate` (merging torrent+streams+browser into the app → 0.2.0-r1b.1), branch `r1a-inc2` (UIDT, exact alarms, captive portal wait, mirrors, link refresh, low-space pause, proxy manager, import/export, diagnostics, DB recovery), `r1a-discovery` (:discovery engine, D-105), registries/gap analysis in project-docs 03_TECHNICAL_RESEARCH/Universal_Acquisition/MASTER/.
- Emulator tests (branch powercut-emulator): run 1 failed libpulse0 (fixed), run 2 failed AVD path (fixed, rerunning). Results → branch device-results.
- Next: merge integrate → main, send APK; merge r1a-inc2; merge discovery and wire probe; analyse device results, close R0; R1a increment 3; R1a exit review.
- Open counsel point: plain AES-128 HLS (streams allows by policy flag, browser refuses) — align once counsel answers; default to refusing in the browser and allowing in streams is inconsistent → lead to decide (recommend: refuse both until counsel, D-106 pending).

## Update 2026-11-25 06:05
- Sponsor: all work on Claude Opus 5.5 (new agents spawned with model opus). Check all teams and the emulator run every 15 minutes. Sponsor asleep; full permissions (D-111).
- main now has: R1a inc 1–2, R1b torrent/streams/browser, :discovery + discovery-fix, :updater (wired; needs a public update URL from the sponsor).
- Running teams: R1a A (r1a-inc3, C1), R1a B (r1a-team-b, A*/B*/IN), R1a C (r1a-team-c, C2–C9), R1b (team-r1b-complete), protocols (feat-protocols), media (feat-media), R2a, R2b, R3, R4, R5 (team-*), emulator harness + real-app smoke (powercut-emulator). Brief: /home/claude/r1a/TEAM_BRIEF.md (copy on project-docs r1a/).
- CI: artifact storage quota hit → APKs published from the build job; device tests hand over via the Actions cache.

## Rule (sponsor, 2026-11-25 06:08): limit fallback
If any agent stops because the Fable 5.2 (or any) model limit is reached, do NOT redo or reset its branch. Start a NEW agent with model `opus` (Opus 5.5) on the SAME worktree/branch, telling it to read `git log`, its coverage file and docs/ first and continue from the last pushed commit. Never delete a branch or force-push.

## Update 2026-11-25 06:45 (Aden)
- GitHub Actions blocked by billing since 03:12Z (D-115) — sponsor must fix Settings → Billing. Nothing compiled since.
- `integrate-r1` (head f0f7b12, versionName 0.9.0-rc1) = everything for release 1.0: main + team-r1b-complete + r1a-team-c + 6 audits (android, modules, ui, security, engine, static) + bug-discovery + bug-browser + bug-streams + feat-media modules + e2e-media workflow. Conflict log and first-compile risks: docs/INTEGRATION_R1.md on that branch.
- When CI returns: run CI on integrate-r1, fix compile errors, push e2e-media/integrate-r1 to run tools/e2e-media (browser A1–A3, identification B1–B8, streams C1–C3), then fast-forward main, send APK, run device-tests (powercut-emulator) and static-analysis.yml.
- Post-1.0 branches (not merged): team-r2a, team-r2b, team-r3 (still running), team-r4, team-r5, r1a-inc3-engine-extras (parked).
