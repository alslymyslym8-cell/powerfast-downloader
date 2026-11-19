exec(open('/home/claude/work/pass2/build.py').read())
import glob
from bs4 import BeautifulSoup
fpi={x['our_id']:x for x in FP}
P=[x for x in FP if x['priority'] in ('P0','P1','P2','P3','P4')]
ARTS=sorted(os.path.basename(f)[:-8] for f in glob.glob('/home/claude/design/project/*.dc.html'))
TEXT={}
for a in ARTS:
    s=BeautifulSoup(open(f'/home/claude/design/project/{a}.dc.html',encoding='utf-8').read(),'lxml')
    TEXT[a]=re.sub(r'\s+',' ',s.find('x-dc').get_text(' ',strip=True))
NEWMAP={'NEW: Storage manager':'StorageManager','NEW: Rules editor':'RulesEditor','NEW: Transfer to another device':'DeviceTransfer','NEW: Settings › Interface':'SettingsInterface',
'NEW: Download details › Overview':'Properties','NEW: Settings › Advanced':'SettingsAdvanced','NEW: Expired-link':'ExpiredLink','NEW: Duplicate':'DuplicateDialog','NEW: Remote archive':'RemoteArchive',
'NEW: Settings › Torrent':'SettingsTorrent','NEW: Quick options':'QuickOptions','NEW: Link inbox':'LinkInbox','NEW: Categories':'Categories','NEW: Archive extraction':'ArchiveExtract',
'NEW: Repository browser':'RepositoryBrowser','NEW: Offline knowledge packs':'KnowledgePacks','NEW: Subscriptions':'Subscriptions','NEW: Remote folder':'RemoteFolder','NEW: Dangerous-file':'DangerousFile',
'NEW: Settings › Backup':'SettingsDataBackup','NEW: Search results':'SearchResults','NEW: Settings › Automation':'SettingsAutomation','NEW: Statistics':'Statistics',
'NEW: Settings › Network':'SettingsNetwork','NEW: Settings › Browser':'SettingsBrowser','NEW: Settings › Notifications':'SettingsNotifications','NEW: Settings › Storage':'SettingsStorage',
'NEW: Settings › Media':'SettingsMedia','NEW: Settings › Privacy':'SettingsPrivacy','NEW: Settings › Theme':'SettingsThemeEditor','NEW: Settings › Download':'SettingsExpert'}
def target(prev_art):
    if prev_art in ARTS: return prev_art
    for k,v in NEWMAP.items():
        if prev_art.startswith(k): return v
    return prev_art
