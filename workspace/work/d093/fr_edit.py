import re,shutil
P='/home/claude/project/BEYOND_ADM/08_PRODUCT_REQUIREMENTS/Functional_Requirements.md'
shutil.copy(P,'/home/claude/work/d093/FR.before_d093.md')
t=open(P,encoding='utf-8').read()
D='(Board ruling D-093 (2026-11-19))'
def blk(fid):
    m=re.search(r'^#### '+fid+r' — .*?(?=^#{2,4} )',t,re.S|re.M); assert m,fid; return m
def sub_in(fid,old,new,count=1):
    global t
    m=blk(fid); b=m.group(0); assert b.count(old)==count,(fid,old[:60],b.count(old))
    b2=b.replace(old,new); t=t[:m.start()]+b2+t[m.end():]
def add_crit(fid,line):
    # insert before the Test reference line
    sub_in(fid,'- **Test reference:**',f'  - {line}\n- **Test reference:**')
def add_tc(fid,tcs,note):
    m=blk(fid); b=m.group(0)
    mm=re.search(r'(- \*\*Test reference:\*\* )(.*?)( \(`Test_Case_Inventory_staging\.csv`.*)',b)
    assert mm,fid
    line=mm.group(0)
    newline=mm.group(1)+mm.group(2)+', '+', '.join(tcs)+mm.group(3)+f' {D}: {note}'
    sub_in(fid,line,newline)
def drop_tc(fid,tc,note):
    m=blk(fid); b=m.group(0)
    mm=re.search(r'(- \*\*Test reference:\*\* )(.*?)( \(`Test_Case_Inventory_staging\.csv`.*)',b)
    ids=[x.strip() for x in mm.group(2).split(',')]; assert tc in ids
    ids.remove(tc)
    sub_in(fid,mm.group(0),mm.group(1)+', '.join(ids)+mm.group(3)+f' {D}: {note}')

# F-13 tag lines and mis-mapping
for f in ('FR-004','FR-166'):
    sub_in(f,'Essential safety (§24) applies to rows in this group: Authentication compatibility; File integrity verification.','Essential safety (§24) applies to rows in this group: File integrity verification. (Board ruling D-093 (2026-11-19), BD-06 F-13: "Authentication compatibility" removed — no authentication behaviour in these rows.)')
    drop_tc(f,'TC-00266','dropped TC-00266 (safe-extraction suite, mis-mapped; RETIRED, BD-06 F-13).')
sub_in('FR-168','Essential safety (§24) applies to rows in this group: Secure credential storage.','Essential safety (§24) applies to rows in this group: Safe archive extraction; Secure credential storage (archive passwords). (Board ruling D-093 (2026-11-19), BD-06 F-13: tag line corrected.)')
add_crit('FR-168',f'{D} (BD-06 F-11) Extraction stops at the default limits of System_Architecture §9.3 (expanded size, entry count, compression ratio, nesting depth, directory depth, free-space margin), deletes the partial output and explains which limit was reached; the user can raise a limit for one archive after a warning. Fixtures AX-01…AX-14 (Testing_QA_Plan §6.5.1).')
add_crit('FR-170',f'{D} (BD-06 F-12) A template or sub-directory rule whose fields expand to "..", an absolute path or a separator never places a file outside the target folder; the shared sanitiser (System_Architecture §9.5) applies (TC-00852 step 3).')
# F-2 A-2, A-3
add_crit('FR-040',f'{D} (BD-06 F-2; UA-4 proposal A-2) A cookie-file export falls under rule CR-1: without the "include passwords" opt-in it holds no cookie values; with it, the values are encrypted under the export password (cookies are credentials under NFR-SAF-01).')
add_tc('FR-040',[],'TC-00673 extended with the A-2 export step.') if False else None
add_crit('FR-041',f'{D} (BD-06 F-2; UA-4 proposal A-3) netrc files and credentials embedded in URLs are imported into the vault; the app keeps no plain-text credential file.')
add_tc('FR-041',['TC-01143'],'added TC-01143 (NFR-SAF-03 R2 part; first specific case for this FR, BD-06 G3-4).')
# F-3 certificate rule
sub_in('FR-273',"  - 'Ignore SSL certificate errors' exists only per task or per site, explicit, with a warning and a log entry, never as a global switch (NFR-SAF-02); the certificate details view shows the chain; a custom CA or client certificate applies only to its hosts.",
 "  - 'Ignore SSL certificate errors' (C-0391) follows the single certificate rule of Board ruling D-093 (1): from R1a only 'allow this server once', for one download, with a warning naming the problem, recorded on the Source row (System_Architecture §9.2); from R2 also the per-site exception of S-0102 (FR-141), only as an explicit opt-in that shows the SHA-256 fingerprint before it is stored, bound to host and fingerprint, listed and removable in Settings; never a global switch (NFR-SAF-02). The certificate details view shows the chain; a custom CA or client certificate applies only to its hosts. (D-093 (1) replaced: \"exists only per task or per site, explicit, with a warning and a log entry, never as a global switch\".)")
