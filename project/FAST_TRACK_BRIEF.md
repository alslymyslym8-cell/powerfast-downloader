# Shared brief — Download-module fast track, Phases 2–10 (overnight, 2026-11-18)

Every agent working tonight reads this first.

## Situation
- Project BEYOND ADM lives at `/home/claude/project/BEYOND_ADM/`. Its rules: `00_GOVERNANCE/Research_Standards.md` (read §1–4, §7–13, §17, §24–27 at least), deliverable names and owners: `00_GOVERNANCE/Deliverables_Map.md`, templates in the folders (e.g. `02_INDIVIDUAL_AUDITS/_Dossier_Template.md`).
- The sponsor approved Phase 0 and authorised Phase 1 at 09:16 (D-073). At 09:26 he asked that all phases up to 10 be finished by about 13:20 while he sleeps. Decision D-075 (taken overnight, for his review): run Phases 2–10 now as a **fast track for the download module only** (Wave 1: download managers, engines, media/stream acquisition, torrent/P2P, browser capture, cloud/remote download). The wider platform (file management, documents, AI, …) stays for later waves. Phases 5 onward will be re-run on the full baseline when the other waves are done.
- Scope exclusions: dedicated security research is DEFERRED (only the six essential safety considerations of §24 are covered); payment and business models are OUT OF CURRENT SCOPE. No coding of any kind until Phase 11 approval.
- Gates: the simulated Board may mark a gate "APPROVED WITH CONDITIONS (provisional, sponsor approval pending)". Never write that the sponsor approved anything.

## Update — 17:50 (read this)
- Sponsor decisions since the brief was written: D-076 (follow team recommendations: licence strategy b, WebView, Android-first JVM core, minSdk 26 / targetSdk 36), D-077 (do NOT register as a Google developer; record the consequences), D-078 (rerun the stopped teams; D-075 fast track and overnight decisions OD-1…OD-4, OD-6…OD-8 approved; OD-5 open).
- Since 10:00 these exist and are reviewed drafts (final check: approved with conditions): 08_PRODUCT_REQUIREMENTS/ (FR-001…FR-381, Feature_Prioritization.csv 2,847 rows), 09_SYSTEM_ARCHITECTURE/ (19 ADRs), 13_ROADMAP/, 12_TESTING/ (Test_Case_Inventory_staging.csv, 1,099 cases), PROJECT_CONTROL/Overnight_Open_Decisions.md, PROJECT_CONTROL/BATCH_REPORTS/ (three reviews), 14_FINAL_BOARD_APPROVAL/ (Board draft: rejected because Phases 1–7 were missing), SPIKES/SUMMARY.md (measured results).
- The master list was rebuilt at 10:39: /home/claude/out/baseline_master.csv now has 2,727 rows. The merge maps in /home/claude/research/ include the four-app review.
- Keep your work consistent with Phases 8–10 or record the disagreement explicitly with evidence; where your phase should change them, list the proposed change in your report rather than editing their files.

## Inputs (research done earlier today, before Phase 1 authorisation — pre-Phase-1 material, D-074)
- `/home/claude/out/baseline_master.csv` — 2,711 features (columns id, category, subcategory, feature_en, description_ar, description_en, found_in, tier T0–T4, android_feasibility, status confirmed/likely/unverified, notes, adm_evidence, origin). T0 = in ADM (the minimum), T1 other Android app, T2 desktop only, T3 specialised tools, T4 outside download managers.
- `/home/claude/research/` — team1…team8 reports (with source URLs), board_A/B/C reviews (spot-checks, corrections, verified licence table), APK readings (`*_apk*.md`, `*_apk_delta.csv`: ADM 14.0.38, 1DM+ 20.0 (third-party repackaged copy), FDM Android 6.36.0, Turbo DM 8.05, Flud 1.8.3.1, tTorrent Lite 1.8.3; static reading only, nothing executed), `innovations.csv` and `innovations_summary.md` (120 ideas), `requirements_trace.csv` / `requirements_report.md` (sponsor's acquisition requirements document `client_requirements.txt`), `build_plan.md` (architecture, tech choices, roadmap, spikes, quality, legal, distribution; the payment/security-stripped copy is `/home/claude/out/build_plan.md`).
- Being produced in parallel (may or may not exist when you start; use if present): `/home/claude/merge_pkg/BEYOND_ADM_IMPORT_PRE_PHASE1/` (import in project formats; `PROJECT_CONTROL/app_name_map.csv` gives app IDs), `BEYOND_ADM/01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv` (new discovery), `BEYOND_ADM/04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (per-row source verification for ADM, 1DM, IDM, FDM, JDownloader).
- Seed app IDs: AND-001 ADM, AND-002 1DM/1DM+, AND-003 Download Navi, AND-004 Download Accelerator Plus, AND-005 Turbo DM, AND-006 FDM Android, AND-007 Loader Droid, DSK-001 IDM, DSK-002 JDownloader 2, DSK-003 FDM desktop, DSK-004 XDM, DSK-005 Motrix, DSK-006 Persepolis, DSK-007 uGet, DSK-008 aria2, DSK-009 EagleGet.

## Rules for every deliverable
1. Evidence or nothing: every factual claim cites a source (report file and section, URL, or APK resource). Unknown → UNKNOWN; not looked at → NOT INVESTIGATED. Never invent versions, numbers, benchmarks or test results. "Confirmed" in our files means read, never tested.
2. Write to the exact file path the Deliverables Map gives. Do not overwrite another agent's file. Do not edit the live registries (`PROJECT_CONTROL/*_REGISTRY.csv`); write `_staging` files if you need registry rows.
3. Each document starts with a short header: phase, owner role (from the Deliverables Map), date 2026-11-18, status "DRAFT — fast track D-075, not yet reviewed", inputs used, and limits.
4. Keep documents decisive and readable: short sentences, tables for items with attributes. English with key terms; an Arabic summary paragraph at the top (the sponsor is Arabic-speaking).
5. No code: no source code, no build files. Pseudocode is not allowed either; describe behaviour in words and tables.
6. Save often so partial work survives. When finished, reply with only: files written (path, words or rows), the three most important findings, and what is incomplete.
