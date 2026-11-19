# AGENTS.md — how any AI model (Codex, Claude, Gemini…) continues PowerFast Downloader

You are continuing work that a Claude lead and its sub-teams were doing. Read this file first, then `HANDOFF_FOR_NEXT_MODEL.md` (full history and state) on branch `project-docs`.

## The sponsor (owner)
- Speaks Arabic and English. Wants reports in both. Often asks "what are the remaining?" — answer with a short list.
- Standing instructions: "Do what you recommend" (decide yourself and record the decision); work in parallel; **push everything to GitHub immediately** (usage limits can stop any model at any time); the sponsor does **no device tests** — use the emulator workflow (D-103).
- Hard rules: no DRM circumvention, no access-control bypass, no key extraction (07_FEASIBILITY/Circumvention_Exclusions.md is binding); never execute downloaded files; never log cookies/tokens; APK distribution outside the Play Store; no payments.

## Repository map (private: alslymyslym8-cell/powerfast-downloader)
| Branch | What |
|---|---|
| `main` | Released code: :core (pure JVM engine: segmented download, 2-slot CRC journal, checkpoint 2 s or 16 MiB, If-Range, SOCKS5 fail-closed), :app, :spikes (device tests). CI `.github/workflows/ci.yml` publishes test APKs to pre-release `r0-test-latest`. |
| `project-docs` | All non-code records: `project/BEYOND_ADM/` (governance, Decision_Log D-073…, research phases, feature DB 2,970 rows, requirements, architecture + ADRs, test plans, device results), `project/AUTONOMOUS_PLAN.md` (work log), `design/artboards` (132 approved screen designs), `r1a/` (R1a/R1b scope CSVs), `workspace/` (feature-database pipeline: `workspace/work/merge.py` → `workspace/out/baseline_master.csv`; `build_xlsx.py`, `recalc.py`, `fill_tokens.py`; backup scripts in `workspace/pkgtools`). |
| `signing-key` | Release keystore + passwords (D-102). **Never merge, never make the repo public.** |
| `powercut-emulator` | `device-tests.yml`: runs all spikes on API 30/34/35 emulators on every push; results go to branch `device-results`. |
| `r1a` | R1a base: contract module `:model` (`DownloadsApi`). |
| `r1a-engine` | `:downloads` service (Room, foreground service, queue, notifications) — in progress. |
| `r1a-ui` | Compose screens (green). Swap point: `PowerFastApp.onCreate` → `AppGraph.api = com.powerfast.downloads.Downloads.api(this)` and add `implementation(project(":downloads"))`. |
| `r1a-discovery` | `:discovery` Universal Resource Discovery Engine (D-105) — in progress. |
| `r1b`, `r1b-torrent`, `r1b-browser`, `r1b-streams` | R1b modules (D-104) — in progress. |

## Plan (Development_Roadmap.md)
R0 foundations (closing: analyse `device-results`) → R1a download core (343 rows) → R1b torrent/browser/streams (100 rows) → R2a/R2b Android parity → R3 desktop parity → R4 plug-ins/universal sources → R5 innovations. The Universal Acquisition Master Directive (D-105, `00_GOVERNANCE/Directives/`) is placed across these releases; its registries/gap analysis live in `03_TECHNICAL_RESEARCH/Universal_Acquisition/MASTER/`.

## How to work
1. `git fetch --all`; check every `r1*` branch's latest CI run; continue the unfinished one.
2. Merge order: `r1a-engine` + `r1a-ui` + `r1a-discovery` → `r1a` → `main`; then `r1b-*` → `r1b` → `main`. CI must be green before merging.
3. Record every decision as the next `D-1xx` row in `project/BEYOND_ADM/00_GOVERNANCE/Decision_Log.md` and a line in `project/AUTONOMOUS_PLAN.md` (branch `project-docs`), then push.
4. Never claim a feature works without a passing test (Directive §22 statuses).
5. Commit and push after every meaningful step.
