import csv, pickle, os, collections
from openpyxl import Workbook
from openpyxl.styles import Font, PatternFill, Alignment
from openpyxl.utils import get_column_letter
R='/home/claude/research/'
def load(f): return list(csv.DictReader(open(R+f,encoding='utf-8')))
master=list(csv.DictReader(open('/home/claude/out/baseline_master.csv',encoding='utf-8-sig')))
wb=Workbook()
F=Font(name='Arial',size=10); H=Font(name='Arial',size=10,bold=True,color='FFFFFF'); HF=PatternFill('solid',fgColor='1F3864')
def sheet(name, headers, rows, widths, rtl=False):
    ws=wb.create_sheet(name); ws.append(headers)
    for r in rows: ws.append([('' if v is None else str(v)[:32000]) for v in r])
    for c in ws[1]: c.font=H; c.fill=HF; c.alignment=Alignment(wrap_text=True,vertical='center')
    for row in ws.iter_rows(min_row=2):
        for c in row: c.font=F; c.alignment=Alignment(wrap_text=True,vertical='top')
    for i,w in enumerate(widths,1): ws.column_dimensions[get_column_letter(i)].width=w
    ws.freeze_panes='C2'; ws.auto_filter.ref=ws.dimensions
    return ws
TN={'T0':'T0 في ADM (الحد الأدنى)','T1':'T1 تطبيق Android آخر','T2':'T2 سطح المكتب فقط','T3':'T3 أدوات متخصصة','T4':'T4 خارج مديري التحميل'}
cols=['id','category','subcategory','feature_en','description_ar','description_en','found_in','tier','android_feasibility','status','notes','adm_evidence','origin']
hd=['ID','الفئة Category','الفئة الفرعية Subcategory','الميزة Feature','الوصف بالعربية','Description (EN)','موجودة في Found in','المستوى Tier','الجدوى على Android','حالة الدليل Status','ملاحظات Notes','دليل ADM','المصدر Origin']
sheet('Baseline', hd, [[r.get(c,'') for c in cols] for r in master], [9,26,22,34,48,48,30,9,12,11,40,16,22])
# innovations
inn=load('innovations.csv'); ic=list(inn[0].keys())
sheet('Innovations', ic, [[r[c] for c in ic] for r in inn], [8,22,30,30,48,48,30,28,22,14,8,36,7])
# requirements trace
if os.path.exists(R+'requirements_trace.csv'):
    tr=load('requirements_trace.csv'); tc=list(tr[0].keys())
    sheet('Requirements', tc, [[r[c] for c in tc] for r in tr], [10,26,50,11,36,50])
# per-app APK inventories
for nm,f in [('ADM APK','adm_apk_delta.csv'),('1DM+ APK','onedm_apk_delta.csv'),('FDM APK','fdm_apk_delta.csv'),('TurboDM APK','turbodm_apk_delta.csv'),('Flud+tTorrent APK','torrent_apps_delta.csv')]:
    if os.path.exists(R+f):
        d=load(f); dc=[c for c in cols[:11]]
        sheet(nm, hd[:11], [[r.get(c,'') for c in dc] for r in d], [10,22,22,34,48,48,20,7,14,11,40])
# summary with formulas
ws=wb['Sheet']; ws.title='Summary'; wb.move_sheet('Summary',offset=-len(wb.sheetnames)+1)
n=len(master)+1
ws['A1']='خط الأساس — ملخص / Baseline summary'; ws['A1'].font=Font(name='Arial',size=13,bold=True)
ws['A2']='الأعداد تُحسب بمعادلات من ورقة Baseline. المستوى T0 = موجود في ADM وهو الحد الأدنى للتطبيق. حالة الدليل "confirmed" تعني مقروء من وثيقة أو من ملف APK، ولم يُختبر أي تطبيق يدوياً.'
ws['A2'].font=F; ws['A2'].alignment=Alignment(wrap_text=True); ws.merge_cells('A2:H2'); ws.row_dimensions[2].height=44
tiers=['T0','T1','T2','T3','T4']
hdr=['الفئة Category']+[TN[t] for t in tiers]+['المجموع Total','confirmed']
ws.append([]); ws.append(hdr)
for c in ws[4]: c.font=H; c.fill=HF; c.alignment=Alignment(wrap_text=True)
cats=sorted({r['category'] for r in master})
for i,cat in enumerate(cats):
    row=5+i; ws.cell(row,1,cat).font=F
    for j,t in enumerate(tiers):
        ws.cell(row,2+j,f'=COUNTIFS(Baseline!$B$2:$B${n},$A{row},Baseline!$H$2:$H${n},"{t}")').font=F
    ws.cell(row,7,f'=SUM(B{row}:F{row})').font=F
    ws.cell(row,8,f'=COUNTIFS(Baseline!$B$2:$B${n},$A{row},Baseline!$J$2:$J${n},"confirmed")').font=F
last=5+len(cats)
ws.cell(last,1,'المجموع Total').font=Font(name='Arial',size=10,bold=True)
for col in range(2,9):
    L=get_column_letter(col); ws.cell(last,col,f'=SUM({L}5:{L}{last-1})').font=Font(name='Arial',size=10,bold=True)
ws.column_dimensions['A'].width=48
for col in 'BCDEFGH': ws.column_dimensions[col].width=17
ws.row_dimensions[4].height=32
wb.save('/home/claude/out/download-manager-features.xlsx')
print('saved', wb.sheetnames, len(master))
