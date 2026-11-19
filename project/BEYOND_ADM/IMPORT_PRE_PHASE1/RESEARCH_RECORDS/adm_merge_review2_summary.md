# ADM merge review 2: summary

This is an independent check of every MATCH row in `adm_merge_map.csv`. Each cited master id got its own verdict, judged by meaning against the master row's title and description. Only master ids starting with A-, B-, C-, R- or X- were used as replacements. I did not edit the map or the master.

| Item | Value |
|---|---|
| MATCH rows checked | 489 |
| Cited ids checked | 837 |
| Ids OK (by meaning) | 812 |
| Ids WRONG | 17 |
| Ids TOO BROAD | 8 |
| Stale ids (not in master; counted in OK above) | 76 citations of 45 ids |
| Rows changed (total, in review CSV) | 80 |
| of which: meaning errors (WRONG / TOO BROAD) | 23 |
| of which: stale-id fixes only | 56 |
| of which: missed match found in NEW rows | 1 |
| Row error rate, meaning only (23 / 489) | 4.7% |
| Row change rate, incl. stale ids (79 / 489) | 16.2% |
| MATCH rows that become NEW | 2 (ADM-0305, ADM-0465) |
| NOISE rows checked | 10, all confirmed NOISE |
| NEW rows spot-checked | 17, 1 missed match (ADM-0299) |

## Rows that become NEW

- **ADM-0305** (scheduler tip: "needs a running service"). C-0367 is the general tips row and does not name this tip.
- **ADM-0465** (short status "vkontakte blocked link"). C-0434 is a different, long help hint.

Both follow the map's own rule: messages that no master row names were made NEW elsewhere in this map (ADM-0423, ADM-0441 and others).

## Stale ids (main finding)

76 cited ids, 45 distinct, are not in `baseline_master.csv`. They were merged away as cross-file duplicates (baseline_audit.md section 8). Each surviving row says "merged duplicate X" in its notes. Examples are C-0035, B-0061, A-0282, B-0242, C-0385, B-0617 and B-0618.

- 73 of these citations are dropped, because the row already cites the surviving id.
- 3 are replaced by the surviving id: ADM-0086 gets C-0058, ADM-0467 gets A-0148 and ADM-0521 gets C-0174.

The meaning of these citations was correct. The ids just no longer exist.

## Meaning errors

Most of these are a second or third id that names a related but different mechanism:

- **C-0459** (start-all/pause-all through intents) was cited for the menu actions Start all and Stop all (ADM-0006, ADM-0007).
- **C-0062** (tap gesture) was cited for the context-menu actions Start, Stop and Open (ADM-0024, ADM-0025, ADM-0034).
- **B-0579** (per-type default apps) for ADM-0034.
- **C-0018** (resume indicator) was cited for the stop-warning dialog (ADM-0046).
- **A-0225 and B-0625** (per-link choice of network type, including mobile and roaming) for ADM-0105. ADM only has an Only-via-Wi-Fi flag, so these would wrongly claim a feature for ADM.
- **C-0142** (notification channels) for ADM-0247.
- **C-0132** (per-download after-finishing action) for the global After-finishing setting (ADM-0267).
- **C-0024** (waiting status labels) for the battery auto-start rule (ADM-0284).
- **C-0206** (Material design style) for ADM-0321.
- **C-0499** (price benchmarks) for ADM-0417.
- **C-0505** (store channels) for ADM-0418.
- **A-0136** (duplicate-on-add policy) for ADM-0490.
- **A-0395** (association on/off switches, which ADM does not have) for ADM-0519.

**TOO BROAD.** I also dropped A-0392 from six torrent Properties rows: ADM-0137, 0138, 0143, 0145, 0146 and 0147. A-0392 bundles the stat counts with peer-list views, client names and a piece map, which ADM does not show. A-0390 still covers these rows.

## Judgement calls kept as OK

- Rows whose only match is an ADM inventory row that names the item explicitly. Examples are C-0090 (Properties rows), C-0129 (menu actions), C-0081 (context menu), C-0205 (dialogs), C-0432 and C-0023 (messages and states), C-0369 (permissions) and C-0479 (ad SDKs). The master row names the item, so it is covered.
- Borderline citations: A-0370 for ADM-0208, A-0248 for ADM-0186, A-0001 for ADM-0191, A-0039 for ADM-0202 and B-0502 for ADM-0470/0489.
- ADM-0546 (ad networks A4G, Notsy and GAM, which C-0479 does not name individually). This is an anti-feature, so it cannot wrongly credit ADM with a feature.

## NOISE (10)

All 10 are really not features: generic button and value labels, credits, app label strings, manifest package-visibility queries, and hidden preference keys with no visible UI. Confirmed.

## NEW spot-check (17 rows)

Rows checked: 0097, 0113, 0144, 0164, 0196, 0204, 0216, 0226, 0299, 0303, 0348, 0352, 0359, 0375, 0391, 0398, 0399, 0551.

- **One missed match: ADM-0299** (scheduler turns mobile internet on/off). It should be MATCH to A-0232, whose description names the scheduler's mobile-internet on/off option, and B-0592, which names "a mobile-internet variant".
- **Possible relatives, left NEW** because they are richer features from other apps:
  - ADM-0097 and B-0301 (quality picker for sniffed streams)
  - ADM-0359 and B-0222 (1DM pop-up handler)
  - ADM-0399 and C-0391 (ignore SSL errors)

## Files

`adm_merge_review2.csv` has 80 rows, one per ADM row whose decision or ids change. The row verdicts are STALE ID, WRONG, TOO BROAD, STALE ID; WRONG, and MISSED MATCH. I checked the file with Python's csv module:

- `old_baseline_ids` equals the map's current value in every row.
- Every new id exists in the master and has an allowed prefix.
- A row is NEW exactly when its new ids are empty.
- No ADM id appears twice.
