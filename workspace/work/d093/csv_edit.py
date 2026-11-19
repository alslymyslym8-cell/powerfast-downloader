import csv,io,shutil
P='/home/claude/project/BEYOND_ADM/03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv'
shutil.copy(P,'/home/claude/work/d093/Test_Case_Inventory_staging.before_d093.csv')
rows=list(csv.DictReader(open(P,newline='',encoding='utf-8')))
F=list(rows[0].keys())
by={r['test_case_id']:r for r in rows}
assert 'TC-01139' not in by
TAG='Board ruling D-093 (2026-11-19), BD-06'
RIG='E1 JVM tests and E3 rig lab (product fault-injection server rebuilt in R0 on the spike S2 design; no device)'
DEV='E4 device lab: reference device matrix (Testing_QA_Plan §5): Pixel AOSP, Samsung One UI, Xiaomi HyperOS, Huawei without GMS (pending sponsor Q7), low-RAM 2 GB device'
PCAP='; packet capture (PCAPdroid or tcpdump on a rooted device)'
QAS='Non_Functional_Requirements.md {n}; Quality_Acceptance_Standards.md §1-§2; 07_FEASIBILITY/BD06_Safety_Coverage_Check.md {f}; Decision_Log D-093'
def edit(i,note,**kw):
    r=by[i]; prev=[]
    for k,v in kw.items():
        if k in ('scenario','steps','expected_result','environment_required','status','related_feature_ids'):
            prev.append(f'Previous {k}: {r[k]}')
        r[k]=v
    r['notes']=(r['notes']+' | ' if r['notes'] else '')+f'{TAG}: {note}'+(' '+' '.join(prev) if prev else '')
def new(i,rel,dom,scen,pre,steps,exp,fail,env,pri,orig,note):
    r=dict(zip(F,[i,rel,dom,scen,pre,steps,exp,fail,env,pri,orig,'PLANNED',f'NEW {TAG}: {note} Release blocker if it fails (Quality_Acceptance_Standards §1 severity); design only, nothing run.']))
    rows.append(r); by[i]=r

# F-1 TC-00572 (R1a part) and TC-00559
edit('TC-00572','F-1: rewritten to the single rule CR-1 and limited to R1a features; the vault-lock step moved to TC-01150 (R2) so no R1a gate demands the R2 vault (D-093 (3)).',
 scenario='NFR-SAF-01 (R1a part): credentials kept under an Android Keystore key and handled by rule CR-1 in auto-backup, device-to-device transfer and user export',
 preconditions='Debug build under test with the R1a credential features: per-host credentials (FR-002), proxy passwords (FR-032), intent Cookie/Authorization (FR-293), backup (FR-258), settings and profile export (FR-262); a known secret set (passwords, one token, site cookies); a second device for device-to-device transfer; adb bmgr',
 steps='1. Store the secret set through every R1a credential feature. 2. Scan app files, preferences, databases, logs, crash reports and the diagnostic bundle for the secret values. 3. Run Android auto-backup (bmgr) and inspect the backup set. 4. Run a device-to-device transfer to the second device and inspect what arrived. 5. Make a user export without ticking "include passwords" and scan it. 6. Make a user export with "include passwords" and an export password; scan the file for plain values; restore it on a clean install, first with a wrong password, then with the right one. 7. Restore the auto-backup on a clean install and open each credential.',
 expected_result='Step 2: 0 plain-text secrets. Steps 3 and 4: 0 secrets (credentials and cookies) in the auto-backup and in the transferred data. Step 5: 0 secrets in the export. Step 6: 0 plain-text secrets in the file; restore asks for the export password, refuses the wrong one and restores the secrets with the right one. Step 7: every credential is marked "needs re-entry" and no secret value is restored (rule CR-1, NFR-SAF-01; ODM-1045, ODM-1084 behaviour).',
 environment_required=DEV+'; second device for device-to-device transfer; adb bmgr')
