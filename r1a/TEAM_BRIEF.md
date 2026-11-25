# Release-team brief (D-110) — read fully before working

You are one of several release teams building PowerFast Downloader (Android, Kotlin, Compose) in parallel. The sponsor authorised the lead to proceed without asking. Read AGENTS.md in the repo root first.

## Your lane
- Work ONLY in your own git worktree and branch (given in your prompt). Never touch other worktrees. Never push main. Push your branch after EVERY meaningful step (usage limits can stop you at any moment; unpushed work is lost).
- Other teams edit the same repo in other branches. To keep merges easy: put your features in NEW modules or NEW files/packages wherever possible; keep edits to shared files (settings.gradle.kts, gradle/libs.versions.toml, .github/workflows/ci.yml, app/build.gradle.kts, AndroidManifest.xml, strings.xml, AppRoot/navigation, Settings screen, :model contract) minimal, additive and at the END of the file/section. Contract (:model) changes must be additive with defaults. Put your strings in a separate resource file named strings_<team>.xml in values/ (Arabic default), values-ar/, values-en/ (escape apostrophes as \').
- Before finishing, `git merge main` (local branch) into your branch and make CI green again.

## Building
- Gradle cannot run locally (no Maven access). CI on push is the authority. REST only (GraphQL blocked): `gh api "repos/alslymyslym8-cell/powerfast-downloader/actions/runs?branch=<your-branch>"`, `.../actions/runs/<id>/jobs`, `.../actions/jobs/<id>/logs`. Iterate to green. Keep the existing CI checks (16 KB alignment, licence scan, Room schema check) passing; add your modules to them.

## Method (Directive §25)
1. Coverage audit FIRST: for every row of your scope CSV, read the code on main and classify DONE / PARTIAL / NOT DONE with file evidence → docs/coverage/<TEAM>_COVERAGE.csv + .md; commit and push.
2. Build NOT DONE and PARTIAL rows in priority order (P0 → P3), in small green increments. Follow the approved artboards (/home/claude/design/project/*.dc.html), requirements (/home/claude/project/BEYOND_ADM/08_PRODUCT_REQUIREMENTS/Functional_Requirements.md), architecture + ADRs (/home/claude/project/BEYOND_ADM/09_SYSTEM_ARCHITECTURE), and the sponsor directive (/home/claude/project/BEYOND_ADM/00_GOVERNANCE/Directives/).
3. Tests for every pure-logic piece (JVM; Robolectric allowed). Update the coverage file as rows move to DONE.
4. Rows marked Held / Not scheduled / legal review / excluded: do NOT build; list them as such.

## Rules
- No DRM circumvention, no access-control bypass, no key extraction (07_FEASIBILITY/Circumvention_Exclusions.md is binding). Never auto-execute downloaded files. Never log cookies, tokens or passwords. TLS validation never disabled. Proxy fail-closed (ADR-019).
- Permissive licences only (LGPL only as a separately distributed dynamic module, never bundled without the lead). Record new dependencies in docs/DEPENDENCIES.md.
- D-107: never call anything «Fully Supported» without an emulator/device test; JVM-tested = «Partially Supported».
- No keys/passwords in commits. Commit messages end with exactly:
Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>
Claude-Session: https://claude.ai/code/session_01FQPWVf8YFVPT75gpbPjWyB
- Arabic + English UI, RTL-safe, TalkBack labels, 48 dp targets.

## Report (when green, or when you stop)
Coverage counts before/after (DONE/PARTIAL/NOT DONE/held), what was built, modules/files, tests, new dependencies, CI run URL, remaining rows, wiring the lead must do.

## Update 2026-11-25 05:50 — CI artifact quota
If CI fails only on `upload-artifact` ("Artifact storage quota has been hit"): `git merge main` — main's ci.yml now keeps artifacts 2 days and does not fail the build on upload errors. Do not otherwise edit the upload steps.

## Update 2026-11-25 06:05 — model and attribution
The sponsor asked that all work run on Claude Opus 5.5. Commit messages now end with:
Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>
Claude-Session: https://claude.ai/code/session_01FQPWVf8YFVPT75gpbPjWyB

## Update 2026-11-25 06:20 — GitHub Actions blocked (billing)
Since ~03:12Z GitHub starts no jobs: "recent account payments have failed or your spending limit needs to be increased". Only the sponsor can fix it. Until then: keep coding and committing/pushing small, careful steps; do NOT loop waiting on CI. Self-check what you can locally (python, the Kotlin compiler inside ~/.gradle with stubs for pure-JVM code, as earlier agents did). Mark your report "CI not run (billing block)". When CI returns, the lead re-runs every branch.
