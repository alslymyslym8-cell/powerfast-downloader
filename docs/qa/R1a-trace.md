# R1a feature and acceptance index

The CSV tracks all 343 rows (73 functional requirements) scheduled for R1a in the project-docs branch at feature-prioritization blob `e288e95a4bec3e61e7d21a87fcca500663690c4f`. The scope contains 336 P0, 3 P1 and 4 P3 rows.

- `designed_tests_naming_row` lists active, planned cases that explicitly name the row in the test inventory. A case ID records a design and requires a separate execution result. The inventory directly names 342 rows.
- `base_source_citations` lists exact line references that mention the row ID in app, model, core and downloads sources or tests on base commit `0dde90bd26e06c5ecddf1ba72e9b70218d69ab3b`. This narrow mechanical check found 57 rows with references. Empty entries need inspection and a source citation alone is insufficient for acceptance.
- `specific_acceptance_criteria` quotes row-tagged criteria from the matching functional requirement. Universal and release-level gates also apply.
- `device_acceptance` describes whether a row-specific run was linked at the baseline. Track subsequent implementation and evidence against their commit SHA and test environment.

## Subsequent evidence

- A-0056 validator regressions are under [engine PR 2](https://github.com/alslymyslym8-cell/powerfast-downloader/pull/2).
- The launcher widget and its per-instance configuration (C-0170, C-0199) are under [widget PR 7](https://github.com/alslymyslym8-cell/powerfast-downloader/pull/7). The Android test class `WidgetAcceptance` exercises a real widget host and records the measured queue-to-layout latency. Record the device run before accepting TC-00941.
