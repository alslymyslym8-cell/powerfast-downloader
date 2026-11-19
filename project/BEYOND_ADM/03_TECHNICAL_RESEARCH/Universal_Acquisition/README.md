# Universal Acquisition Research Division — Deliverables

All files here are empty templates except `Test_Case_Inventory_staging.csv`. No research has been performed.

`Test_Case_Inventory_staging.csv` — status: DRAFT — aligned after correction round 1 (alignment team PM-1 with PR, AR, RD, 2026-11-18). `Test_Case_Inventory_staging.csv` re-aligned after correction round 1 (2026-11-18): 1084 cases TC-00001…TC-01084, 794 active (PLANNED), 290 RETIRED with a reason (none deleted), 467 new; every P0 criterion (330 of 330) and every P1 FR (200 of 200) has a matching active case; 300 of 381 FRs cite cases, the other 81 are P2/P3/P4 groups with provisional criteria. Decisions: `PROJECT_CONTROL/Overnight_Open_Decisions.md`.

| # | Mandatory deliverable | Owner | File |
|---|---|---|---|
| 1 | Website and Platform Compatibility Matrix | UA-1 | `Website_Platform_Compatibility_Matrix.csv` |
| 2 | File Format Registry | UA-2 | `File_Format_Registry.csv` |
| 3 | Protocol and Transfer Matrix | UA-3, UA-8 | `Protocol_Transfer_Matrix.csv` |
| 4 | Authentication and Encryption Report (compatibility, including secure credential storage and TLS validation) | UA-4 | `Authentication_Encryption_Report.md` (Phase 2) |
| 5 | Browser and Content Detection Architecture | UA-5 | `Browser_Content_Detection_Architecture.md` (Phase 2, finalized Phase 9) |
| 6 | Download Engine Specification | UA-7 | `../Download_Engines/Download_Engine_Specification.md` (Phase 2, finalized Phase 9) |
| 7 | Media Acquisition Specification | UA-6 | `../Media_Processing/Media_Acquisition_Specification.md` |
| 8 | Reliability and Recovery Specification | UA-9 | `Reliability_Recovery_Specification.md` |
| 9 | Android Feasibility Report | UA-10 | `../../07_FEASIBILITY/Android_Feasibility_Report.md` |
| 10 | Legal Restrictions Report (the security part of the original "Security and Legal Restrictions Report" is DEFERRED by Directive Part 6) | Team P | `../../07_FEASIBILITY/Legal_Restrictions_Report.md` |
| 11 | Implementation Dependencies | UA-0 | `Implementation_Dependencies.md` |
| 12 | Comprehensive Test Case Inventory | UA-0, all | `Test_Case_Inventory.csv` |

Every row in every matrix carries source IDs (column `source_ids`) that resolve in `PROJECT_CONTROL/SOURCE_REGISTRY.csv`. Feature claims drawn from a row receive evidence IDs in `04_MASTER_FEATURE_DATABASE/Feature_Traceability.csv`.