sub_in('FR-141','  - [S-0102] (Board ruling D-091 (2026-11-18)) Choosing "continue" on the certificate-error dialog (ADM-0399) stores an exception',
 '  - [S-0102] (Board ruling D-091 (2026-11-18); scope per Board ruling D-093 (1), 2026-11-19: the default choice on the dialog is "allow once" and stores nothing; the per-site exception is a separate explicit opt-in that shows the SHA-256 fingerprint before storing) Choosing the opt-in "remember for this site" on the certificate-error dialog (ADM-0399) stores an exception')
# F-9 RTF-0006
add_crit('FR-294',f'[C-0473, C-0475] {D} (BD-06 F-9; RTF-0006 in the D-085 form) Before the installer is opened, the updater compares the signing certificate of the downloaded APK with that of the installed copy and refuses a mismatch with a plain message; the platform signer rule is the second check. No signature check of other apps and no judgement of other software (D-083 (1), D-085). Tested by TC-00567.')
add_tc('FR-294',['TC-00567'],'added TC-00567 (NFR-COMP-06 / RTF-0006 case; it already named FR-294).')
# D-093 (2) containment, P0 R1a
add_crit('FR-246',f'[C-0283] {D} (2), P0, release blocker) Containment of inbound file names: a name taken from Content-Disposition (filename and filename*), the URL path, a redirect target or another app\'s intent never places a file outside the target folder. Names containing "../" or "..\\\\", encoded separators, absolute paths, drive letters, reserved device names (CON, NUL, AUX, COM1, LPT1) or control characters are reduced by the shared sanitiser (System_Architecture §9.5) to a name inside the target; collisions get a new name and never overwrite. The same sanitiser serves torrent file lists (FR-046, R1b) and Metalink names (FR-027, R3). 0 writes outside the target in 100% of fixtures AN-01…AN-12 (Testing_QA_Plan §6.5.1; NFR-SAF-06).')
add_tc('FR-246',['TC-01147'],'added TC-01147 (release-blocking R1a containment case required by D-093 (2)).')
add_crit('FR-046',f'[A-0293] {D} (2)) The file list of an added torrent (file or magnet) is passed through the shared name sanitiser before anything is written: paths with "..", absolute paths, reserved names or separators inside a name stay inside the save folder; 0 writes outside it in 100% of the crafted test torrents.')
add_tc('FR-046',['TC-01148'],'added TC-01148 (R1b part of the D-093 (2) containment requirement).')
add_crit('FR-027',f'[A-0178] {D} (2)) File names taken from a Metalink go through the shared name sanitiser: 0 writes outside the target folder in 100% of crafted Metalink fixtures.')
add_tc('FR-027',['TC-01149'],'added TC-01149 (R3 part of the D-093 (2) containment requirement).')
# F-8 private folders, F-5 R4 cloud, F-1 vault
add_tc('FR-255',['TC-01146'],'added TC-01146 (NFR-SAF-04: private folders kept out of the gallery; tests criterion 1).')
add_tc('FR-066',['TC-01144'],'added TC-01144 (NFR-SAF-03 R4 part: cloud OAuth tokens; tests criterion 1).')
add_tc('FR-271',['TC-01150'],'added TC-01150 (NFR-SAF-01 R2 part: locked vault and vault export; tests criterion 1).')

# F-14
def f14(fid,old,new):
    sub_in(fid,old,new)
f14('FR-346','  - [N-108] (GIP C-8, §5 field 10) Packs with invalid signature refused in 100% of fixtures; packs pass between phones offline',
 '  - [N-108] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14, to the D-083 (1)/D-085 form) A rule pack is accepted only when its SHA-256 matches the value published with it and, where the pack is an APK, it carries the same signing key as the installed copy; the user confirms each install; a mismatch is refused in 100% of fixtures; packs pass between phones offline. DEFERRED (§25): a signing chain for community packs (System_Architecture §9.7 item 4); recorded, not deleted; only the sponsor can reinstate it. Previous text: "Packs with invalid signature refused in 100% of fixtures; packs pass between phones offline".')
