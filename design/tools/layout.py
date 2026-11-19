import json,re,os
P="/home/claude/design/project"
ROWS=[("Core screens — release 1a",["Main","FilterSort","Details","AddSheet","AddExpert","BatchAdd","QueueManager","Scheduler","ErrorExplainer","Onboarding"]),
("Data, settings and support",["Data","More","Settings","SiteProfiles","Vault","Readiness","Help","Updates"]),
("Torrent, browser and media — release 1b",["MediaChoice","TorrentAdd","TorrentDetails","Browser"]),
("Later releases",["SiteGrabber","RemoteControl","Accounts","Plugins","VisitMode","OfflineShare","Sneakernet","FamilyProfiles","PhoneUpdate"]),
("Media, torrent and tools",["MediaPlayer","MediaPlayer2","PlaylistPicker","ConvertDialog","LiveRecord","ArchiveExtract","SiteCapture","TorrentFiles","CreateTorrent","MediaLibrary","FileManager","SiteGrabber2","Accounts2"]),
("Repositories, remote and utilities",["RepositoryBrowser","Subscriptions","RemoteServers","CompanionIntegration","ImportExport","StorageManager","DeviceTransfer","LogViewer","RemoteFolder","HosterPrompt","LinkChecker","SearchSources","UploadManager","RulesEditor","ExpiredLink","LinkInbox","ConnectionTest","RemoteArchive","KnowledgePacks","WearOS"]),
("Expert settings — every group",["SettingsExpert","SettingsNetwork","SettingsNetwork2","SettingsNetwork3","SettingsTorrent","SettingsTorrent2","SettingsTorrent3","SettingsBrowser","SettingsBrowser2","SettingsBrowser3","SettingsBrowser4","SettingsNotifications","SettingsNotifications2","SettingsStorage","SettingsStorage2","SettingsInterface","SettingsInterface2","SettingsInterface3","SettingsThemeEditor","SettingsThemeEditor2","SettingsAdvanced","SettingsAdvanced2","SettingsMedia","SettingsMedia2","SettingsAutomation","SettingsDataBackup","SettingsPrivacy"]),
("Dialogs and secondary screens",["RowMenu","Properties","EditDownload","QuickOptions","RenameMove","DeleteConfirm","DuplicateDialog","FolderPicker","Categories","SearchResults","Statistics","Permissions","CompletionSnackbar","DangerousFile","QuitConfirm","IntentCard","ChecksumVerify","AboutLicences"]),
("Browser screens",["BrowserStart","BrowserTabs","BrowserMenu","BrowserResources","LinkGrabber","BrowserAdblock","BrowserAdblock2","BrowserUserscripts","BrowserBookmarks","BrowserReader","BrowserPermissions","BrowserLogin","WebLinkChoice"]),
("Notifications, widgets and other forms",["Notifications","CopiedLink","WidgetTiles","Overlay","ListExpert","ListEnglish","ListDark","ListLargeText","Tablet","TV"])]
TITLES={}
c=json.load(open(f"{P}/canvas.json"))
old=c.get("boards",{})
boards={};order=[];notes={k:v for k,v in c["notes"].items() if not k.startswith("row")}
y=0
for i,(t,names) in enumerate(ROWS):
    x=0;maxh=0;present=False
    for n in names:
        f=f"{n}.dc.html"
        if not os.path.exists(f"{P}/{f}"): continue
        s=open(f"{P}/{f}",encoding="utf-8").read()
        m=re.search(r'"\$preview"\s*:\s*\{\s*"width"\s*:\s*(\d+)\s*,\s*"height"\s*:\s*(\d+)',s)
        w,h=(int(m.group(1)),int(m.group(2))) if m else (390,844)
        tm=re.search(r"<title>(.*?)</title>",s)
        e={"x":x,"y":y,"w":w,"h":h}
        e["title"]=old.get(f,{}).get("title") or (tm.group(1) if tm else n)
        boards[f]=e;order.append(f);x+=w+80;maxh=max(maxh,h);present=True
    if present:
        notes[f"row{i}"]={"x":0,"y":y-300,"text":t,"kind":"title1","maxW":max(x-80,1200)}
        y+=maxh+120+300
import glob
listed=set(boards)
extra=[os.path.basename(f) for f in sorted(glob.glob(f"{P}/*.dc.html")) if os.path.basename(f) not in listed]
if extra:
    x=0;maxh=0
    for f in extra:
        s2=open(f"{P}/{f}",encoding="utf-8").read()
        m=re.search(r'"\$preview"\s*:\s*\{\s*"width"\s*:\s*(\d+)\s*,\s*"height"\s*:\s*(\d+)',s2)
        w,h=(int(m.group(1)),int(m.group(2))) if m else (390,844)
        tm=re.search(r"<title>(.*?)</title>",s2)
        boards[f]={"x":x,"y":y,"w":w,"h":h,"title":tm.group(1) if tm else f}
        order.append(f);x+=w+80;maxh=max(maxh,h)
    notes["rowX"]={"x":0,"y":y-300,"text":"Other screens","kind":"title1","maxW":max(x-80,1200)}
print("extra",len(extra))
c["boards"]=boards;c["order"]=order;c["notes"]=notes
c["notes"].pop("t1",None)
json.dump(c,open(f"{P}/canvas.json","w"),ensure_ascii=False)
print(len(boards),"boards")
