import csv,json,re,collections,random,os
B='/home/claude/project/BEYOND_ADM/'
FP=list(csv.DictReader(open(B+'08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv',encoding='utf-8')))
PREV={x['id']:x for x in csv.DictReader(open(B+'11_UI_UX/Screen_Feature_Coverage.csv',encoding='utf-8'))}
TAGS=json.load(open('/home/claude/work/pass2/tags.json'))
bytag=collections.defaultdict(list)
for t in TAGS: bytag[t['id']].append(t)
def rel(ph,pr):
    m=re.match(r'(R1a|R1b|R2|R3|R4|R5\+|R5) ',ph)
    if m: return m.group(1)
    m=re.search(r'proposed (R\d)',ph)
    if ph.startswith('Held') and m: return f'HELD(prop. {m.group(1)})'
    if ph.startswith('Not scheduled') and m: return f'LEGAL(prop. {m.group(1)})'
    if ph.startswith('Unscheduled'): return 'UNSCHEDULED(P4)'
    return ph[:20]
def group(ab):
    for p,g in [('Settings','Settings'),('Browser','Browser'),('Torrent','Torrent'),('CreateTorrent','Torrent'),('List','List variants'),('Tablet','List variants'),('TV','List variants'),
                ('Media','Media'),('Playlist','Media'),('Convert','Media'),('LiveRecord','Media'),('Site','Site capture'),('LinkGrabber','Browser'),('WebLinkChoice','Browser'),
                ('Remote','Remote/cloud'),('Accounts','Remote/cloud'),('Upload','Remote/cloud'),('Plugins','Remote/cloud'),('Subscriptions','Remote/cloud'),('Repository','Remote/cloud'),('SearchSources','Remote/cloud'),('Hoster','Remote/cloud'),('Companion','Remote/cloud'),
                ('Add','Add flow'),('BatchAdd','Add flow'),('CopiedLink','Add flow'),('IntentCard','Add flow'),('LinkInbox','Add flow'),('ImportExport','Add flow'),('LinkChecker','Add flow'),('ExpiredLink','Add flow'),
                ('Main','Core list'),('FilterSort','Core list'),('Details','Core list'),('RowMenu','Core list'),('Properties','Core list'),('EditDownload','Core list'),('QuickOptions','Core list'),('RenameMove','Core list'),('DeleteConfirm','Core list'),('Duplicate','Core list'),('FolderPicker','Core list'),('Categories','Core list'),('SearchResults','Core list'),('QueueManager','Core list'),('Scheduler','Core list'),
                ]:
        if ab.startswith(p): return g
    return 'Other screens'