# new rows: (ui_class, target artboard, note)
NEWCLS={}
BGN={'S-0001':'Main row state','S-0002':'none (engine)','S-0004':'file name shown in Main','S-0005':'Details › Log','S-0007':'AddSheet pre-filled options','S-0008':'ArchiveExtract error state','S-0009':'CopiedLink prompt',
'S-0014':'Browser captured list','S-0017':'none (storage)','S-0021':'Browser captured list','S-0025':'none (plugin API)','S-0043':'Main row state','S-0047':'Main row state','S-0048':'none (API)',
'S-0052':'none (torrent engine)','S-0053':'TorrentAdd error state','S-0080':'Main row state «الشبكة تعرض صفحة تسجيل دخول»','S-0081':'AddSheet link field','S-0082':'AddSheet link field','S-0083':'AddSheet link field',
'S-0084':'AddSheet link field','S-0085':'AddSheet link field','S-0086':'AddSheet link field','S-0087':'AddSheet link field','S-0088':'AddSheet link field','S-0092':'none (Metalink engine)'}
UFN={'S-0003':'Notifications','S-0006':'SettingsBrowser','S-0011':'Accounts2','S-0012':'SearchSources','S-0015':'SettingsMedia','S-0016':'SettingsMedia','S-0018':'RowMenu','S-0019':'CompanionIntegration',
'S-0020':'CompanionIntegration','S-0022':'RemoteControl','S-0023':'Plugins','S-0024':'Plugins','S-0026':'ImportExport','S-0027':'SettingsAdvanced','S-0028':'SettingsAdvanced','S-0029':'RemoteControl',
'S-0030':'CompanionIntegration','S-0031':'AboutLicences','S-0032':'QueueManager','S-0033':'CompanionIntegration','S-0034':'CompanionIntegration','S-0035':'SettingsNotifications','S-0036':'QueueManager',
'S-0037':'SettingsInterface','S-0038':'Scheduler','S-0039':'SettingsNetwork','S-0040':'Categories','S-0041':'AddSheet','S-0042':'SettingsMedia','S-0044':'Plugins','S-0045':'LogViewer','S-0046':'Plugins',
'S-0049':'Plugins','S-0050':'PlaylistPicker','S-0051':'SettingsNetwork','S-0054':'SettingsTorrent','S-0055':'SettingsTorrent','S-0056':'SettingsTorrent','S-0057':'SettingsTorrent','S-0058':'SettingsTorrent',
'S-0059':'Subscriptions','S-0060':'Subscriptions','S-0061':'RemoteControl','S-0062':'RemoteControl','S-0063':'RemoteControl','S-0064':'RemoteControl','S-0065':'RemoteControl','S-0066':'SettingsAdvanced',
'S-0067':'RulesEditor','S-0068':'Browser','S-0069':'SettingsAutomation','S-0070':'SettingsAutomation','S-0071':'SettingsAutomation','S-0072':'Browser','S-0073':'SettingsBrowser','S-0074':'SiteProfiles',
'S-0075':'SettingsBrowser','S-0076':'RepositoryBrowser','S-0077':'TorrentAdd','S-0078':'TorrentAdd','S-0079':'TorrentAdd','S-0089':'ConvertDialog','S-0090':'MediaPlayer','S-0091':'ChecksumVerify',
'S-0093':'Plugins','S-0094':'Plugins','S-0095':'Plugins','S-0096':'Accounts2','S-0098':'Accounts2'}
# pass-2 judgements
WRONG={'ODM-0310':'Tag sits on the B-0241 toggle «حل تحقق Cloudflare بنفسك»; no own control for skipping ad-block scriptlets in challenge frames',
       'B-0154':'Element is «إرسال رابط من الهاتف (QR)» (phone-to-TV send); no short-code / URL entry with the TV remote is drawn',
       'ODM-0735':'Summary row «قائمة ربط النطاقات: حذف، استيراد، تصدير، إعادة» does not show «Export all»'}
UNAVAIL={'B-0615':'Shown as «غير متاح»','ODM-0054':'Shown as unavailable («Android الحديث لا يسمح للتطبيقات بذلك»)','ODM-0186':'Shown as «غير مدعوم في Android»',
         'B-0646':'Shown as «غير ممكن على Android — غير متاح»','B-0647':'Shown as «غير ممكن على Android — غير متاح»','B-0650':'Shown as «غير ممكن على Android — غير متاح»',
         'B-0233':'Shown only as a «لاحقاً» placeholder, no control','C-0387':'Shown as «غير متاح» (build has no trackers); the toggle itself is not drawn'}
BG2UF={'A-0144':('ExpiredLink','BACKGROUND sample re-check: waiting for an updated URL is a user-visible prompt'),
       'A-0108':('AddExpert','BACKGROUND sample re-check: automatic mirror search needs an on/off setting and found-mirror list'),
       'B-0292':('SettingsMedia','BACKGROUND sample re-check: «file name from page title» is a user setting (cf. ODM-0863)'),
       'TDM-0226':(None,'Tagged on Browser as a user-facing item; reclassified')}
PLACE={i:'English feature name only (no Arabic label, no control) in the screen\'s feature list' for i in 'N-108 N-011 N-077 N-079 N-080 N-081 N-082 N-083 N-053 N-110 N-069 N-072 N-112 N-070 N-095 N-038 N-044 N-071 N-074 N-113'.split()}
TPL=re.compile(r'^(عنصر يفتح نافذة|مفتاح تشغيل/إيقاف «|إجراء «|خيار «|في نافذة الخصائص يوجد|خانة اختيار|عنصر يعرض)')
def present(el,art):
    if not el or art not in TEXT: return False
    frags=[f.strip() for f in re.split(r'[/+…()·:،,]| — ',el) if len(re.findall(r'[؀-ۿ]',f))>=5]
    return any(f in TEXT[art] for f in frags) if frags else False