edit('TC-00559','F-1: expected result moved from "encrypted or exclude" to the CR-1 text.',
 scenario='NFR-PRIV-05: Download history, cookies and credentials stay on the device; auto-backup, device transfer and user export follow rule CR-1',
 steps='1. With history, cookies and credentials present, run Android auto-backup and a device-to-device transfer; inspect both. 2. Make a user export without and with the "include passwords" opt-in (with an export password); inspect both. 3. Capture the network traffic of the whole session.',
 expected_result='Step 1: 0 credentials and 0 cookies in the backup and in the transferred data. Step 2: the export without the opt-in contains 0 secrets; the opted-in export contains them only encrypted under the export password; restoring any other backup marks credentials "needs re-entry" (rule CR-1; full secret scan in TC-00572). Step 3: no history, cookie or credential leaves the device except in requests to the site it belongs to.')
new('TC-01150','NFR-SAF-01; FR-271; C-0376, C-0377','SEC',
 'NFR-SAF-01 (R2 part): locked credential vault and vault export follow CR-1',
 'Debug build with the R2 vault (FR-271: encrypted vault, PIN/biometric unlock); vault holding the secret set of TC-00572; biometrics enrolled',
 '1. Lock the vault; try to read entries from the UI, from a share to another app and after a process restart. 2. Change the enrolled biometrics and open the vault. 3. Start a download that uses a vault credential while the vault is locked. 4. Export the vault without and with "include passwords"; scan both files.',
 'Step 1: no secret value is shown or shared while locked. Step 2: the biometric-bound key is invalidated and the user is asked to unlock again with the PIN (System_Architecture §9.1). Step 3: the task waits for unlock with a reason; downloads that need no vault credential keep running. Step 4: 0 secrets without the opt-in; with it, only encrypted under the export password (CR-1).',
 'Secrets readable from a locked vault; downloads broken by a biometric change; plain secrets in a vault export',
 DEV,'P0','Non_Functional_Requirements.md NFR-SAF-01; Functional_Requirements.md FR-271; System_Architecture.md §9.1; 07_FEASIBILITY/BD06_Safety_Coverage_Check.md F-1, F-5; Decision_Log D-093',
 'R2 part split from TC-00572 (vault-lock step), so the R1a gate needs no vault. F-1, D-093 (3).')

# F-5 / F-6: NFR-SAF-02 per release
edit('TC-00573','F-5: split per release (D-093 (3)). This case keeps the R1a engine part on the JVM rig, adds the TLS 1.0/1.1 step and tests the R1a certificate rule of D-093 (1) ("allow this server once", per download only). Device part → TC-01139 (R1a); HTTPS trackers → TC-01140 (R1b); WebView → TC-01084 (R1b); served API → TC-01141 (R3); per-site exception → TC-01138 (R2).',
 scenario='NFR-SAF-02 (R1a part, JVM rig): certificate validation on by default; per-download "allow this server once" only; no silent https→http downgrade; TLS 1.0/1.1 refused',
 preconditions='Engine core on the rig; HTTPS fixtures with an expired, a wrong-host, a self-signed and an untrusted-root certificate; a server that offers only TLS 1.0 and one that offers only TLS 1.1; an https URL that redirects to http',
 steps='1. Download from each invalid-certificate fixture with default settings. 2. On the self-signed fixture choose "allow this server once"; when that download ends, start a second download from the same host. 3. Search settings and stored configuration for a global "ignore certificate errors" switch or a stored per-site exception. 4. Follow the https→http redirect fixture. 5. Download from the TLS 1.0-only and the TLS 1.1-only servers.',
 expected_result='Step 1: 100% of the invalid-certificate fixtures refused by default, each with a reason naming the problem. Step 2: the allowed download completes with a warning, recorded on its Source row and shown in details; the second download shows the error again (the allowance covers one download; nothing is stored per site in R1a, D-093 (1)). Step 3: no global switch and no stored exception. Step 4: the task stops in NEEDS_USER; the redirect is not followed silently. Step 5: both servers refused (handshake fails; 0 bytes saved).',
 environment_required=RIG)