f14('FR-346','  - [N-110] (GIP C-8, §5 field 10) Updates fetched from each channel verify against the signed manifest; a tampered channel file is refused in 100% of tests',
 '  - [N-110] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14) An update fetched from any channel is installed only when the APK\'s SHA-256 matches the value in the update manifest and the APK carries the same signing key as the installed copy (RTF-0006, D-085); the user confirms; a tampered channel file is refused in 100% of tests. DEFERRED (§25): verification against a signed manifest (System_Architecture §9.7 item 5; OD-4); recorded, not deleted; only the sponsor can reinstate it. Previous text: "Updates fetched from each channel verify against the signed manifest; a tampered channel file is refused in 100% of tests".')
f14('FR-346','  - [N-112] (GIP C-8, §5 field 10) Served packs and updates verify on receiving phones in 100% of tests',
 '  - [N-112] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14) Packs and updates served by a neighbour are checked on the receiving phone by SHA-256 match and the same-key rule above, and installed only after the user confirms, in 100% of tests. DEFERRED (§25): any signing chain beyond the same-key rule; recorded, not deleted. Previous text: "Served packs and updates verify on receiving phones in 100% of tests".')
f14('FR-338','  - [N-045] (GIP C-8, §5 field 10) Packs with invalid signature refused in 100% of fixtures; a pack cannot contact undeclared hosts (100% blocked in tests); per-pack data cap enforced within 1 MB',
 '  - [N-045] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14) A resolver pack is accepted only when its SHA-256 matches the published value and, for an update of an installed pack, it carries the same signing key; the user confirms; mismatches are refused in 100% of fixtures; per-pack data cap enforced within 1 MB. DEFERRED (§25): the declared-host restriction "a pack cannot contact undeclared hosts" (System_Architecture §9.7 item 3) and a signed pack repository (item 4); recorded, not deleted; only the sponsor can reinstate them. Previous text: "Packs with invalid signature refused in 100% of fixtures; a pack cannot contact undeclared hosts (100% blocked in tests); per-pack data cap enforced within 1 MB".')
f14('FR-344','  - [N-095] (GIP C-8, §5 field 10) A token with add-only scope cannot read or control (100% of API tests); data cap enforced within 1 MB; revocation effective within 5 s',
 '  - [N-095] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14) A token\'s data cap is enforced within 1 MB and revocation is effective within 5 s; tokens are stored per NFR-SAF-01. DEFERRED (§25): separate add-only token scope (System_Architecture §9.7 item 7); recorded, not deleted; only the sponsor can reinstate it. Previous text: "A token with add-only scope cannot read or control (100% of API tests); data cap enforced within 1 MB; revocation effective within 5 s".')
f14('FR-344','  - [N-097] (GIP C-8, §5 field 10) Scripts cannot exceed declared hosts, time, memory or data limits (100% of limit tests)',
 '  - [N-097] (GIP C-8, §5 field 10; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14) Scripts cannot exceed their time, memory or data limits (100% of limit tests; stability limits of the `:sandbox` process, OD-2). DEFERRED (§25): capability grants and the declared-host restriction (System_Architecture §9.7 item 3); recorded, not deleted; only the sponsor can reinstate them. Previous text: "Scripts cannot exceed declared hosts, time, memory or data limits (100% of limit tests)".')
f14('FR-144','  - Self-update of the extractor and its runtime packages installs only signed packs and can roll back to the previous version; a broken pack never stops plain HTTP downloads.',
 '  - Self-update of the extractor and its runtime packages (reworded by Board ruling D-093 (2026-11-19), BD-06 F-14, to the D-083 (1)/D-085 form) installs a pack APK only when its SHA-256 matches the published value and it carries the same signing key as the installed pack, and a runtime package only when its SHA-256 matches the published value; the user confirms; it can roll back to the previous version; a broken pack never stops plain HTTP downloads. DEFERRED (§25): offline-key-signed post-install updates of the pack\'s Python files (System_Architecture §9.7 item 4); recorded, not deleted; only the sponsor can reinstate them. Previous text: "installs only signed packs and can roll back to the previous version; a broken pack never stops plain HTTP downloads".')
f14('FR-099','the list is updated with signed packs (N-109 channel) and the user can see why capture is off on that site.',
 'the list is updated through the pack channel and accepted only when its SHA-256 matches the published value (D-083 (1) form; reworded by Board ruling D-093 (2026-11-19), BD-06 F-14), and the user can see why capture is off on that site. DEFERRED (§25): signed-pack verification of the list (N-109 channel signing); recorded, not deleted. Previous text: "the list is updated with signed packs (N-109 channel)".')
open(P,'w',encoding='utf-8').write(t)
print('ok')
