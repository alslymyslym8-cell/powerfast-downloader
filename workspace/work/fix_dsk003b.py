from rep import apply
P = '/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/FDM/DSK-003_Dossier.md'
R = [
("# Application Dossier — Free Download Manager (desktop, FDM 6)",
 "# Application Dossier — Free Download Manager (desktop, FDM 6) — DOCUMENTATION-ONLY SHORT FORM\n\n> **Short-form, documentation-only dossier — no build examined.** Re-classed on 2026-11-18 (Phase 2 correction round) on the recommendation of independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md` §5, finding F-08). As a full Tier 1 audit this dossier stays **REJECTED — FURTHER WORK REQUIRED**. It is **not counted as an audited application** in any coverage figure (Research_Standards §11); status reports and the Phase 2 gate must list it separately from the audited applications. Checklist coverage is \"0 INSPECTED by design\". **If FDM desktop remains a Tier 1 application after the Phase 1 gate, a full audit (installed desktop build examined, by a desktop-capable reviewer or from vendor support material) is required before Wave 1 closes** (task T-D3-01, Board-tracked gap).\n>\n> Definition used here (IR-03 §5 condition 7): *short form* = full evidence, condensed presentation (AND-005, DSK-008); *documentation-only* = no product build examined; evidence is vendor pages, third-party pages and shared-code readings only (this dossier)."),
("| Phase | 2 — Individual application audit (fast track D-075, download module only) |",
 "| Phase | 2 — Individual application audit (fast track D-075, download module only); **short-form documentation-only dossier — no build examined** |"),
("| Status | DRAFT — fast track D-075, not yet reviewed |",
 "| Status | DOCUMENTATION-ONLY (re-classed 2026-11-18). IR-03 verdict: REJECTED as a full audit; re-class recommended and acceptable WITH CONDITIONS. Conditions 1, 3, 4, 5, 6 applied in this file; conditions 2 and 7 need other owners (see Correction log). Re-check by a reviewer other than the author pending (§15). Not counted as an audited application |"),
("`Tier1_Evidence_Verification.csv` did not exist at writing time. SRC and EV IDs not yet assigned; local labels S1–S10 are used |",
 "`Tier1_Evidence_Verification.csv` now holds 49 FDM desktop rows; its result is carried in the Tier 1 section below. SRC and EV IDs not yet assigned; local labels S1–S10 are used |"),
("**ملخص عربي.** هذا ملف تدقيق FDM لسطح المكتب",
 "**ملخص عربي.** (تصحيح 2026-11-18: أُعيد تصنيف هذا الملف «ملفاً مختصراً قائماً على التوثيق فقط — لم تُفحص أي نسخة»؛ لا يُحتسب تطبيقاً مدقَّقاً، ويبقى مرفوضاً كتدقيق كامل؛ وإذا بقي FDM لسطح المكتب ضمن الفئة الأولى بعد بوابة المرحلة الأولى فيلزم تدقيق كامل قبل إغلاق الموجة الأولى. نتيجة التحقق Tier1: ‏37 مؤكَّد، 11 غير موجود، 1 لم يُفحص من 49.) هذا ملف تدقيق FDM لسطح المكتب"),
("| Vendor's own statement about versions, platforms, policy (S5–S8) | A |\n| Vendor marketing claim about quality or speed | E |\n| Desktop QML compiled into the Android APK 6.36.0 (S3) | D, confidence Medium, with the caveat \"shared code base, not observed in a desktop build\" |",
 "| Board ruling D-079 applies (Decision_Log) | — |\n| Vendor download page (versions, platforms), release posts on the vendor blog (S7), privacy policy (S8) | A |\n| Vendor features page (S6) and other marketing claims, store listings | E (D-079(4)) |\n| Desktop QML compiled into the Android APK 6.36.0 (S3) | **D, confidence Low** (D-079(3)), with the caveat \"shared code base, not observed in a desktop build\"; the same QML is class D in AND-006 for the Android product (D-079(1)) |"),
("| S4 | `/home/claude/out/baseline_master.csv` rows naming FDM desktop (49 rows) | — | 2026-11-18 |",
 "| S4 | `/home/claude/out/baseline_master.csv` rows naming FDM desktop (49 rows; recounted on the 18:27 rebuild, unchanged) | — | 2026-11-18 |\n| S11 | `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (FDM desktop rows, after the D-079 relabel of 2026-11-18) | — | 2026-11-18 |"),
("HTTP, HTTPS, BitTorrent, magnet (A/D).", "HTTP, HTTPS, BitTorrent, magnet (E / D)."),
("Official Firefox extension (Wikipedia via S1, D); capture from desktop browsers with skip rules, minimum size and INSERT-key bypass (QML-5, D).",
 "Official Firefox extension (Wikipedia via S1, D); capture from desktop browsers with skip rules, minimum size and INSERT-key bypass (QML-5, D Low)."),
("legacy tools (Site Explorer, HTML Spider, partial ZIP, portable mode) dropped from 6.x (S6, A);",
 "legacy tools (Site Explorer, HTML Spider, partial ZIP, portable mode) dropped from 6.x (S6, E);"),
("Free, no ads, donations accepted (S6, A). Licence: proprietary freeware since v5; v2.5–3.9.7 were GPL open source (S1, D; vendor confirms 3.9 was open source, S6, A).",
 "Free, no ads, donations accepted (S6, E). Licence: proprietary freeware since v5; v2.5–3.9.7 were GPL open source (S1, D; vendor features page says 3.9 was open source, S6, E)."),
("| Safe archive extraction | No extraction feature found in 6.x; legacy partial ZIP download only | A (legacy) |",
 "| Safe archive extraction | No extraction feature found in 6.x; legacy partial ZIP download only | E (legacy, features page) |"),
("| C5 | Desktop QML as evidence | — | Desktop interface compiled into Android 6.36.0 library (S3) | Used only as class D with caveat throughout |",
 "| C5 | Desktop QML as evidence | — | Desktop interface compiled into Android 6.36.0 library (S3) | Used only as class D, confidence Low, with caveat throughout (D-079(3)) |\n| C6 | Tier 1 verification vs this dossier | This dossier lists A-0123, A-0140, A-0283, A-0343, A-0380, A-0521, B-0110, B-0039, C-0178, C-0337 as FDM desktop features | S11: these rows (and C-0416) are NOT FOUND for FDM desktop on the sources read | Marked UNKNOWN for the desktop (see Tier 1 section) |"),
("| T-D3-01 | Full desktop settings tree for 6.36 | Screenshots of each preferences page from an installed desktop build, or vendor support site | None (desktop) |",
 "| T-D3-01 | Full desktop settings tree for 6.36 — **Board-tracked gap**; if FDM desktop stays Tier 1 after the Phase 1 gate, a full audit is required before Wave 1 closes | Screenshots of each preferences page from an installed desktop build, or vendor support site | None (desktop) |"),
("Checklist lines inspected: 0/18 fully; 13 PARTIAL; 5 NOT INVESTIGATED (3, 4, 11, 12, 18) · Features by evidence class (46 rows in §5, counted by first-listed class; 6 rows carry a second class): A 17 / B 0 / C 0 / D 27 / E 0 (speed claim noted on A-0001) / F 2 · Open questions: 7 (T-D3-01…07); none can use DT-003 or DT-004, which are phone tests",
 "**Documentation-only dossier: 0 INSPECTED by design.** Checklist lines: 0 INSPECTED; 12 PARTIAL; 6 NOT INVESTIGATED (3, 4, 5, 11, 12, 18) · Features by evidence class after D-079 (46 rows in §5, counted by first-listed class; 7 rows carry a second class): A 1 / B 0 / C 0 / D 27 (13 of them D Low, desktop QML) / E 16 (vendor features page) / F 2 · Tier 1 verification (S11): 49 rows — 37 CONFIRMED, 11 NOT FOUND (UNKNOWN for the desktop), 1 NOT CHECKED; classes D 28 / E 20 / F 1 · Not counted as an audited application · Open questions: 7 (T-D3-01…07); none can use DT-003 or DT-004, which are phone tests"),
("| — | — | Not yet reviewed (fast track D-075) | Desktop build not inspected; flag \"incomplete\" per Board B recommendation 3 |",
 "| — | — | Not yet reviewed (fast track D-075) | Desktop build not inspected; flag \"incomplete\" per Board B recommendation 3 |\n| IR-03 (independent reviewer) | 2026-11-18 | REJECTED — FURTHER WORK REQUIRED as a full audit; re-class to documentation-only recommended, acceptable WITH CONDITIONS (IR-03 §5) | F-01 (QML class), F-03 (Tier 1 result), F-08 (0 / 18 inspected), line 5 over-stated |\n| Correction round (author side) | 2026-11-18 | Re-classed as documentation-only; conditions 1, 3, 4, 5, 6 applied | Conditions 2 (status reports / gate list it separately) and 7 (label defined once in the template or Research_Standards) need their owners; re-check by a reviewer other than the author required (§15) |"),
]
TIER1 = """
## Tier 1 evidence verification (S11, read 2026-11-18 after the D-079 relabel)

`Tier1_Evidence_Verification.csv` holds 49 FDM desktop rows (verification basis: 48 DIRECT — source read by the Verifier on 2026-11-18; 1 NONE).

| Result | Rows | Note |
|---|---|---|
| CONFIRMED | 37 | On vendor pages, Wikipedia or TechSpot; after D-079 the vendor features page counts as E, so these are E or D confirmations, not A |
| NOT FOUND | 11 | A-0123 snail mode, A-0140 diagnostics and logs, A-0283 legacy Site Manager, A-0343 torrent file selection, A-0380 seeding switch, A-0521 pause slow downloads, B-0110 batch pattern, B-0039 browser integration / Firefox extension, C-0178 legacy drop target, C-0337 per-host rules, C-0416. **All 11 are UNKNOWN for the desktop product** in this dossier; absence from the pages read is not proof of absence |
| NOT CHECKED | 1 | B-0673 (vendor blog posts 6.29 / 6.31 not re-fetched) |
| Classes (after D-079) | D 28 / E 20 / F 1 | No row is class A: the CSV's A rows rested on the features page or store listing (now E) or on the features page plus a third-party page (now D) |
| Confidence | High 16 / Medium 17 / Low 16 | Unchanged by the relabel |

The 11 NOT FOUND rows are carried as UNKNOWN; the §5 rows that name them keep their old wording but must be read with this table (conflict C6).
"""
LOG = """
## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: **re-classed as a short-form documentation-only dossier** (title banner, Phase and Status lines, Arabic note); excluded from audited-application counts; full audit required if FDM desktop stays Tier 1 (T-D3-01 Board-tracked); line 5 → NOT INVESTIGATED; coverage restated as 0 INSPECTED by design (0 / 12 / 6); evidence classes relabelled per D-079 — desktop QML D Medium → D Low, vendor features page A → E (58 table cells changed; §5 first-listed classes now A 1 / D 27 / E 16 / F 2); Tier 1 section added (37 / 11 / 1; 11 NOT FOUND → UNKNOWN); conflict C6 added; review record updated. Not fixed here: condition 2 (MASTER_PROJECT_STATUS and the Phase 2 gate must list this dossier separately — those files belong to the PM / gate owner) and condition 7 (define "documentation-only" once in `_Dossier_Template.md` or Research_Standards — governance owner); the definition is recorded in the banner above meanwhile | Review §5, F-01, F-03, F-08; D-079(3), (4) |
"""
s = open(P, encoding='utf-8').read()
i = s.index('## Coverage statement')
s = s[:i] + TIER1.lstrip('\n') + '\n' + s[i:]
open(P, 'w', encoding='utf-8').write(s)
apply(P, R, LOG)
