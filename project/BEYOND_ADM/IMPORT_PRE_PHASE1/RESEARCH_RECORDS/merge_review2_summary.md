# Merge review 2: summary

Independent check of every current MATCH decision in the three merge maps, one verdict per cited master id. Only master ids that don't start with FDM-, TDM-, FLD- or TTL- were cited or used as replacements. The maps and the master were not edited.

| Map | MATCH rows checked | Cited ids checked | Ids OK | Ids WRONG | Ids TOO BROAD | Rows fully OK | Rows changed | Row error rate | Rows that become NEW |
|---|---|---|---|---|---|---|---|---|---|
| FDM | 253 | 363 | 335 | 26 | 2 | 225 | 28 | 11.1% | 4 |
| Turbo DM | 190 | 246 | 230 | 15 | 1 | 174 | 16 | 8.4% | 3 |
| Flud/tTorrent | 260 | 264 | 259 | 1 | 4 | 255 | 5 | 1.9% | 4 |
| Total | 703 | 873 | 824 | 42 | 7 | 654 | 49 | 7.0% | 11 |

The row error rate is rows changed divided by MATCH rows checked. Every MATCH row was judged, not only the rows that changed.

## Rows that become NEW

- FDM: FDM-0183, FDM-0197, FDM-0211, FDM-0276
- Turbo DM: TDM-0127, TDM-0143, TDM-0230
- Flud/tTorrent: FLD-0071, FLD-0074, TTL-0056, TTL-0062

## Notes

- Most errors are a second or third cited master id that is wrong: a related but different mechanism, a UI element in a different place, or a row that another APK row already matches. In those cases the row stays MATCH with the remaining ids.
- TOO BROAD is used where the master row only names the area (for example A-0398 RSS auto-download, A-0487 served web UI, C-0369 permission list, A-0501 remote relay) and doesn't describe the APK item.
- Three wrong ids have a clear replacement, shown in new_baseline_ids: FDM-0042 gets ODM-0987, TDM-0203 gets B-0131 and TTL-0052 gets C-0141.
- Borderline ids that were kept as OK include FDM-0015 and FLD-0097 (row toggle against C-0062 tap to start/stop), TDM-0006 (the 'Any (Single)' option of A-0234), and TDM-0135, 0138 and 0140 (multi-network implementation details under A-0234).

Files: fdm_merge_review2.csv, turbodm_merge_review2.csv, torrent_apps_merge_review2.csv. They contain one row per APK row whose decision or ids change, and were checked with Python's csv module.
