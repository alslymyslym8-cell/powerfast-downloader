# Duplicate and Merge Record — Wave 1

| Header | Value |
|---|---|
| Phase | 3 — Research Consolidation |
| Owner role | CB-3 |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `/home/claude/work/merge.py` (dedupe from research/baseline_audit.md §8); research/*_merge_map.csv and *_merge_review*.csv; Feature_Prioritization.csv aliases; master |
| Limits | Same-name groups were decided from the row text only; no product was re-read for them |

**ملخص عربي.** سجل الدمج والتكرار بعد قرار المجلس D-088: قُبلت 14 اسماً مستعاراً واسم R-0021، وتقسيم ستة صفوف مجمّعة، وطُبّقت إضافات found_in من ملفات التدقيق. 175 صفاً مكرراً دُمج آلياً في merge.py، و9 أسماء مستعارة في المرحلة 8، و54 مجموعة أسماء متطابقة رُوجعت كلها (معظمها أوامر قوائم بالاسم نفسه في شاشات مختلفة فهي ميزات مختلفة، و14 اقتراح دمج)، إضافة إلى تداخلات جديدة ظهرت في هذه المرحلة.

Full list: `Duplicate_Merge_Record.csv` (518 records).

## 1. Summary

| Record type | Count | Status |
|---|---|---|
| DEDUPE (merge.py cross-file pair) | 175 | MERGED (other row dr 175 |
| ALIAS (RT-OBJ-004) | 14 | ALIAS — row kept, ne 14 |
| RETIRED (merge review 2) | 5 | RETIRED — ID not reu 5 |
| APK MERGE MAP DUP (Flud/tTorrent) | 2 | NOT ADDED (duplicate 2 |
| SAME-NAME GROUP (RT-OBJ-004, IR4-10) | 138 | DISTINCT — same acti 124, ALIAS ACCEPTED by D- 14 |
| OVERLAP FOUND IN PHASE 3 (leftover re-tier) | 4 | OPEN — Phase 4 owner 4 |
| STAGING OVERLAP CHECK | 39 | CLOSED by D-088 (2)  31, CLOSED by D-091 (1)  8 |
| ALIAS (RT-OBJ-017) | 1 | ALIAS ACCEPTED by D- 1 |
| SPLIT (RT-OBJ-017) | 15 | SPLIT ACCEPTED by D- 15 |
| SPLIT (RT-OBJ-017, RT-OBJ-010) | 4 | SPLIT ACCEPTED by D- 4 |
| FOUND_IN ADDITION PROPOSAL (dossier) | 98 | APPLIED by D-088 (3) 76, APPLIED by D-091 (1) 22 |
| WIDENING PROPOSAL (dossier) | 4 | APPLIED by D-088 (3) 4 |
| FOUND_IN REMOVAL OR RELABEL (dossier) | 7 | APPLIED by D-091 (1) 7 |
| REWORDING OR WIDENING (dossier) | 12 | APPLIED by D-091 (1) 12 |

## 2. APK merge maps (decisions per delta row)

| App | Map | MATCH | NEW | DUP | NOISE / other |
|---|---|---|---|---|---|
| ADM | `adm_merge_map.csv` | 488 | 55 | 0 | 10 |
| FDM Android | `fdm_merge_map.csv` | 249 | 37 | 0 | 2 |
| 1DM+ (inadmissible) | `onedm_merge_map.csv` | 578 | 778 | 0 | 13 |
| Turbo DM | `turbodm_merge_map.csv` | 187 | 42 | 0 | 12 |
| Flud / tTorrent | `torrent_apps_merge_map.csv` | 256 | 16 | 2 | 0 |

Reviews: ADM map reviewed row by row in merge review 2 (`adm_merge_review2.csv`); 1DM+ map reviewed (`onedm_merge_review.csv`); FDM, Turbo DM, Flud/tTorrent reviewed twice (about 4% of decisions changed, IMPORT_NOTE §4). 1DM+ matches are pointers only (D-082).

## 3. Rules

- Technically different features are never merged because the names look alike (§1 rule 8). A same-name group is either DISTINCT (same action label on another screen or object) or an ALIAS (same function reached from a menu and from its own screen, or a 1DM+ copy of an existing row; 14 accepted by D-088 (2)). Aliases are not merged in the master; Phase 8 keeps alias rows as `DUPLICATE (alias of …)`.
- Split (RT-OBJ-017, accepted by D-088 (2)): a bundled row stays as an umbrella header; each capability becomes its own S- row with the parent's evidence.
- merge.py keeps one survivor per cross-file group (tier, then description length, then the 18:34 survivor set, then lowest ID) and carries found_in, adm_evidence and notes over.

## Creation note

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Created: first duplicate and merge record (closes the recording part of RT-OBJ-004 / IR4-10) | IR4-01 (Final_Independent_Review_Phases_1_10.md); Research_Standards §2, §3, §4, §11, §27; D-079…D-087 |

## Correction log — Board ruling D-088 (Consolidation team with the PR owner, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Statuses after D-088: aliases and splits ACCEPTED, found_in additions and widenings APPLIED, staging overlap checks CLOSED | D-088 (1)–(6); scripts /home/claude/work/d088/ (step1_accept.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-091 (PR with the consolidation team, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after Board ruling D-091: 8 dossier proposals accepted as master rows S-0100…S-0107 (S-0107 class (a), EXCLUDED); 22 found_in additions, 7 found_in removals or relabels, 9 rewordings from the corrected dossiers DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 (VR-B2, VR-C2); ODM-0859 T1 → T2; 11 statuses re-derived; dossier tables re-parsed (6-column result tables); counts re-computed on 2,845 master rows; comparison columns now show the state before D-091 | D-091 (1)–(4); scripts /home/claude/work/d091/ (step1.py, build_registry.py, derive_status.py, write_docs.py) |
