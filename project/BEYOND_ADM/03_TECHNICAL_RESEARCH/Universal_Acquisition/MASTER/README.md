# Universal Acquisition — MASTER deliverables (D-105 (c)) | مخرجات «الاستحواذ الشامل» الرئيسية

| Field | Value |
|---|---|
| Decision | Decision_Log D-105 (2026-11-19), placement (c): the 17 master registries, the support matrices, the gap analysis against the 2,970-row feature database and the backlog, with honest statuses |
| Directive | `00_GOVERNANCE/Directives/Universal_Acquisition_Master_Directive_2026-11-19.txt` (§20 deliverables) and `Universal_Acquisition_Additional_Requirements_2026-11-19.md` (AR-01…AR-10) |
| Owner | UA research lead (D-105 (c)); code modules belong to the R1a/R1b agents and were only read |
| Date | 2026-11-19 |
| Status | DRAFT — NOT INDEPENDENTLY VERIFIED (Research_Standards §15). Merge into the feature database is **not** run here: the lead runs it after a Board ruling |
| Rebuild | `cd tools && python3 -I build_registries.py && python3 -I build_gap.py && python3 -I build_backlog.py && python3 -I build_xlsx.py && python3 -I build_unsupported_md.py && python3 -I build_gap_md.py && python3 -I build_readme.py` |

## ملخص عربي

أنشأنا في هذا المجلد كل ما يطلبه البند (ج) من القرار D-105: السجلات الرئيسية السبعة عشر بصيغة CSV، وتحليل الفجوات، وسجل الأعمال المتراكمة، وحالات اختبار مقترحة، وصفوفاً مقترحة لقاعدة الميزات، وسبعة تقارير Excel، وعشر وثائق معمارية وتقارير حالة. **كل حالة دعم مبنية على دليل:** لا توجد أي قدرة «مدعومة بالكامل» لأن أي اختبار وظيفي على جهاز أو مختبر لم يُشغَّل بعد؛ ما اجتاز اختبارات JVM في GitHub Actions على فروع المشروع (محرك HTTP، وحدة الاكتشاف، محلّلات HLS/DASH، منطق المتصفح والتورنت) سُجّل «مدعوماً جزئياً» أو «اكتشاف فقط/تحليل فقط».

- السجلات: 435 صيغة (320 منها مذكورة في التوجيه و115 إضافة)، 1958 امتداداً، 3327 نوع MIME، 1757 توقيعاً، 30 حاوية، 71 ترميز فيديو و56 ترميز صوت، 100 بروتوكولاً، 38 تقنية بث، 28 ملف بث، 38 تمثيلاً للمقاطع، 31 نوع مورد في المتصفح، 25 مخطط تشفير، 33 نظام DRM، 38 صيغة أرشيف، 23 فئة متخصصة، 50 محوّلاً ومحركاً.
- تحليل الفجوات: 1343 متطلباً مرقّماً — مغطّى 538، جزئي 631، جديد 174.
- صفوف مقترحة: 64 (S-0108…S-0171)؛ حالات اختبار مقترحة: 82 (TC-01152…TC-01233)؛ تغييرات إصدار مقترحة: 16.
- سجل الأعمال: 1061 قدرة (قابلة للتنفيذ 899، جزئياً 95، غير قابلة 64 مع الإجابات الست لـ §23، غير منطبق 2).
- لم تُنتَج ثلاثة تقارير لأنها تحتاج نتائج اختبارات غير موجودة: اختبارات الاكتشاف في المتصفح، تقرير مختبر DRM، تقرير الانحدار.

## Summary (English)

Everything §20 asks for that can hold real, validated content today is here. **No capability is Fully Supported**: no functional test of the Test_Case_Inventory has run on a device or the rig, and no release contains these modules. Capabilities whose code passed JVM tests in GitHub Actions (HTTP engine, `:discovery`, HLS/DASH logic, browser classification, torrent logic) are Partially Supported, or Detection Only / Analysis Only for the resource as a whole. Facts from model knowledge are marked `[K]` and evidence class F and are never used for shipped identification.

### Files and row counts

