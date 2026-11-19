import csv,io
F='/home/claude/project/BEYOND_ADM/03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv'
b=open('/home/claude/work/r4/bak/TCI_staging.csv','rb').read(); assert not b.startswith(b'\xef\xbb\xbf'); lt='\r\n' if b'\r\n' in b[:5000] else '\n'
rows=list(csv.DictReader(io.StringIO(b.decode('utf-8'),newline='')))
H=list(rows[0].keys()); by={r['test_case_id']:r for r in rows}
C4='Correction round 4 (Verifier with PR, 2026-11-18): '
def note(i,s): by[i]['notes']=(by[i]['notes']+' | '+C4+s).strip(' |')
def drop(i,row,why):
    r=by[i]; v=r['related_feature_ids']
    v2=v.replace(', '+row,'').replace(row+', ','')
    assert v2!=v,(i,row,v); r['related_feature_ids']=v2; note(i,f'{row} removed from scope ({why}).')
# IR4-06 / D-077: TC-00567
r=by['TC-00567']
old=dict(r)
r['scenario']='NFR-COMP-06: Distribution as a signed direct APK without Google developer registration (D-077); updates through the in-app updater; an update the platform refuses for an unverified app is handled per ADR-015 item 9 and FR-294 [C-0473, C-0475]'
r['related_feature_ids']='NFR-COMP-06; FR-294; C-0473, C-0475'
r['preconditions']='Build under test signed with the project release key (key generated, frozen and backed up; no developer registration, D-077); reference devices; fixture update server offering (a) a newer APK signed with the release key, (b) a newer APK signed with a foreign key, (c) an older version; installer refusal for an unverified developer simulated on the installer session (a certified device with enforcement is device-test request DT-UPD-1, not a precondition of this case)'
r['steps']='1. Offer the foreign-key update and the older version through the updater; record the result. 2. Offer the release-key update with the installer refusal simulated (session status failure: developer not verified / advanced flow off). 3. Observe the updater, the installed version and the notifications for 10 minutes. 4. Open Settings > About and follow the fallback entries.'
r['expected_result']='Foreign-key and downgrade updates are refused in 100% of fixture cases. When the platform refuses the release-key update, the installed version keeps working, the verified APK is kept, one plain-language message with the reason code is shown, and it offers the official download page, the advanced-flow instructions and the ADB instructions (ADR-015 item 9); no silent failure and no retry loop. No step requires or checks a developer registration or verification status.'
r['failure_mode_covered']='Foreign or downgrade update installed; refused update fails silently, loops, or breaks the installed copy'
r['origin_source_ids']='Non_Functional_Requirements.md NFR-COMP-06; Functional_Requirements.md FR-294 [C-0473, C-0475] (D-077 criterion); 09_SYSTEM_ARCHITECTURE/ADR/ADR-015_Self_Updater_Signed_Manifest.md item 9; Quality_Acceptance_Standards.md §1-§2'
r['notes']=('Source: D-012, D-077 (was D-076). Release blocker if it fails (Quality_Acceptance_Standards §1 severity). | '+C4+'IR4-06, D-077: rewritten. Removed "developer verification registration per D-076" from the scenario and step 2 "Check developer-verification status of the package"; the case now tests the refused-update fallback for an unverified app (ADR-015 item 9, FR-294). Previous scenario: '+old['scenario']+' Previous steps: '+old['steps'])
# IR4-04 moves
for i in ('TC-00051','TC-00054'): drop(i,'A-0225','A-0225 moved to FR-035, P1 R2, IR4-04: ADM has only a per-download Only-via-Wi-Fi flag')
drop('TC-00098','A-0392','A-0392 moved to FR-062, P1 R2, IR4-04')
drop('TC-00287','B-0625','B-0625 moved to FR-183, P1 R2, IR4-04')
drop('TC-00336','C-0112','C-0112 moved to FR-215, P1 R2, IR4-04')
for i in ('TC-00382','TC-00383','TC-00384'): drop(i,'C-0209','C-0209 moved to FR-237, P1 R2, IR4-04')
for i,(fr,rows_,frn) in {'TC-00864':('FR-183','B-0625','FR-178'),'TC-00918':('FR-215','C-0112','FR-201'),'TC-00694':('FR-062','A-0392','FR-050')}.items():
    r=by[i]; r['related_feature_ids']=f'{fr}; {rows_}'; r['priority']='P1'
    r['scenario']=r['scenario'].replace(frn+' ',fr+' ',1)
    r['origin_source_ids']=r['origin_source_ids'].replace(frn,fr)
    note(i,f'IR4-04: {rows_} re-tiered T0 -> T1 and moved {frn} (P0) -> {fr} (P1, R2); case moved with it, priority P0 -> P1.')
r=by['TC-00694']
r['scenario']="FR-062: The peer list and piece map match the engine's own peer and piece state (A-0392)"
r['steps']='1. Open the torrent peer view and piece map. 2. Within the same second, dump engine peer list and piece bitfield. 3. Compare peer by peer and piece map cells with the bitfield.'
r['expected_result']='Measured: peer list and piece map equality. Pass: same peers (address, client name, flags), rates within one refresh interval of drift; piece map identical to the bitfield.'
note('TC-00694','Count fields (peers, seeds, uploaded, ratio, seeding time) stay with A-0390 in FR-050 (TC-00098 parity); this case now tests the peer list and piece map only.')
for i,row in (('TC-00670','A-0225'),('TC-00967','C-0209')):
    by[i]['related_feature_ids']+=', '+row; note(i,f'IR4-04: {row} added to scope (moved here from a P0 FR).')
o=io.StringIO(newline=''); w=csv.DictWriter(o,fieldnames=H,lineterminator=lt); w.writeheader(); w.writerows(rows)
open(F,'w',encoding='utf-8',newline='').write(o.getvalue()); print('ok',len(rows),repr(lt))
for i in ('TC-00670','TC-00967'): print(by[i]['related_feature_ids'],by[i]['priority'],by[i]['status'])