rows=[]
for x in P:
    i=x['our_id']; pv=PREV.get(i); r=rel(x['release_phase'],x['priority'])
    tags=bytag.get(i,[]); arts=sorted(set(t['artboard'] for t in tags))
    tag_found=('yes: '+'; '.join(arts)) if tags else 'no'
    if pv: ui=pv['ui_class']
    elif i in BGN: ui='BACKGROUND'
    else: ui='USER-FACING'
    note=[]; art=''; el=''; st=''
    if i in BG2UF:
        ui='USER-FACING'; note.append(BG2UF[i][1])
    if ui=='BACKGROUND':
        st='N/A'; art=pv['artboard'] if pv else ''; el=pv['element'] if pv else ''
        note.append(pv['note'] if pv else 'New row (not in pass 1); generic element: '+BGN.get(i,''))
        if tags: note.append('tagged on '+', '.join(arts)+' (shown as a list item)')
    else:
        good=[t for t in tags if i not in WRONG and i not in UNAVAIL and i not in PLACE]
        if good:
            st='COVERED'; t=good[0]; art='; '.join(arts); el=t['ctx'][:160]
            secs=set(t2['section'] for t2 in good)
            if secs<= {'part2'}: note.append('appendix row only («يُضاف إلى هذه الشاشة»)')
            if all(TPL.search(t2['ctx']) for t2 in good): note.append('generic template wording')
            fe=x['feature_en'].lower()[:30]
            if all(fe in t2['ctx'].lower() for t2 in good): note.append('catalogue row (Arabic description + English feature name)')
            if any('رأي المحامي' in TEXT[a] and i.startswith('A-04') for a in arts) and r.startswith('LEGAL'): note.append('shown as pending counsel opinion, switch off')
        elif tags:
            st='PARTLY'; art='; '.join(arts); el=tags[0]['ctx'][:160]
            note.append('TAG ON WRONG ELEMENT: '+WRONG[i] if i in WRONG else ('SHOWN AS UNAVAILABLE: '+UNAVAIL[i] if i in UNAVAIL else 'PLACEHOLDER: '+PLACE[i]))
        else:
            if pv:
                tg=BG2UF[i][0] if i in BG2UF else target(pv['artboard'])
                if pv['status']=='COVERED':
                    if present(pv['element'],tg):
                        note.append(f'drawn on {tg} (pass-1 element «{pv["element"][:60]}» present) but no feature-id tag: add the tag')
                    else:
                        note.append(f'pass-1 COVERED element «{pv["element"][:60]}» not found on {tg} and no tag: redraw or tag')
                else:
                    note.append('no tag; ' + (pv['note'][:140] if pv['note'] else 'control not drawn'))
            else:
                tg=UFN[i]; note.append('new row (not in pass 1); control not drawn')
            art=tg; el=''
            st='PARTLY' if tg in ARTS else 'MISSING'
            if st=='MISSING': art='NEW: '+tg
    rows.append(dict(id=i,priority=x['priority'],release=r,fr_id=x['fr_id'],feature_en=x['feature_en'],ui_class=ui,artboard=art,element=el,status=st,note=' | '.join(n for n in note if n),tag_found=tag_found))
COLS=['id','priority','release','fr_id','feature_en','ui_class','artboard','element','status','note','tag_found']
with open('/home/claude/project/BEYOND_ADM/11_UI_UX/Screen_Feature_Coverage_Pass2.csv','w',newline='',encoding='utf-8') as f:
    w=csv.DictWriter(f,fieldnames=COLS); w.writeheader(); w.writerows(rows)
json.dump(rows,open('/home/claude/work/pass2/rows.json','w'),ensure_ascii=False)
print(collections.Counter((r['ui_class'],r['status']) for r in rows))
print(collections.Counter(n.split(' on ')[0][:40] for r in rows for n in r['note'].split(' | ') if r['status']=='PARTLY'))