| File | Rows / content |
|---|---|
| `MASTER_ADAPTER_REGISTRY.csv` | 50 |
| `MASTER_ARCHIVE_REGISTRY.csv` | 38 |
| `MASTER_AUDIO_CODEC_REGISTRY.csv` | 56 |
| `MASTER_BROWSER_RESOURCE_REGISTRY.csv` | 31 |
| `MASTER_DRM_REGISTRY.csv` | 33 |
| `MASTER_ENCRYPTION_REGISTRY.csv` | 25 |
| `MASTER_EXTENSION_REGISTRY.csv` | 1958 |
| `MASTER_FILE_SIGNATURE_REGISTRY.csv` | 1757 |
| `MASTER_FORMAT_REGISTRY.csv` | 435 |
| `MASTER_MANIFEST_REGISTRY.csv` | 28 |
| `MASTER_MEDIA_CONTAINER_REGISTRY.csv` | 30 |
| `MASTER_MEDIA_SEGMENT_REGISTRY.csv` | 38 |
| `MASTER_MIME_TYPE_REGISTRY.csv` | 3327 |
| `MASTER_PROTOCOL_REGISTRY.csv` | 100 |
| `MASTER_SPECIALIZED_FORMAT_REGISTRY.csv` | 23 |
| `MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv` | 38 |
| `MASTER_VIDEO_CODEC_REGISTRY.csv` | 71 |
| `Directive_Gap_Analysis.csv` | 1343 |
| `proposed_staging_rows_D105.csv` | 64 |
| `proposed_test_cases_D105.csv` | 82 |
| `proposed_release_changes_D105.csv` | 16 |
| `Implementation_Backlog_D105.csv` | 1061 |
| `STATUS_RECONCILIATION_D105.csv` | 141 |
| `SOURCE_REGISTRY_staging_D105.csv` | 72 |
| `MASTER_ANDROID_COMPATIBILITY.xlsx` | sheets: Legend, Platform constraints, §15 checklist, Libraries on Android, Platform codecs |
| `MASTER_COMPATIBILITY_MATRIX.xlsx` | sheets: Legend, Summary, All capabilities, By release |
| `MASTER_DEPENDENCY_AND_LICENSE_REPORT.xlsx` | sheets: Legend, Libraries, By licence, Governance (AR-06) |
| `MASTER_FORMAT_SUPPORT_MATRIX.xlsx` | sheets: Legend, Formats, By category, Extension collisions, Archives, Containers, Codecs |
| `MASTER_PROTOCOL_SUPPORT_MATRIX.xlsx` | sheets: Legend, Protocols §4.5, Status, Counts |
| `MASTER_STREAMING_SUPPORT_MATRIX.xlsx` | sheets: Legend, Technologies, Manifests §5.3, Segments §5.5, Quality selection §5.4 |
| `MASTER_UNKNOWN_FORMATS_REPORT.xlsx` | sheets: Legend, Procedure, Report fields, Not yet reliable - class F, Not identifiable by signature, Ambiguous extensions |
| `ANDROID_COMPATIBILITY_GUIDE.md` | document |
| `BROWSER_MEDIA_INSTRUMENTATION.md` | document |
| `DOWNLOAD_ENGINE_ARCHITECTURE.md` | document |
| `DRM_RESEARCH_ARCHITECTURE.md` | document |
| `Directive_Gap_Analysis.md` | document |
| `FORMAT_ADAPTER_DEVELOPMENT_GUIDE.md` | document |
| `IMPLEMENTATION_STATUS_REPORT.md` | document |
| `SECURITY_AND_PRIVACY_DESIGN.md` | document |
| `STREAMING_ENGINE_ARCHITECTURE.md` | document |
| `TORRENT_ENGINE_ARCHITECTURE.md` | document |
| `UNIVERSAL_ACQUISITION_ARCHITECTURE.md` | document |
| `UNIVERSAL_MEDIA_DISCOVERY_ARCHITECTURE.md` | document |
| `UNKNOWN_RESOURCE_ANALYSIS_GUIDE.md` | document |
| `UNSUPPORTED_CAPABILITIES_REPORT.md` | document |

### Gap analysis totals

| COVERED | PARTIAL | NEW | Total |
|---|---|---|---|
| 538 | 631 | 174 | 1343 |

### Not produced, and why (Directive §20 "no empty placeholders")

| Deliverable | Needs |
|---|---|
| MASTER_BROWSER_DETECTION_TESTS.xlsx | WebView detection runs on local test pages in emulators (spike S5; TC-01188…TC-01199) |
| MASTER_DRM_TEST_REPORT.xlsx | the authorized DRM lab (R4) and its runs (TC-01212…TC-01218) |
| MASTER_REGRESSION_TEST_REPORT.xlsx | a post-integration regression run of all suites (TC-01229); today only per-branch CI exists |
| UNIVERSAL_ACQUISITION_ARCHITECTURE.md, FORMAT_ADAPTER_DEVELOPMENT_GUIDE.md, UNKNOWN_RESOURCE_ANALYSIS_GUIDE.md (§20.3 items 28, 35, 36) | written by the `:discovery` agent in the code repository (branch `r1a-discovery`, `docs/`); to be copied into the project records by the lead — not duplicated here |

### Rules followed

- Statuses use the exact §22 names; `tools/evidence.py` and `tools/align.py` are the only way a status rises above Unsupported (CI run IDs and test classes cited per row).
- `:discovery` self-reports "Fully Supported" for 38 capabilities on JVM tests; these registries cap them at Partially Supported — every difference is in `STATUS_RECONCILIATION_D105.csv` for a Board ruling.
- Source IDs: block SRC-01001…SRC-01999 reserved for D-105 staging (`SOURCE_REGISTRY_staging_D105.csv`, 70 rows); licence files read verbatim from raw GitHub at the listed commit (class C); three web pages read through a summarising fetch are class D Low (D-090); IANA, RFC and Android pages could not be fetched by curl (proxy 403) and were not read verbatim.
- Circumvention_Exclusions.md is binding: DRM rows are detection and refusal only; the DRM lab uses self-generated Clear Key content and vendor developer programmes only.
- No code repository was modified; `:discovery` registries were read from commit 92ad0de into `tools/src_snapshots/discovery_92ad0de/`.
