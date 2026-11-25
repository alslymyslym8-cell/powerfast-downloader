# Team R4 coverage audit — Phase 4: universal sources and plug-ins

Scope: the 173 rows of `r1a/R4_scope_all.csv` (project-docs) plus the D-105 directive parts placed in R4
(plug-in architecture, declarative extractors, cloud adapters, stream recording workflows, authorized DRM test laboratory).
Per-row evidence: `R4_COVERAGE.csv` (`status_before` = audit of `main` at 0dde90b, `status_now` = this branch).

## Baseline (main at 0dde90b)

| Status | Rows |
|---|---|
| DONE | 1 |
| PARTIAL | 12 |
| NOT DONE | 160 |

Method: every row was checked against the code of all modules on main (`core`, `model`, `downloads`, `discovery`,
`browser`, `streams-core`, `streams`, `torrent`, `app`) by keyword search and by reading the matching files.
Main has no plug-in, extractor, cloud, OAuth, research-source, upload or DRM-laboratory code; the PARTIAL rows are
detection-only links in `:discovery` and HLS/DASH selection in `:streams-core`.

## Rows held for legal review — not built (12)

These rows belong to the R4 feature groups but are "not scheduled until legal review"
(Functional_Requirements FR-071, FR-365, FR-188; `07_FEASIBILITY/Circumvention_Exclusions.md` class (c)).
They are not in the 173-row scope and nothing was built for them.

| Row | FR |
|---|---|
| A-0449, A-0429, A-0430, A-0432, A-0433, A-0435, A-0437, A-0438, S-0096, S-0098 | FR-071 |
| B-0277 (YouTube downloading) | FR-365 |
| B-0710 | FR-188 |
