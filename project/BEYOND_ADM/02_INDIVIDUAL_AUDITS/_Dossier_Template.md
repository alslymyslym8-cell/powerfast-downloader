# Application Dossier — [Application name]

Application ID: · Team: · Lead Analyst: · Verifier: · Batch: · Research date: · Dossier status: DRAFT / VERIFIED / ACCEPTED / REJECTED

Dossier form: FULL / SHORT / DOCUMENTATION-ONLY (see "Dossier forms and Board rules" below)

## Dossier forms and Board rules

*Added 2026-11-18 under Board ruling D-090 (which asks that the D-082(3) / D-086 / D-087 definition be in this template); closes IR-05 finding N-15 for the template. Research_Standards is not changed here.*

| Term | Rule | Ruling |
|---|---|---|
| **Documentation-only dossier** | A short-form dossier written with **no access to the product** (no install, no binary or APK reading, no source code). Each checklist line is NOT INVESTIGATED unless vendor documentation (class A), a store listing (class E) or credible third-party evidence such as an independent review or directory (class D) covers it, in which case it may be PARTIAL. A line is **never INSPECTED**. The dossier is **excluded from audited-application counts**: it counts as a dossier for the product, not as an audited application, and gate records list documentation-only dossiers separately | D-082(3) (definition; DSK-003 the first); D-086 (PARTIAL allowed with class A or E; applies to AND-004, AND-007, AND-050, DSK-003); D-087 (PARTIAL may also rest on class D; DSK-009 is documentation-only on that basis) |
| How to label it | Write "Documentation-only dossier (D-082(3), D-086, D-087)" in the Status line, the Limits line and the Coverage statement, and say "excluded from audited-application counts". Do not ask the Board to confirm the label | D-086, D-087 |
| Current documentation-only dossiers | DSK-003 FDM desktop, AND-004 Download Accelerator Plus (Android), AND-007 Loader Droid, AND-050 Xunlei Android, DSK-009 EagleGet | D-082(3), D-086, D-087 |
| Verbatim reading for classes A and C | Class C (source code) and class A (official documentation) need a verbatim read of the file or page: for open-source projects a read-only git clone (never built or run) or the raw file. Content read only through a summarising fetch counts as class D, confidence Low, until re-read verbatim. Record the clone commit (hash and date) in the Sources table | D-090 |
| Verifier | Each dossier names its Verifier, who is not its author, in the header line above and in the Review record | D-090 |
| Inadmissible sources | A third-party repackaged ("cracked") APK is not admissible evidence; it is a pointer only, counts toward nothing, and the genuine app is the only remedy | D-082(1) (labels: D-079(5)) |
| Circumvention | Access-control circumvention capabilities are recorded as competitor facts, "restricted or infeasible", never as product features | D-082(2), D-084, D-085 |

## Audit depth checklist

| # | Area | Status (INSPECTED / PARTIAL / NOT INVESTIGATED) | Evidence class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | | | |
| 2 | Every settings screen and submenu | | | |
| 3 | Advanced and expert settings | | | |
| 4 | Hidden, contextual, long-press actions | | | |
| 5 | Task details and context menus | | | |
| 6 | Queue management and scheduling | | | |
| 7 | Browser integrations and extensions | | | |
| 8 | Protocols and file formats | | | |
| 9 | Import and export | | | |
| 10 | Notifications and background behavior | | | |
| 11 | Error handling and recovery | | | |
| 12 | Advanced configuration | | | |
| 13 | Accessibility and customization | | | |
| 14 | Developer APIs and integrations | | | |
| 15 | Release-note-only features | | | |
| 16 | Documentation, source code or testing discoveries | | | |
| 17 | Release history (all available release notes) | | | |
| 18 | Developer documentation | | | |

## Screen and setting inventory

One row per screen, settings page, submenu, context menu and long-press menu known to exist. Anything not seen through documentation, screenshots, source code or testing is listed with status NOT INVESTIGATED.

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|

## Sections

1. Application identity and developer
2. Supported platforms
3. Current version and research date
4. Official documentation and sources
5. Complete feature inventory (each row: Feature ID, description, status, evidence class, EV ID)
6. Advanced features
7. Small features and settings
8. Hidden or less obvious capabilities
9. Download engine technologies
10. Supported protocols and file types
11. Browser integrations
12. Automation capabilities
13. User interface and customization
14. Performance characteristics
15. Security and privacy — record what the application visibly does for the six essential safety considerations (Research_Standards §24) and what its documentation states. No security testing or extended security audit (Directive Part 6)
16. Offline capabilities
17. Limitations
18. Missing features
19. Pricing and licensing — record the competitor's prices, editions and licence as facts. Payment systems and monetization infrastructure are not researched (Directive Part 6)
20. Strengths and weaknesses
21. Features worth adopting
22. Features worth improving
23. Features not worth implementing
24. Technical feasibility on Android

## Conflicts between sources

## Unknowns and investigation tasks

## Coverage statement

Checklist lines inspected: /18 · Features by evidence class: A / B / C / D / E / F · Open questions:

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