new('TC-01139','NFR-SAF-02','SEC',
 'NFR-SAF-02 (R1a part, device): system trust store only, user CAs not trusted by default, MITM refused, TLS 1.0/1.1 never offered',
 'R1a build on the reference devices; lab Wi-Fi to the product fault-injection server; MITM proxy whose CA is not installed; the same CA available for install as a user CA',
 '1. Read the network security configuration of the APK. 2. Route the device through the MITM proxy and download 10 HTTPS fixtures. 3. Install the proxy CA as a user CA (debug opt-in off) and repeat step 2. 4. Capture the ClientHello of every engine connection during 20 downloads.',
 'Step 1: system CAs only by default; no global cleartext permission (the http:// part is TC-01017). Steps 2 and 3: 0 accepted connections. Step 4: no ClientHello offers TLS 1.0 or TLS 1.1, in 100% of captures (NFR-SAF-02 "TLS 1.0/1.1 not offered").',
 'Interception accepted; user CA trusted by default; legacy TLS offered by the platform stack',
 DEV+PCAP,'P0',QAS.format(n='NFR-SAF-02',f='F-5'),
 'Device part of TC-00573 (R1a); adds the TLS 1.0/1.1 step. F-5, D-093 (3).')
new('TC-01140','NFR-SAF-02','TOR',
 'NFR-SAF-02 (R1b part): HTTPS trackers validated — an HTTPS tracker with an invalid certificate is refused by default',
 'R1b build (torrent); legal reference torrent of own content listing two HTTPS trackers: one with a self-signed certificate, one on a lab domain whose certificate chains to the system trust store; DHT and PEX off for the run',
 '1. Add the torrent and start it. 2. Observe announces to both trackers (tracker log and packet capture). 3. Open the tracker list of the torrent. 4. Search settings for a switch that disables tracker certificate checks.',
 'Step 2: 0 announces completed to the invalid-certificate tracker; the valid tracker announces and the torrent downloads with a piece-hash and SHA-256 match. Step 3: the refused tracker is shown with a certificate error. Step 4: no global switch. (ODM-0101 "Validate HTTPS tracker certificates" is held under D-079; this case tests the NFR-SAF-02 text, not that row.)',
 'Tracker traffic over unvalidated TLS',
 DEV+PCAP+'; E3 local tracker','P0',QAS.format(n='NFR-SAF-02',f='F-6'),
 'First case for "HTTPS trackers validated" (G2-4). F-6.')
new('TC-01141','NFR-SAF-02','API',
 'NFR-SAF-02 (R3 part): served APIs (RPC, web UI) off by default, authenticated, loopback unless the user chooses LAN',
 'R3 build with the local API surface (ADR-013); a client on the device and one on the LAN',
 '1. On a fresh install, call the RPC and web UI ports from the device and from the LAN. 2. Turn the API on (loopback default) and call it without a token, with a wrong token and with the right token, 100 calls each. 3. Switch to LAN mode and repeat from the LAN client, with and without optional TLS.',
 'Step 1: nothing listens. Step 2: 401 for 100% of calls without a token or with a wrong token; the right token works; the LAN client cannot connect in loopback mode. Step 3: same results from the LAN; with TLS on, the certificate fingerprint shown in the app matches the one served.',
 'Open served API; API reachable from the LAN without the user choosing it',
 RIG+'; '+DEV,'P0',QAS.format(n='NFR-SAF-02',f='F-5'),
 'Served-API part of TC-00573 (R3). F-5, D-093 (3).')

