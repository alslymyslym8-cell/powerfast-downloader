import csv,io,collections
T='/home/claude/project/BEYOND_ADM/04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv'
rows=list(csv.DictReader(open('/home/claude/work/r4/bak/Tier1_Evidence_Verification.csv',encoding='utf-8',newline='')))
H=list(rows[0].keys())
TAG='Correction round 4 (Verifier with PR, 2026-11-18): '
def add(r,s): r['correction_2026_11_18']=(r['correction_2026_11_18']+' | '+TAG+s).strip(' |')
log=collections.Counter()
# (1) IR4-03 / D-082
for r in rows:
    if r['evidence_class']=='D (static APK reading; repackaged source)':
        old=r['verification_result']; log['inadm_'+old]+=1
        r['verification_result']='INADMISSIBLE (D-082)'
        add(r,f'IR4-03, D-082 (1), D-079 (5): result was {old}; the only source is the third-party repackaged 1DM+ 20.0 APK, which is not admissible evidence. The row is a pointer to check on the genuine app (DT-002 or a genuine APK) and counts toward no verified, T0 or T1 status.')
# (2) IR4-04 stale records: (our_id, product prefix) -> (result, reason)
MR='merge review 2 link(s) re-checked against the current map (adm/fdm_merge_map.csv) and the APK delta rows; '
S={
('A-0136','ADM'):('CONFIRMED','ADM-0114, ADM-0449, ADM-0466 still linked and name duplicate-link handling; ADM-0490 (import Delete doubles) dropped. Result stands.'),
('A-0225','ADM'):('PARTIAL','ADM-0105 now linked to C-0132 only: ADM has a per-download "Only via Wi-Fi" flag, no per-download choice of mobile or roaming (adm_merge_review2.csv). The full feature is not in ADM 14.0.38.'),
('B-0625','ADM'):('PARTIAL','ADM-0105 now linked to C-0132 only: ADM has a per-download "Only via Wi-Fi" flag, no per-link mobile or roaming choice (adm_merge_review2.csv). The full feature is not in ADM 14.0.38.'),
('A-0392','ADM'):('PARTIAL','ADM-0137/0138/0143/0145/0146/0147 now linked to A-0390: ADM shows count rows (uploaded, ratio, seeding time, peers, seeds, leechers) in Properties; no peer list, client names or piece map in the delta.'),
('A-0395','ADM'):('PARTIAL','ADM-0519 now linked to handler rows (B-0006, B-0007, C-0439, C-0440): ADM registers as handler for .torrent and magnet; no user on/off switch in the delta.'),
('B-0579','ADM'):('PARTIAL','ADM-0034 now linked to C-0081/C-0082: ADM opens a finished file with the system chooser; no per-file-type default app in the delta.'),
('C-0018','ADM'):('CONFIRMED','ADM-0159, ADM-0335, ADM-0435 still linked (resuming property row, mark-if-not-resumable setting, capability message); ADM-0046 dropped. Result stands.'),
('C-0024','ADM'):('CONFIRMED','ADM-0438, ADM-0473, ADM-0474 still linked (waiting states); ADM-0284 dropped. Result stands.'),
('C-0062','ADM'):('NOT FOUND','ADM-0024/0025/0034 are context-menu Start/Stop/Open actions, now linked elsewhere; no delta row shows the tap-on-item gesture. Static reading cannot show a gesture; device check DT-001.'),
('C-0132','ADM'):('CONFIRMED','ADM-0105, ADM-0107, ADM-0268 still linked (per-download flags, after-finishing actions); ADM-0267 dropped. Result stands.'),
('C-0142','ADM'):('NOT FOUND','ADM-0247 is the per-download notification toggle (now C-0139/C-0148); no delta row names notification channels. Channel IDs not read; device check DT-001.'),
('C-0206','ADM'):('NOT FOUND','ADM-0321 is the light/dark theme setting (now C-0207); the delta has no row for the Material style. Web sources team1 S13/S33 remain the only support (not re-read here).'),
('C-0209','ADM'):('PARTIAL','ADM-0321 now linked to C-0207 (theme light/dark only) and ADM-0324 to C-0244 (list background colour). No pure-black theme option in 14.0.38; black only by setting background colours. The 12.3 changelog mention is an older version.'),
('C-0367','ADM'):('CONFIRMED','ADM-0200, ADM-0201, ADM-0264, ADM-0488 still linked (tips under a Warning title); ADM-0305 dropped. Result stands.'),
('C-0434','ADM'):('CONFIRMED','ADM-0478 (the long site-specific hint) still linked; ADM-0465 dropped. Result stands.'),
('C-0459','ADM'):('CONFIRMED','ADM-0516, ADM-0527 still linked (ACTION_START_ALL / ACTION_STOP_ALL, exported receivers); ADM-0006/0007 dropped. Result stands.'),
('C-0499','ADM'):('PARTIAL','ADM-0417 now linked to C-0484/C-0512 (Buy dialog). Its radio ids include radio_lifetime, so a one-time option exists; labels and prices are filled at run time and were not read. Price figures unverified (payment out of current scope).'),
('C-0505','ADM'):('PARTIAL','ADM-0418 now linked to C-0514; its fallback text names Google Play and AppGallery ("Google blocked ADM. Get update from AppGallery"). Amazon Appstore not in the delta.'),
('A-0070','FDM'):('NOT FOUND','FDM-0040 now linked to R-0009: FDM has a per-error-class on/off for auto-retry, not per-class wait times.'),
('A-0269','FDM'):('NOT FOUND','FDM-0197 is a fixed Chrome-Android User-Agent; no user choice between mobile and desktop.'),
('A-0240','FDM'):('CONFIRMED','FDM-0208 (HTTP/HTTPS) and FDM-0209 (FTP) still linked: per-protocol manual proxy fields; FDM-0207 dropped. Covers this product\'s part.'),
('ADM-0226','FDM'):('NOT FOUND','FDM-0163 is the system-assigned port choice (now A-0329); no accept-incoming-connections switch in the delta.'),
('A-0317','FDM'):('NOT FOUND','FDM-0166 is an editable predefined tracker list (now A-0316); no fetch from a URL.'),
('A-0364','FDM'):('NOT FOUND','FDM-0094 is the file tree at add time (now A-0343); path, category and start-state options of A-0364 not linked.'),
('A-0373','FDM'):('NOT FOUND','FDM-0064 starts/stops seeding only (now A-0380). Result stands.'),
('A-0479','FDM'):('NOT FOUND','FDM-0275 is a client relay through a vendor server (now A-0501), not authentication of a served RPC API.'),
('A-0501','FDM'):('CONFIRMED','FDM-0271, FDM-0274, FDM-0275 still linked (connect by ID, remote session, vendor relay); FDM-0276 dropped. Result stands.'),
('B-0088','FDM'):('PARTIAL','FDM-0110 now linked to C-0018: FDM warns at pause time ("can\'t be resumed after pausing"), not when the download is added.'),
('B-0026','FDM'):('NOT FOUND','FDM-0112 is a fixed manifest list of 967 extensions (now B-0003), not a user-editable list.'),
('B-0031','FDM'):('NOT FOUND','FDM-0083 only pre-fills the add page from the clipboard (now B-0037); no foreground clipboard check.'),
('B-0366','FDM'):('NOT FOUND','FDM-0057/0151 are the general Convert-to-MP4 action (now B-0527), not HLS TS-to-MP4 remux.'),
('B-0316','FDM'):('NOT FOUND','FDM-0096 is a checkbox list of added links (now B-0100), not per-entry playlist editing.'),
('B-0561','FDM'):('NOT FOUND','FDM-0223 is an automatic switch (now C-0302), not a manual clean-up tool.'),
('B-0599','FDM'):('NOT FOUND','FDM-0219 is launch at boot (now C-0322); no evidence the scheduler survives a reboot.'),
('C-0047','FDM'):('CONFIRMED','FDM-0075 (files tab tree) still linked; FDM-0042/0077 dropped. Result stands.'),
('C-0071','FDM'):('PARTIAL','FDM-0023 (Classic UI floating + button) still linked; no off switch in the delta; FDM-0022 dropped.'),
('C-0025','FDM'):('NOT FOUND','FDM-0074 lists host, port and connection count (now C-0093), not per-part state.'),
('C-0193','FDM'):('NOT FOUND','FDM-0236 shows a fixed text (now C-0136); no user choice of statistics.'),
('C-0235','FDM'):('NOT FOUND','FDM-0250 is shipped translation files (now C-0236). Result stands.'),
('C-0367','FDM'):('NOT FOUND','FDM-0183/0211 are input validation messages, not static tips; no current link.'),
('C-0369','FDM'):('CONFIRMED','FDM-0279 (permission set) still linked; FDM-0235 dropped. Result stands.'),
('C-0387','FDM'):('NOT FOUND','FDM-0278 (telemetry endpoint) still linked but shows no opt-in/out switch; FDM-0277 dropped. Result stands.'),
('C-0428','FDM'):('CONFIRMED','FDM-0269 (crash reporter) still linked; FDM-0266 dropped. Result stands.'),
}
seen=set()
for r in rows:
    k=(r['our_id'],r['product'][:3])
    if k in S:
        res,why=S[k]; old=r['verification_result']; seen.add(k)
        r['verification_result']=res
        if res!='CONFIRMED' and r['confidence']=='Medium' and res=='NOT FOUND': pass
        add(r,f'IR4-04 re-check: {MR}{why} (was {old}).')
        log[f'stale {old}->{res}']+=1