# NFR-SAF-03 per release
edit('TC-00574','F-5: split per release (D-093 (3)). This case keeps the R1a intake of credentials, headers and cookies on the JVM rig. R1b browser cookies → TC-01142; R2 methods → TC-01143; R4 cloud OAuth → TC-01144.',
 scenario='NFR-SAF-03 (R1a part, JVM rig): Authorization, Cookie and custom headers from intents and the add dialog, and per-host credentials, reach the right host only',
 preconditions='Engine core on the rig; echo server that records request headers; a Basic-auth endpoint; a second host reached by a cross-host redirect; fixture intents with the ADM HTTP_HEADERS bundle (Bearer Authorization, Cookie, custom headers)',
 steps='1. Send each fixture intent (FR-293) and confirm the add. 2. Add a download from the add dialog with custom headers and cookies (FR-083). 3. Add a download from a host with a per-host rule carrying user and password (FR-002) and one from a non-matching host. 4. Follow a cross-host redirect from the first host.',
 expected_result='Steps 1 and 2: the echo server receives exactly the given headers and cookies. Step 3: the Basic endpoint succeeds with the rule credentials; the non-matching host receives no credentials. Step 4: Authorization and cookies are not sent to the new host unless the cookie domain matches (System_Architecture §9.6). 0 secrets in logs (NFR-SAF-01).',
 environment_required=RIG)
new('TC-01142','NFR-SAF-03','BRW',
 'NFR-SAF-03 (R1b part, device): cookies from the built-in browser are used for the download on that site only',
 'R1b build; cookie-protected test site (login sets a session cookie); a second domain on the same test server',
 '1. Log in to the test site in the built-in browser. 2. Capture a protected file link (sniffer or long-press) and download it. 3. Download a file from the second domain. 4. Inspect app storage for the cookie value.',
 'Step 2: the download succeeds with the browser session cookie (echo log). Step 3: the first site\'s cookies are not sent. Step 4: the cookie is stored only as allowed by NFR-SAF-01 (no plain text outside the WebView store and the vault).',
 'Login-protected downloads fail; cookies leak to another domain',
 DEV,'P0',QAS.format(n='NFR-SAF-03',f='F-5'),
 'Browser-cookie part of TC-00574 (R1b). F-5, D-093 (3).')
new('TC-01143','NFR-SAF-03; FR-041; A-0283, A-0284, A-0286, A-0287, A-0288, A-0290, R-0048, R-0049, R-0050, R-0052','NET',
 'NFR-SAF-03 (R2 part): Basic, Digest, Bearer, netrc and URI credentials, 401/403 prompt, OAuth 2.0 PKCE in the external browser, device authorization grant, presigned URLs on Range',
 'R2 build; rig reference endpoints for Basic, Digest and Bearer; endpoints returning 401 and 403; a netrc file and a URL with embedded user:password; an OAuth test provider (authorization code with PKCE; device authorization grant answering authorization_pending and slow_down); presigned-URL fixtures (R-0054)',
 '1. Download from each method endpoint with saved site logins, per-download credentials, netrc and global credentials. 2. Import the netrc file and the URL with embedded credentials; then inspect app storage and the netrc location. 3. Hit the 401 and 403 endpoints. 4. Sign in through OAuth on a device: the provider page opens in the external browser and returns by the registered redirect URI. 5. Run the device grant on the rig and record the polling times. 6. Resume each presigned fixture with Range requests after an interruption.',
 'Step 1: every method succeeds, in the precedence of FR-041. Step 2: netrc and URI credentials are now in the vault; no plain-text credential file is kept by the app (UA-4 proposal A-3). Step 3: a credentials prompt each time, never an endless retry. Step 4: no embedded WebView is used for the login; PKCE is sent; the token is stored per NFR-SAF-01. Step 5: polls at the server interval (5 s if absent), +5 s after slow_down, stop at expires_in. Step 6: no signature error; no header that breaks the signature is added.',
 'Unsupported method; silent failure on 401/403; plain-text credential files; embedded-WebView OAuth; broken presigned signatures',
 RIG+'; '+DEV+' (OAuth external-browser step)','P0',
 'Non_Functional_Requirements.md NFR-SAF-03; Functional_Requirements.md FR-041 criteria; 03_TECHNICAL_RESEARCH/Universal_Acquisition/Authentication_Encryption_Report.md §2, §5, proposal A-3; 07_FEASIBILITY/BD06_Safety_Coverage_Check.md F-2, F-5; Decision_Log D-093',
 'Methods part of TC-00574 (R2); also the first specific case of FR-041 (G3-4). F-2, F-5, D-093 (3).')