assert seen==set(S), set(S)-seen
# Direct reads of ADM sources for the three P0 T0 rows with no APK ID
D={
'A-0275':dict(verification_result='CONFIRMED',evidence_class='D (static APK reading)',confidence='Medium',verification_basis='DIRECT: source read by the Verifier on 2026-11-18',
  source_url='file:/home/claude/apk_out/strings_default.xml#s395 ; file:/home/claude/research/adm_apk_delta.csv#ADM-0117',
  location_in_source='strings_default.xml s395: "If the program detects, that the link is a web-page, you will be prompted to open it in ADM Browser. Perhaps for downloading from this site requires registration in ADM Browser." (ADM-0117); clear cookies s816 (ADM-0363); intent extras carry Cookie header (ADM-0517, inferred)',
  why='was NOT FOUND on the store listing and site; the extracted ADM 14.0.38 strings (read only, nothing executed) state that a site may need registration (sign-in) in ADM Browser before download. The cookie hand-over itself is not shown by static reading (DT-001).'),
'A-0012':dict(verification_result='LIKELY',evidence_class='D',confidence='Low',verification_basis='DIRECT: source read by the Verifier on 2026-11-18',
  source_url='https://www.tapscape.com/?p=66828 ; https://www.afd-techtalk.com/advanced-download-manager/',
  location_in_source='tapscape (16 Dec 2015, ADM 5.0.9): "The parts are combined by the app before the final file is made available to the user." afd-techtalk (12 Dec 2016, modified 21 Apr 2025): "After all the pieces have landed on your phone, it then merges them into one complete download!"',
  why='was NOT FOUND on the listing and site; two third-party articles (team1 S33, S24) describe merging in old versions (5.0.9, 2016). ADM 14.0.38 has no string for it and pre-allocates an empty file (ADM-0184), which may mean in-place writing. Class D, Low: cannot by itself establish T0 (D-079 (2) principle).'),
'C-0112':dict(verification_result='LIKELY',evidence_class='D',confidence='Low',verification_basis='DIRECT: source read by the Verifier on 2026-11-18',
  source_url='https://www.tapscape.com/?p=66828',
  location_in_source='tapscape (16 Dec 2015, ADM 5.0.9): parts "visually depicted in the progress bar". afd-techtalk (team1 S24) does not mention it.',
  why='was NOT FOUND on the listing, site and 12.3 description; one third-party article on ADM 5.0.9 (2015) only; no string or delta row in ADM 14.0.38. Class D, Low: cannot by itself establish T0.'),
}
for r in rows:
    if r['product'].startswith('ADM') and r['our_id'] in D:
        d=dict(D[r['our_id']]); why=d.pop('why'); old=(r['verification_result'],r['evidence_class'],r['source_url'])
        r.update(d); r['application_version']=r['application_version']
        add(r,f'IR4-04 (c)/(d): {why} Previous: result {old[0]}, class {old[1]}, source {old[2]}.')
        log['direct '+r['our_id']]+=1
o=io.StringIO(newline=''); w=csv.DictWriter(o,fieldnames=H,lineterminator='\r\n'); w.writeheader(); w.writerows(rows)
open(T,'w',encoding='utf-8',newline='').write(o.getvalue())
print(dict(log)); print(collections.Counter(r['verification_result'] for r in rows).most_common(8))