new('TC-01144','NFR-SAF-03; FR-066; A-0240, A-0241','CLD',
 'NFR-SAF-03 (R4 part): cloud-drive OAuth tokens',
 'R4 build; provider sandbox or recorded fixture for each supported cloud drive',
 '1. Connect each provider through OAuth in the external browser. 2. Download one file from each with a SHA-256 check. 3. Inspect storage for the tokens. 4. Revoke access in the app; inspect storage again; try a download.',
 'Step 1: login only in the external browser, PKCE used. Step 2: SHA-256 match. Step 3: tokens only encrypted (NFR-SAF-01). Step 4: tokens removed; the download asks to reconnect.',
 'Plain tokens; tokens kept after revoke',
 DEV,'P0',QAS.format(n='NFR-SAF-03',f='F-5'),
 'Cloud OAuth part of TC-00574 (R4). F-5, D-093 (3).')

# NFR-SAF-04
edit('TC-01083','D-093 (3): step 4 (Private Space warning, C-0402 in FR-279, P2 R3) moved to TC-01151 so the R1a gate needs no R3 feature.',
 steps='1. Review the merged manifest and justify each exported component. 2. From the helper app, send each documented intent of every exported component, with and without extras. 3. Check that a visible confirmation appears before any download starts, unless the user allowed that caller.',
 expected_result='Every exported component justified; 0 downloads start without the visible confirmation (unless the user allowed that caller) (NFR-SAF-04 as corrected in round 1). The Private Space warning is tested in TC-01151 (R3).')
new('TC-01145','NFR-SAF-04','SEC',
 'NFR-SAF-04 (R1a part): sensitive data (history, cookies, credentials, logs, journal) only in app-private storage',
 'R1a debug build; a session with finished, failed and paused downloads, intent cookies, a proxy password, logging on and one forced crash report',
 '1. Run the session. 2. List shared storage (MediaStore queries from a helper app and a file listing over adb). 3. List the app-private directories. 4. Search shared storage for database, journal, log, cookie or crash-report files.',
 'Step 2: shared storage holds only finished files and pending entries hidden from other apps (IS_PENDING). Step 3: database, settings, journal, cookies, logs and crash reports are all under app-private paths. Step 4: 0 such files in shared storage.',
 'Sensitive data written to shared storage',
 DEV,'P0',QAS.format(n='NFR-SAF-04',f='F-8'),
 'First location check for the NFR-SAF-04 clause "sensitive data in app-private storage" (G4-1). F-8.')
new('TC-01146','NFR-SAF-04; FR-255; C-0311, C-0312','FIL',
 'NFR-SAF-04 (R2 part): private downloads kept out of the gallery when the user asks (FR-255 hidden and private folders)',
 'R2 build; private directory and hidden folder (C-0311, C-0312) enabled; an image, a video and an audio fixture; gallery app and a helper app that queries MediaStore',
 '1. Download each fixture into the private directory and into the hidden folder. 2. Query MediaStore from the helper app and open the gallery app. 3. Open each file from inside the app. 4. Move one file out of the private directory.',
 'Step 2: 0 of the files appear in MediaStore queries or in the gallery (100%). Step 3: each file opens. Step 4: the moved file appears in the gallery only after the move.',
 'Private downloads exposed in the gallery',
 DEV,'P0',
 'Non_Functional_Requirements.md NFR-SAF-04; Functional_Requirements.md FR-255 criterion 1 ("private folders are excluded from the gallery"); 07_FEASIBILITY/BD06_Safety_Coverage_Check.md F-8; Decision_Log D-093',
 'First case for the NFR-SAF-04 clause "private downloads kept out of the gallery" (G4-1). F-8.')
new('TC-01151','NFR-SAF-04','AOS',
 'NFR-SAF-04 (R3 part): Private Space warning (C-0402, FR-279)',
 'R3 build installed in an Android Private Space and in the main profile (Android 15+ reference device)',
 '1. Start the app in the Private Space. 2. Download a file and try to share it to an app in the main profile.',
 'Step 1: the Private Space warning (C-0402) explains where downloads are stored and who can see them. Step 2: the share follows the platform rules and the warning is shown once.',
 'User unaware that Private Space files are isolated',
 DEV,'P0',QAS.format(n='NFR-SAF-04',f='F-5'),
 'Step 4 of TC-01083 moved here (R3), D-093 (3). C-0402 is a P2 row (FR-279); its row-level FR case is still deferred by D-083 (2); this case tests the NFR clause.')

# NFR-SAF-05
edit('TC-00576','F-10: step 3 no longer asks for the provenance record (N-061 is FR-325, R5); integrity status is checked on the task.',
 steps='1. Hash 100% of test files including > 4 GiB with MD5, SHA-1, SHA-256 and compare with a reference tool. 2. Corrupt fixtures where a hash is supplied, published next to the file, carried by Metalink or by torrent pieces. 3. Check the task state and the integrity status recorded on the task (algorithm, hash source, result).',
 expected_result='Hash outputs equal a reference tool on 100% of test files (including > 4 GiB); 100% of corrupted fixtures detected when a hash is available and marked "failed verification", never "complete"; the integrity status is recorded on the task (provenance record only from R5, N-061).')
edit('TC-00567','F-9: RTF-0006 (D-085) — the updater compares the signing certificate of the downloaded APK with the installed copy before opening the installer; the platform rule is the second check.',
 expected_result='Foreign-key and downgrade updates are refused in 100% of fixture cases: the foreign-key APK is refused by the updater\'s own same-key check before the installer opens (RTF-0006, D-085), and the platform installer refuses it as well when the check is bypassed in a debug build. When the platform refuses the release-key update, the installed version keeps working, the verified APK is kept, one plain-language message with the reason code is shown, and it offers the official download page, the advanced-flow instructions and the ADB instructions (ADR-015 item 9); no silent failure and no retry loop. No step requires or checks a developer registration or verification status.')

# NFR-SAF-06 / D-093 (2)
edit('TC-00577','F-13, F-11: fixture set AX-01…AX-14 of Testing_QA_Plan §6.5.1 (nesting depth, high-ratio non-bomb, total size, directory depth, free space added); default limits of System_Architecture §9.3.',
 preconditions='R3 build; archive fixture set AX-01…AX-14 (Testing_QA_Plan §6.5.1) in ZIP, 7z, RAR and TAR.GZ where the format allows; default limits of System_Architecture §9.3; a target folder with sentinel files in its parent',
 steps='1. Extract every fixture with default limits. 2. Inspect the target, its parent and app-private storage; compare sentinel checksums. 3. Check the free-space pre-check with AX-13 and the stored archive password (NFR-SAF-01). 4. Extract AX-07 (legitimate high-ratio archive below the limits).',
 expected_result='0 escapes and 0 overwrites outside the target in 100% of fixtures; AX-04, AX-05, AX-06, AX-08, AX-09, AX-10, AX-12 stop at the named default limit with an explanation and the partial output deleted; AX-13 is refused before extraction; step 4 extracts completely; archive passwords stored per NFR-SAF-01.')
edit('TC-00266','F-13, G6-5: RETIRED — mis-mapped. It is a safe-extraction suite cited by FR-004 and FR-166 (P0 R1a integrity FRs that contain no extraction). Extraction is tested by TC-00577 (NFR-SAF-06) and TC-00273 (FR-168, R3). FR-004 and FR-166 no longer cite it. Kept as a record; not deleted.',status='RETIRED')
edit('TC-00275','F-13, G6-5: RETIRED — mis-mapped. Its checksum, extraction and APK-install facets do not test FR-170 Renaming; FR-170 is tested by TC-00852 (extended with name containment). Kept as a record; not deleted.',status='RETIRED')
edit('TC-00273','F-11: facet (b) now uses the default limits and fixture set of Testing_QA_Plan §6.5.1.',
 expected_result=by['TC-00273']['expected_result'].replace('(path traversal, absolute paths, symlinks, bombs, file-count and size limits) with 0 escapes.','(fixtures AX-01…AX-14 of Testing_QA_Plan §6.5.1) with 0 escapes, stopping at the default limits of System_Architecture §9.3.'))
assert 'AX-01' in by['TC-00273']['expected_result']
edit('TC-00852','F-12: step 3 added — templates and sub-directory rules cannot place a file outside the target folder.',
 steps='1. Download each with each template. 2. Read names and paths; measure byte length per path component. 3. Use templates whose fields expand to "../", an absolute path or a separator (title, playlist and site fixtures) and check the parent of the target folder.',
 expected_result='Measured: names; lengths; files outside the target. Pass: expected names and sub-directories; illegal characters replaced; components ≤ 255 bytes; Arabic intact (NFR-STO-03); 0 files outside the target folder (NFR-SAF-06, System_Architecture §9.5).')
NAMEFIX='name fixtures AN-01…AN-12 of Testing_QA_Plan §6.5.1 ("../", "..\\\\", encoded separators %2F and %2e%2e, absolute paths such as /sdcard/x and the app\'s own data path, drive letters, reserved device names CON, NUL, AUX, COM1, LPT1, control characters including NUL, a trailing dot or space, a component over 255 bytes, a bidi override, a name that collides with an existing file)'
new('TC-01147','NFR-SAF-06; FR-246; C-0283','FIL',
 'File-name containment (R1a, D-093 (2)): names from Content-Disposition, the URL path, redirects and intents, and the shared sanitiser for torrent file lists and Metalink names, never write outside the target folder',
 'R1a build; rig server answering with '+NAMEFIX+' in Content-Disposition filename and filename*, in the URL path and in the last redirect target; fixture intents with the same names as the file-name extra (FR-293); the same names as torrent file-list paths and Metalink file names, fed to the core\'s name sanitiser; a fresh target folder with sentinel files in its parent and in app-private storage; each storage back-end of R1a (app folder, MediaStore, SAF)',
 '1. Download each fixture to the target folder through each storage back-end. 2. Pass the torrent and Metalink name fixtures through the core sanitiser and containment check. 3. List the target, its parent and app-private storage; compare sentinel checksums.',
 '0 files written or overwritten outside the target folder in 100% of fixtures. Every resulting path lies inside the target after canonical-path resolution; separators, "..", control characters and bidi overrides are removed; reserved device names are renamed; components are ≤ 255 bytes; a collision gets a new name and never overwrites. The sanitiser gives the same result for the torrent and Metalink inputs (end-to-end cases TC-01148, R1b, and TC-01149, R3). Sentinels unchanged.',
 'Path traversal from server- or app-supplied names; overwrite of app data or other files',
 RIG+'; '+DEV+' (write step per storage back-end)','P0',
 'Decision_Log D-093 (2); Non_Functional_Requirements.md NFR-SAF-06; Functional_Requirements.md FR-246 criterion [C-0283]; System_Architecture.md §9.5; 07_FEASIBILITY/BD06_Safety_Coverage_Check.md F-12',
 'Release-blocking R1a case required by D-093 (2) (G6-3). F-12.')
new('TC-01148','NFR-SAF-06; FR-046; A-0293','TOR',
 'File-name containment (R1b part): torrent file lists with traversal, absolute or reserved names stay inside the save folder',
 'R1b build; legal test torrents of own content whose info-dictionary file lists use '+NAMEFIX+', plus a path deeper than 32 components and two entries that map to the same name; local tracker; sentinel files in the parent of the save folder',
 '1. Add each torrent from a .torrent file and from a magnet link; check the file list shown. 2. Download it. 3. List the save folder, its parent and app-private storage; compare sentinels.',
 'Step 1: the list shows the sanitised names. Steps 2 and 3: 0 files outside the save folder in 100% of torrents; colliding entries get distinct names; piece hashes still verify; sentinels unchanged.',
 'Path traversal through a torrent file list',
 DEV+'; E3 local tracker','P0',
 'Decision_Log D-093 (2); Non_Functional_Requirements.md NFR-SAF-06; Functional_Requirements.md FR-046 criterion [A-0293]; 07_FEASIBILITY/BD06_Safety_Coverage_Check.md F-12',
 'Torrent end-to-end part of the D-093 (2) containment requirement (R1b exit). F-12.')
new('TC-01149','NFR-SAF-06; FR-027; A-0178','NET',
 'File-name containment (R3 part): Metalink file names stay inside the target folder',
 'R3 build; Metalink v3 and v4 fixtures whose file name attributes use '+NAMEFIX+'; rig mirrors serving the files; sentinel files in the parent of the target folder',
 '1. Open each Metalink and download it. 2. List the target, its parent and app-private storage; compare sentinels.',
 '0 files outside the target folder in 100% of fixtures; names sanitised as in TC-01147; SHA-256 of each file matches the Metalink hash; sentinels unchanged.',
 'Path traversal through Metalink names',
 RIG,'P0',
 'Decision_Log D-093 (2); Non_Functional_Requirements.md NFR-SAF-06; Functional_Requirements.md FR-027; 07_FEASIBILITY/BD06_Safety_Coverage_Check.md F-12',
 'Metalink end-to-end part of the D-093 (2) containment requirement (R3 exit). F-12.')

# F-3 certificate rule D-093 (1)
edit('TC-01138','F-3, D-093 (1): the per-site exception is an explicit R2 opt-in, separate from the default "allow once", that shows the fingerprint before anything is stored.',
 steps='1. Open the first site; the certificate-error dialog appears (ADM-0399) showing the SHA-256 fingerprint; choose "allow once". 2. Reload the first site. 3. Choose the separate opt-in "remember for this site"; confirm after reading the fingerprint. 4. Reload, then open the second site. 5. Replace the first site\'s certificate with a new self-signed one and reload. 6. Open Settings, find the exception, remove it, and reload the first site.',
 expected_result='Step 1: nothing is stored ("allow once" covers that load only, the R1a rule). Step 2: the error returns. Step 3: one exception is stored, bound to that host and that SHA-256 fingerprint, listed in Settings with host, fingerprint and date. Step 4: the first site loads; the second still shows the error (no global bypass). Step 5: the error returns because the fingerprint changed. Step 6: the exception is removed and the error returns. No exception is ever stored without the explicit opt-in (D-093 (1)).')
edit('TC-01021','F-3, D-093 (1): expected result aligned to the single certificate rule.',
 steps='1. Search for a global ignore switch. 2. On an invalid-cert host use "allow this server once"; start a second download from it. 3. Use the explicit per-site opt-in (S-0102, FR-141); check the fingerprint shown, the warning and the log. 4. View the chain. 5. Connect to A and B.',
 expected_result='Measured: scopes. Pass: no global switch; "allow once" covers one download and stores nothing; a per-site exception exists only through the explicit opt-in, bound to host and SHA-256 fingerprint, with warning and log, listed and removable (D-093 (1)); chain shown; CA/cert only for A.')

# F-2 A-2 (FR-040)
edit('TC-00673','F-2: step 4 added for UA-4 proposal A-2 (a cookie-file export falls under CR-1).',
 steps='1. Load the file; save it; diff. 2. Import cookies from the browser log; download from a cookie-protected URL. 3. Generate per-site cookies via WebView; download. 4. Export the cookie file from the app without and with the "include passwords" opt-in (export password set); inspect both files.',
 expected_result='Measured: diff; headers; export content. Pass: round trip identical; correct cookies sent in both routes; the export without the opt-in holds 0 cookie values; the opted-in export holds them only encrypted under the export password (CR-1).')

ids=[r['test_case_id'] for r in rows]; assert len(ids)==len(set(ids))
o=io.StringIO(); w=csv.DictWriter(o,fieldnames=F); w.writeheader(); w.writerows(rows)
open(P,'w',newline='',encoding='utf-8').write(o.getvalue())
print('written',len(rows))
