# Sponsor Phone Test Guide: DT-001 to DT-004 in one guide / دليل اختبار الهاتف للراعي

| Field | Content |
|---|---|
| Phase | Device testing requests (Research_Standards device-testing procedure; template `00_GOVERNANCE/Device_Testing_Request_Template.md`), fast track D-075 |
| Owner role | PM-1 |
| Date | 2026-11-18 |
| Status | DRAFT (fast track D-075, not yet reviewed). This guide combines and simplifies DT-001, DT-002, DT-003 and DT-004. **If this guide and a DT file disagree, the DT file is the request of record.** |
| Inputs used | `PROJECT_CONTROL/DEVICE_TESTS/DT-001.md`, `DT-002.md` (incl. the D-079 confirmation table), `DT-003.md`, `DT-004.md`. `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §17.3 (45-row weak-evidence list) and `Feature_Prioritization.csv` (feature names). `00_GOVERNANCE/Decision_Log.md` D-079, D-082, D-083, D-088 (the 13 T0 exceptions). `SPIKES/DEVICE_SPIKE_REQUESTS.md`. `13_ROADMAP/Dependency_Map.md` (S13). |
| Limits | **All times are PM-1 estimates, not measurements.** Download times depend on your Wi-Fi speed. The plain-language descriptions of the checklist rows are PM-1's wording of the CSV feature names. Four checklist rows cannot be seen on a screen and are marked "skip". The fifth skip, C-0453, may show a field when you share a link to ADM; if not, skip it too. Nothing here asks you to install anything from this project. |

---

# القسم العربي

## ملخص سريع

نطلب منك اختبارات بسيطة على هاتفك، **باستخدام تطبيقات أصلية من Google Play فقط**. الهدف هو التأكد مما يوجد فعلاً في التطبيقات المنافسة، لأن بعض أدلتنا ضعيفة، وبعضها جاء من نسخة معدَّلة لا نقبلها دليلاً (D-082). لا تحتاج أي خبرة تقنية: افتح الشاشات، والتقط صوراً للشاشة، واكتب بضع ملاحظات.

- **الوقت التقديري الكلي: نحو 6 ساعات** (تقدير) إذا كانت سرعة الـ Wi-Fi نحو 10 ميغابت/ثانية، **وقد يصل إلى 10 ساعات** إذا كانت السرعة نحو 2 ميغابت/ثانية. لا يلزم إنجازه في جلسة واحدة. قسّمه على 2 أو 3 أيام.
- **الترتيب حسب الأهمية:** الجزء 1 (ADM) أهم شيء، ثم الجزء 2 (1DM)، ثم الجزء 3 (المقارنة)، ثم الجزء 4 (Turbo). إذا لم يتسع وقتك إلا لجزء واحد، فأنجز الجزء 1.

## قواعد مهمة (اقرأها أولاً)

1. **ثبّت التطبيقات من Google Play فقط.** لا تثبّت أبداً نسخة «Premium» أو «Mod» أو «مكرَكة» من أي موقع. لم نعد نقبل النسخ المعدَّلة دليلاً (قرار D-082).
2. **لا تشترِ شيئاً، ولا تسجّل الدخول إلى أي حساب** داخل هذه التطبيقات. إذا كان عندك 1DM+ مشترى أصلاً من Google Play فاستخدمه، وإلا فالنسخة المجانية تكفي.
3. **لا تنزّل أي مادة محمية بحقوق النشر.** استخدم فقط ملفاً قانونياً مجانياً، مثل ملف تثبيت توزيعة Linux (ISO) من موقعها الرسمي. إن لم تكن متأكداً من الرابط فاطلبه منا قبل البدء.
4. **لا تثبّت أي نسخة تجريبية من مشروعنا.** لن نطلب ذلك منك قبل الإصدار R0 ومراجعته (D-083 (3)).
5. إذا لم تجد شاشة أو خياراً، **فهذه معلومة مفيدة.** اكتب «غير موجود» ولا تبحث عنه طويلاً.
6. قبل الإرسال، تأكد أن الصور لا تُظهر معلومات شخصية: أرقام هواتف، أو أسماء حسابات، أو إشعارات خاصة. قُصّها أو أخفِها.

## الجزء 0: التحضير (نحو 20 دقيقة)

1. **الهاتف:** هاتف Android واحد تستخدمه عادة يكفي. للجزء 4 تحتاج شريحة فيها بيانات جوال.
2. اكتب في ورقة الملاحظات: الشركة المصنعة والطراز، ورقم إصدار Android (الإعدادات ← حول الهاتف)، وحجم الذاكرة RAM إن ظهر، وهل «توفير البطارية» مفعّل. إذا كان عندك هاتف ثانٍ من شركة أخرى فاكتب طرازه أيضاً، ولا تكرر الاختبارات عليه.
3. ثبّت من Google Play:
   - **ADM (Advanced Download Manager).** للتأكد أنه التطبيق الصحيح: صفحة التطبيق ← ⋮ ← مشاركة. يجب أن ينتهي الرابط بـ `id=com.dv.adm`.
   - **1DM** (و1DM+ فقط إن كنت تملكه). اكتب اسم الناشر الظاهر تحت اسم التطبيق.
   - **FDM (Free Download Manager).**
   - **Turbo Download Manager.** الحزمة المطلوبة `com.okythoos.android.tdmpro`. إذا كانت مدفوعة فلا تشترِها. أخبرنا وتخطَّ الجزء 4.
4. جهّز رابط ملف قانوني حجمه نحو 500 ميغابايت (ISO لتوزيعة Linux من موقعها الرسمي). استخدم **نفس الملف** في كل الاختبارات.
5. أنشئ مجلداً في الهاتف أو الحاسوب لكل جزء: `DT-001`، `DT-002`، `DT-003`، `DT-004`.

**تسمية الصور:** `DT-001_01.png`، `DT-001_02.png` … وهكذا. في ورقة الملاحظات اكتب بجانب كل رقم ماذا تُظهر الصورة (مثلاً: «DT-001_07 = إعدادات التورنت، الجزء الثاني»).

## الجزء 1 (الأهم): ADM، كل الإعدادات وقائمة التحقق (نحو ساعة و45 دقيقة) | DT-001

**لماذا هو الأهم:** هناك 13 ميزة اعتبرناها موجودة في ADM («الحد الأدنى» T0) لكن دليلنا عليها ضعيف. وهناك 45 ميزة في الإصدار الأول (R1a/R1b) دليلها ضعيف. هذه كلها مجمّدة مؤقتاً حتى يؤكدها هذا الاختبار (D-088، Feature_Prioritization §17.3).

**أ. صور الشاشات (نحو ساعة):**
1. افتح ADM ← القائمة ← حول (About). صوّر رقم الإصدار.
2. افتح كل شاشة من شاشات الإعدادات وصوّرها. انزل للأسفل وصوّر مرة أخرى حتى نهاية الشاشة. الشاشات: التنزيل (Downloading)، التورنت (Torrent)، الأتمتة (Automation)، الجدولة (Scheduler)، الواجهة (Interface)، الإشعارات (Notifications)، المتصفح (Browser)، البيانات والنسخ الاحتياطي (Data/Backup)، الفهرسة (Cataloging).
3. صوّر «مدير المواقع» (Site Manager)، ومحرر «ملف اتصال» (connection profile) إن وجد.
4. ابدأ تنزيل الملف القانوني، ثم اضغط عليه مطولاً ← تعديل (Edit). صوّر شاشة المحرر كاملة.
5. اضغط مطولاً على تنزيل مكتمل وصوّر القائمة. افعل الشيء نفسه مع تورنت إن كان عندك تورنت قانوني (مثل توزيعة Linux).
6. افتح متصفح ADM المدمج على صفحة فيها فيديو عام مجاني، وصوّر قائمة الوسائط الملتقطة إن ظهرت.
7. افتح كل خيار من نوع «منزلق» أو «قائمة اختيارات» مرة واحدة، وصوّره وهو مفتوح. هذا يُظهر الحدود والخيارات.

**ب. قائمة التحقق (نحو 45 دقيقة):** في الملحق في آخر هذا الملف جدول من 54 سطراً. لكل سطر اكتب في ورقة الملاحظات **نعم / لا / غير متأكد**، مع رقم الصورة إن وُجد. ابدأ بالمجموعة أ (5 أسطر) لأنها الأهم. بعض الأسطر فيها «تحقق أيضاً في FDM أو 1DM». هذه افعلها أثناء الجزء 2 أو 3، وليس الآن.

## الجزء 2: 1DM الأصلي (نحو ساعة و15 دقيقة) | DT-002

**لماذا:** 680 ميزة من خطتنا جاءت فقط من نسخة 1DM+ معدّلة. هذه الميزات معلّقة ولن تُجدول حتى تُرى في التطبيق الأصلي (D-079 (5)، D-082 (1)).

1. افتح 1DM ← حول. صوّر رقم الإصدار (المطلوب 20.0 أو أحدث).
2. صوّر كل شاشة إعدادات حتى أسفلها: عام (General)، متقدم (Advanced)، الأتمتة (Automation)، الإشعارات (Notifications)، النافذة العائمة (Overlay)، الوكيل (Proxy)، إعادة المحاولة (Retry)، التورنت (Torrent).
3. صوّر إعدادات المتصفح المدمج: عام، العرض، الوسائط، الخصوصية، متقدم، إمكانية الوصول.
4. صوّر شاشة «الترقية» (Upgrade/Premium) التي تُظهر ما تضيفه النسخة المدفوعة. **لا تشترِ.**
5. اكتب: أقصى عدد «أجزاء» للتنزيل الواحد، وأقصى عدد تنزيلات في نفس الوقت في النسخة المجانية.
6. صوّر القائمة الرئيسية للتنزيلات والقائمة الجانبية.
7. اضغط مطولاً على أحد التنزيلات وصوّر القائمة. ثم صوّر قائمة «⋮» للصف. في المتصفح المدمج اضغط مطولاً على رابط ثم على صورة، وصوّر كل قائمة.
8. افتح «خصائص» (Properties) تنزيل مكتمل، وصوّر كل تبويب. إن كان عندك تورنت قانوني فصوّر تفاصيل التورنت أيضاً.
9. إذا ظهرت لك رسالة خطأ أو حالة (مثل «متوقف» أو «فشل») خلال الخطوات 6–8 فصوّرها. لا تتعمد إحداث أخطاء.
10. افتح كل قائمة من هذه وصوّرها وهي مفتوحة: إجراءات بلاطة الإعدادات السريعة (quick-settings tile)، وقائمة هويات المتصفح للتنزيل (user-agent)، وأقسام النسخ الاحتياطي والاستعادة، وإعدادات كل موقع في المتصفح.
11. **اختياري، فقط إن وافقت:** أضف رابط `ftp://` لملف مرخّص بحرية واكتب هل قبله 1DM ونزّله. إن لم توافق فتخطَّه.
12. أكمل أسطر قائمة التحقق التي فيها «تحقق أيضاً في 1DM».

**جدول التأكيد المطلوب (من DT-002):** كل سطر يبقى «مؤقتاً» حتى يُرى في التطبيق الأصلي.

| # | ما نريد تأكيده في 1DM الأصلي | الخطوة |
|---|---|---|
| 1 | شاشات الإعدادات الثماني موجودة بعناصرها | 2 |
| 2 | شاشات إعدادات المتصفح الست | 3 |
| 3 | ما تضيفه النسخة المدفوعة (صورة فقط) | 4 |
| 4 | حدود النسخة المجانية: الأجزاء والتنزيلات المتزامنة | 5 |
| 5 | الإصدار 20.0 أو أحدث | 1 |
| 6 | أن الميزات المعلّقة موجودة فعلاً في التطبيق الأصلي | 2–10 |
| 7 | القائمة الرئيسية، وقوائم الضغط المطول، والخصائص، وتفاصيل التورنت، ورسائل الخطأ | 6–9 |
| 8 | القوائم المبنية داخل الكود (البلاطة، وهويات المتصفح، والنسخ الاحتياطي، وإعدادات المواقع) | 10 |
| 9 | الجدولة وبصمات الملفات (hash) في النسخة المجانية | 4 (جزئياً) |
| 10 | التنزيل عبر FTP | 11 (اختياري) |

## الجزء 3: مقارنة ADM و1DM وFDM (نحو 45 دقيقة عمل، والانتظار حسب سرعة الإنترنت) | DT-004

**لماذا:** نضع أهداف الأداء لتطبيقنا على أساس ما تفعله هذه التطبيقات على هاتفك الحقيقي.

**استخدم Wi-Fi فقط، وليس بيانات الجوال.** هذا الجزء ينزّل الملف 9 مرات (نحو 4.5 غيغابايت). إذا كانت باقة الـ Wi-Fi محدودة فأخبرنا قبل البدء.

1. نفس الهاتف، ونفس شبكة Wi-Fi، وتطبيق بعد آخر. اترك الإعدادات الافتراضية.
2. **التشغيل الأول:** نزّل الملف في كل تطبيق، واكتب الوقت حتى الاكتمال.
3. **التشغيل الثاني:** عند منتصف التنزيل تقريباً، أغلق التطبيق بسحبه من قائمة التطبيقات الأخيرة. انتظر دقيقة ثم افتحه. اكتب: هل أكمل من حيث توقف، أم بدأ من جديد؟
4. **التشغيل الثالث:** ابدأ التنزيل ثم أطفئ الشاشة 10 دقائق. اكتب: هل استمر التنزيل؟
5. صوّر شاشة كل تنزيل مكتمل.
6. **إضافة لـ FDM:** صوّر إعدادات وضع السرعة/الحركة (traffic/speed mode) مع الأرقام الظاهرة لكل وضع، وصوّر إعدادات المشاركة (seeding) للتورنت.
7. أكمل أسطر قائمة التحقق التي فيها «تحقق أيضاً في FDM».

املأ هذا الجدول:

| التطبيق | الإصدار | وقت الاكتمال | استأنف بعد الإغلاق؟ نعم/لا | استمر والشاشة مطفأة؟ نعم/لا |
|---|---|---|---|---|
| ADM | | | | |
| 1DM | | | | |
| FDM | | | | |

وأضف: طراز الهاتف، وإصدار Android، وهل كان توفير البطارية مفعّلاً.

## الجزء 4: Turbo، الـ Wi-Fi وبيانات الجوال معاً (نحو 30 دقيقة) | DT-003

**تنبيه:** هذا الجزء يستهلك بيانات الجوال. إذا كانت باقتك محدودة فاستخدم ملفاً أصغر.

1. شغّل الـ Wi-Fi وبيانات الجوال معاً.
2. في Turbo فعّل خيار استخدام الشبكتين معاً.
3. ابدأ تنزيل الملف القانوني.
4. أثناء التنزيل افتح إعدادات Android ← الشبكة ← استخدام البيانات، واكتب: هل زاد استهلاك بيانات الجوال؟
5. صوّر شاشة Turbo التي تُظهر السرعة والاتصالات.
6. أطفئ الـ Wi-Fi أثناء التنزيل ثم أعد تشغيله. اكتب ماذا حدث: هل استمر التنزيل؟

## كيف ترسل النتائج (نحو 15 دقيقة)

1. اجمع الصور وورقة الملاحظات وجدول الجزء 3 لكل جزء في مجلده (`DT-001` …).
2. اضغط كل مجلد في ملف zip إن كانت الصور كثيرة.
3. أرسلها في **محادثة المشروع نفسها مع Claude** (المحادثة التي تتابع فيها المشروع)، واكتب في الرسالة: رقم الجزء، وطراز الهاتف، وإصدار Android.
4. يمكنك إرسال كل جزء عند انتهائه، ولا داعي لانتظار انتهاء الأجزاء كلها. أرسل الجزء 1 أولاً.
5. سيسجّل الفريق النتائج دليلاً من الفئة B («اختبار الراعي») مع التاريخ وإصدار التطبيق، ويغلق طلبات DT.

## اختبارات «spike» الاختيارية: لا شيء مطلوب منك الآن

يوجد في الملف `SPIKES/DEVICE_SPIKE_REQUESTS.md` نحو 20 اختباراً تقنياً على الأجهزة. **كلها تقريباً تحتاج نسخة تجريبية يبنيها مشروعنا، ولن نطلب منك تثبيت أي نسخة من مشروعنا قبل أن تُراجع في R0 (قرار D-083 (3)).** لذلك لا تنفّذ أياً منها الآن. ما يمكنك فعله اختيارياً، دون تثبيت أي شيء:

1. أخبرنا بالهواتف المتاحة لك أو لعائلتك: الشركة، والطراز، وإصدار Android، والذاكرة، وهل فيه منفذ بطاقة SD. سنحتاج لاحقاً إلى Samsung وXiaomi وHuawei وغيرها.
2. حدّد كمية بيانات الجوال التي توافق على استخدامها لاختبار الشبكتين لاحقاً (S10).
3. للتذكير، وليس اختبار هاتف: S13 صار «حفظ مفتاح التوقيع» (تجميد اسم الحزمة، وتوليد المفتاح، ونسختان احتياطيتان، وتجربة استرجاع)، ولا يوجد أي تسجيل لدى Google (D-077). وS12 يحتاج رأي المحامي (انظر `07_FEASIBILITY/Counsel_Brief.md`، السؤال C-19).

---

# English section

## Quick summary

We ask you to run simple checks on your phone **using genuine apps from Google Play only**. The aim is to confirm what competitor apps really contain. Some of our evidence is weak, and some came from a modified copy that is no longer accepted as evidence (D-082). No technical skill is needed: open screens, take screenshots, write a few notes.

- **Estimated total time: about 6 hours** (PM-1 estimate) on Wi-Fi of about 10 Mbit/s, and **up to about 10 hours** at about 2 Mbit/s. It does not have to be done in one sitting. Spread it over 2 or 3 days.
- **Order of importance:** Part 1 (ADM) matters most, then Part 2 (1DM), then Part 3 (comparison), then Part 4 (Turbo). If you have time for only one part, do Part 1.

## Ground rules (read first)

1. **Install apps from Google Play only.** Never install a "Premium", "Mod" or cracked copy from a website. Modified copies are not admissible evidence and no more will be requested or accepted (D-082 (1)).
2. **Do not buy anything and do not sign in** to any account in these apps (DT-001, DT-002). If you already own 1DM+ from Google Play, use it. Otherwise the free 1DM is enough.
3. **Do not download copyrighted material.** Use only a free, legal file, such as a Linux installation image (ISO) from the distribution's official website. If unsure, ask us for a link before you start.
4. **Do not install any build from this project.** You will not be asked to before R0 and its review (D-083 (3)).
5. If a screen or option does not exist, **that is useful information.** Write "not present" and move on.
6. Before sending, make sure screenshots show no personal data such as phone numbers, account names or private notifications. Crop or cover them.

## Part 0. Preparation (about 20 minutes)

1. **Phone:** one Android phone you normally use is enough. Part 4 needs a SIM with mobile data.
2. Write down the manufacturer and model, the Android version (Settings → About phone), the RAM if shown, and whether battery saver is on. If you have a second phone of another brand, note its model too, but do not repeat the tests on it.
3. Install from Google Play:
   - **ADM (Advanced Download Manager).** To check it is the right app: app page → ⋮ → Share. The link must end in `id=com.dv.adm`.
   - **1DM** (and 1DM+ only if you already own it). Note the publisher name shown under the app title.
   - **FDM (Free Download Manager).**
   - **Turbo Download Manager.** The requested package is `com.okythoos.android.tdmpro`. If it is a paid app, do not buy it. Tell us and skip Part 4.
4. Prepare the link to one legal file of about 500 MB (a Linux ISO from its official site). Use **the same file** in every test.
5. Make one folder per part: `DT-001`, `DT-002`, `DT-003`, `DT-004`.

**Screenshot names:** `DT-001_01.png`, `DT-001_02.png` and so on. In your notes, write next to each number what it shows (for example "DT-001_07 = Torrent settings, second half").

## Part 1 (most important). ADM: all settings and the checklist (about 1 h 45 min). DT-001

**Why first:** 13 features are counted as "in ADM" (the T0 minimum), but their evidence is weak. 45 features planned for the first releases (R1a/R1b) also have weak evidence. These are recorded exceptions until this test settles them (D-088 (1); Feature_Prioritization.md §17.3; the roadmap re-checks them before the R1a freeze).

**A. Screenshots (about 1 hour):**
1. Open ADM → menu → About. Screenshot the version number.
2. Open every Settings screen and screenshot it. Scroll and screenshot again until the bottom. The screens are Downloading, Torrent, Automation, Scheduler, Interface, Notifications, Browser, Data/Backup and Cataloging.
3. Screenshot the Site Manager and a connection-profile editor if there is one.
4. Start downloading the legal file. Long-press it → Edit. Screenshot the whole editor.
5. Long-press a finished download and screenshot the menu. Do the same for a torrent if you have a legal one (for example a Linux distribution).
6. In ADM's built-in browser, open a page with a free public video and screenshot the media list it captures, if one appears.
7. Open each slider or list setting once and screenshot it open. This shows the ranges and choices.

**B. Checklist (about 45 minutes):** the annex at the end of this file has 54 lines. For each line, write **Yes / No / Not sure** in your notes, with the screenshot number if there is one. Start with Group A (5 lines), which matters most. Lines marked "also check in FDM / 1DM" are done during Part 2 or Part 3, not now.

## Part 2. Genuine 1DM (about 1 h 15 min). DT-002

**Why:** 680 planned features came only from a modified 1DM+ copy. They are held and schedule nothing until seen in the genuine app (D-079 (5); D-082 (1)).

1. Open 1DM → About. Screenshot the version (20.0 or newer).
2. Screenshot each Settings screen to the bottom: General, Advanced, Automation, Notifications, Overlay, Proxy, Retry, Torrent.
3. Screenshot the built-in browser's settings: General, Display, Media, Privacy, Advanced, Accessibility.
4. Screenshot the "Upgrade"/premium screen that lists what the paid version adds. **Do not buy.**
5. Write down the maximum number of parts per download and of simultaneous downloads in the free version.
6. Screenshot the main download list and the navigation drawer.
7. Long-press a download row and screenshot the menu. Then open its "⋮" row menu and screenshot it. In the built-in browser, long-press a link, then an image, and screenshot each menu.
8. Open a finished download's Properties and screenshot every tab. If you have a legal torrent, screenshot its Torrent details too.
9. Screenshot any status or error message you see during steps 6–8 (for example "paused" or "failed"). Do not cause errors on purpose.
10. Open each of these lists and screenshot it open: the quick-settings tile action choices, the downloader user-agent list, the backup/restore categories, and the per-site settings list in the browser.
11. **Optional, only if you agree:** add an `ftp://` link to a freely licensed file and note whether 1DM accepts and downloads it. If you do not agree, skip it. That item then stays UNKNOWN.
12. Complete the checklist lines marked "also check in 1DM".

**Confirmation table (from DT-002):** each line stays provisional until seen on the genuine app.

| # | To confirm on genuine 1DM | Step |
|---|---|---|
| 1 | The eight settings screens exist with their items | 2 |
| 2 | The six browser settings screens | 3 |
| 3 | What the paid version adds (screenshot only) | 4 |
| 4 | Free-version limits: parts and simultaneous downloads | 5 |
| 5 | Version 20.0 or newer | 1 |
| 6 | The held features exist in the genuine app | 2–10 |
| 7 | Main list, long-press menus, Properties, Torrent details, error and status messages | 6–9 |
| 8 | Lists built in code (tile, user-agents, backup categories, per-site settings) | 10 |
| 9 | Scheduler and file hashes in the free build | 4 (partly) |
| 10 | FTP download | 11 (optional) |

## Part 3. ADM, 1DM and FDM compared (about 45 min of your time, plus download waiting). DT-004

**Why:** our performance targets are set from what these apps do on your real phone.

**Use Wi-Fi only, not mobile data.** This part downloads the file 9 times (about 4.5 GB). If your Wi-Fi allowance is limited, tell us before starting.

1. Same phone, same Wi-Fi, one app after another. Keep default settings.
2. **Run 1:** download the file in each app and note the time to finish.
3. **Run 2:** at about half-way, close the app by swiping it away from Recents. Wait 1 minute, then reopen it. Note whether it resumed or restarted.
4. **Run 3:** start the download, then turn the screen off for 10 minutes. Note whether it kept downloading.
5. Screenshot each finished download.
6. **Extra for FDM:** screenshot the traffic/speed-mode settings (the numbers shown for each mode) and the torrent seeding settings.
7. Complete the checklist lines marked "also check in FDM".

Fill in this table:

| App | Version | Time to finish | Resumed after closing? yes/no | Continued with screen off? yes/no |
|---|---|---|---|---|
| ADM | | | | |
| 1DM | | | | |
| FDM | | | | |

Add: phone model, Android version, battery saver on or off.

## Part 4. Turbo: Wi-Fi and mobile data together (about 30 minutes). DT-003

**Note:** this part uses mobile data. If your bundle is limited, use a smaller legal file.

1. Turn on Wi-Fi and mobile data together.
2. In Turbo, turn on the option to use both networks at once.
3. Start the legal test download.
4. While it runs, open Android Settings → Network → Data usage. Note whether mobile data use increased.
5. Screenshot Turbo's download screen showing speed and connections.
6. Turn Wi-Fi off during the download, then on again. Note what happened: did the download survive?

## How to send the results (about 15 minutes)

1. Put each part's screenshots, notes and (for Part 3) the table in its folder (`DT-001` …).
2. Zip each folder if there are many files.
3. Send them in **the same project conversation with Claude** where you follow the project. In the message, write the part number, phone model and Android version.
4. Send each part as soon as it is done. You do not need to wait for all four. Send Part 1 first.
5. The team records the results as evidence class B ("sponsor's test") with the date and app version, and fills in the "Result" table of each DT file.

## Time estimate (PM-1 estimate, not measured)

| Part | Your active time | Waiting (downloads) | Note |
|---|---|---|---|
| 0 Preparation | 20 min | — | Installing four apps |
| 1 ADM (DT-001) | 1 h 45 min | short | Screenshots about 1 h, checklist about 45 min |
| 2 1DM (DT-002) | 1 h 15 min | short | +10 min if you do the optional FTP step |
| 3 Comparison (DT-004) | 45 min | about 1 h at 10 Mbit/s; about 5 h at 2 Mbit/s | 9 downloads of about 500 MB. Run 3 needs at least 10 min per app |
| 4 Turbo (DT-003) | 30 min | short | Uses mobile data |
| Sending | 15 min | — | |
| **Total** | **about 5 h active** | **+1 h to 5 h** | **About 6 h at 10 Mbit/s; up to about 10 h at 2 Mbit/s** |

## Optional device spikes: nothing is needed from you now

`SPIKES/DEVICE_SPIKE_REQUESTS.md` lists about 20 technical device tests (S1–S20). **Almost all of them need a test build made by this project. You will never be asked to install an unreviewed build from this project before R0 (D-083 (3)).** So none of them should be run now.

| Spike | What it needs | Can you do it now? |
|---|---|---|
| S1, S2 (device part), S3, S4, S5, S6, S7, S8, S9, S10, S15, S16 (device part), S17, S19, S20 | A project test build on one or more phones (Pixel, Samsung, Xiaomi, Huawei, Oppo/realme; SD card or USB-OTG for S1/S19; Android 17 and 4 GB RAM for S17) | **No.** Waits for a reviewed build after R0 |
| S11 | A build machine with the Android NDK, then one 16 KB-page phone | No. Team work |
| S12 | A lawyer's written opinion, not a phone | See `07_FEASIBILITY/Counsel_Brief.md` C-19 |
| S13 | Formerly registration from Yemen. Now reduced to **key custody**: freeze package names, generate the signing keys, keep two backups, test recovery once. No Google registration (D-077; Dependency_Map S13) | A sponsor action, not a phone test |
| S18 | ADM, 1DM and FDM baseline on the team's own server | Part 3 (DT-004) and Part 1 (DT-001) above are the version you can do now |

What you **may** do now, optionally, without installing anything:
1. Tell us which phones you or your family have: brand, model, Android version, RAM, and whether there is an SD-card slot. S1, S6, S8, S17 and S19 need several manufacturers.
2. Tell us how much mobile data you would approve for the later two-network test (S10 needs "a metered-data budget approved by the sponsor").

Note for the team: S4's text in `SPIKES/DEVICE_SPIKE_REQUESTS.md` still mentions yt-dlp-ejs and EJS solve time. ADR-010 excluded the challenge solver on 2026-11-18, so S4 must be reworded before it is ever requested.

---

# Annex. Checklist for Part 1 (ADM) / قائمة التحقق للجزء 1

For each line write **Yes / No / Not sure** and the screenshot number. "Skip" lines cannot be seen on a screen. The team will settle them another way.
لكل سطر اكتب **نعم / لا / غير متأكد** ورقم الصورة. أسطر «تخطَّ» لا يمكن رؤيتها على الشاشة.

## Group A: do first (T0 status itself unproven, W4) / المجموعة أ: ابدأ بها

| # | Row | ما تبحث عنه في ADM | What to look for in ADM | Also check in |
|---|---|---|---|---|
| 1 | C-0062 | الضغط على تنزيل يوقفه أو يشغّله، والضغط على تنزيل مكتمل يفتحه | Tapping a download starts or stops it; tapping a finished one opens it | — |
| 2 | B-0579 | فتح الملف المكتمل بتطبيق تختاره («فتح بواسطة») | Open a finished file with an app you choose ("Open with") | — |
| 3 | C-0142 | إعدادات Android ← التطبيقات ← ADM ← الإشعارات: هل توجد عدة فئات إشعارات؟ صوّرها | Android Settings → Apps → ADM → Notifications: several notification categories? Screenshot | — |
| 4 | C-0206 | لا شيء تفعله: صور الشاشة الرئيسية تكفي | Nothing to do: your main-screen screenshots are enough | — |
| 5 | C-0467 | اختياري: شغّل TalkBack (الإعدادات ← إمكانية الوصول). هل يقرأ أزرار ADM بأسماء مفهومة؟ افعل ذلك فقط إن كنت مرتاحاً لاستخدامه | Optional: turn on TalkBack (Settings → Accessibility). Does it read ADM's buttons with clear names? Only if you are comfortable using it | — |

## Group B: the 13 T0 exceptions (D-088 (1)) / المجموعة ب: الاستثناءات الـ 13

| # | Row | ما تبحث عنه في ADM | What to look for in ADM | Also check in |
|---|---|---|---|---|
| 6 | A-0269 | اختيار هوية المتصفح: جوال أو كمبيوتر | Choice of mobile or desktop "User-Agent" (browser identity) | FDM |
| 7 | A-0271 | قائمة جاهزة من هويات المتصفح للاختيار منها | A ready list of User-Agent presets | — |
| 8 | A-0272 | إضافة ترويسات (headers) مخصصة للتنزيل | Adding custom request headers to a download | — |
| 9 | ADM-0551 | تخطَّ (جدول داخلي لأنواع الملفات) | Skip (internal file-type table) | — |
| 10 | ADM-0552 | تخطَّ (ترميز نص داخلي) | Skip (internal text encoding) | — |
| 11 | C-0452 | شارك رابطاً من Chrome إلى ADM: هل تسمح شاشة الإضافة باختيار مجلد الحفظ؟ صوّرها | Share a link from Chrome to ADM: does the add screen let you choose the save folder? Screenshot | — |
| 12 | C-0453 | تخطَّ إلا إذا ظهر حقل «headers» في نفس الشاشة | Skip unless a "headers" field shows on that same screen | — |
| 13 | A-0156 | ذكر «m3u8» أو «HLS» في الإعدادات أو قائمة الوسائط في المتصفح | "m3u8" or "HLS" in settings or in the browser's media list | — |
| 14 | A-0157 | ذكر «mpd» أو «DASH» | "mpd" or "DASH" mentioned | — |
| 15 | B-0355 | قائمة الوسائط في المتصفح تعرض ملفات فيديو أو صوت عادية (مثل mp4) | Browser media list shows plain video or audio files (e.g. mp4) | — |
| 16 | C-0013 | كل صف في القائمة يعرض السرعة والحجم والوقت المتبقي | Each list row shows speed, size and time left | — |
| 17 | C-0063 | الضغط المطوّل يفتح قائمة خيارات | Long-press opens a menu | — |
| 18 | C-0151 | إشعارات عند الاكتمال وعند الانتظار في الطابور وعند الفشل (الإعدادات ← الإشعارات) | Notifications for finished, queued and failed (Settings → Notifications) | — |

## Group C: the rest of the 45-row weak-evidence list (Feature_Prioritization.md §17.3) / المجموعة ج: بقية القائمة

| # | Row | ما تبحث عنه في ADM | What to look for in ADM | Also check in |
|---|---|---|---|---|
| 19 | A-0047 | استئناف تلقائي بعد خطأ أو انقطاع الاتصال | Auto-resume after an error or lost connection | FDM |
| 20 | A-0064 | إعادة المحاولة تلقائياً عند الفشل (وعددها) | Automatic retry on failure (and how many times) | — |
| 21 | A-0075 | التوقف بعد عدد كبير من الأخطاء | Stop after "too many errors" | — |
| 22 | A-0136 | ماذا يحدث عند إضافة نفس الرابط مرة ثانية (إعداد) | What to do with a duplicate link (setting) | — |
| 23 | A-0223 | انتظار الـ Wi-Fi للملفات الأكبر من حجم معين | Wait for Wi-Fi for files above a set size | — |
| 24 | A-0246 | وكيل (proxy) لتنزيل واحد في شاشة التعديل | A proxy for a single download (Edit screen) | — |
| 25 | A-0270 | هوية متصفح لتنزيل واحد في شاشة التعديل | A User-Agent for a single download (Edit screen) | — |
| 26 | A-0343 | عند إضافة تورنت: اختيار ملفات أو مجلدات بعينها | When adding a torrent: choose which files or folders | — |
| 27 | A-0380 | تشغيل المشاركة (seeding) أو إيقافها | Turn seeding on or off | — |
| 28 | ADM-0226 | إعدادات التورنت: الاتصالات الواردة (أو المنفذ port) | Torrent settings: incoming connections (or port) | FDM |
| 29 | A-0512 | أزرار تشغيل الكل / إيقاف الكل / إيقاف مؤقت للكل | Start all / stop all / pause all | — |
| 30 | A-0514 | عدد مختلف للتنزيلات المتزامنة على بيانات الجوال | A separate limit of simultaneous downloads on mobile data | — |
| 31 | A-0543 | تغيير ترتيب التنزيلات في الطابور يدوياً | Reorder the queue by hand | — |
| 32 | B-0075 | خيار الجدولة («ابدأ لاحقاً») في شاشة إضافة تنزيل | Scheduler ("start later") option in the add-download screen | — |
| 33 | B-0087 | أضف نفس الرابط مرتين: هل تظهر رسالة؟ صوّرها | Add the same link twice: does a dialog appear? Screenshot | — |
| 34 | B-0088 | تحذير بأن الخادم لا يدعم الاستئناف (صوّره إن ظهر فقط) | Warning that the server cannot resume (screenshot only if seen) | FDM |
| 35 | B-0110 | إضافة مجموعة روابط بنمط فيه * | Add a batch of links with a * pattern | — |
| 36 | B-0221 | مانع النوافذ المنبثقة في إعدادات المتصفح | Pop-up blocker in browser settings | — |
| 37 | B-0366 | تحويل ملفات TS إلى MP4 | Convert TS files to MP4 | FDM |
| 38 | B-0496 | حساب بصمة MD5 لملف مكتمل | MD5 checksum of a finished file | — |
| 39 | B-0497 | حساب بصمة SHA-1 | SHA-1 checksum | — |
| 40 | B-0556 | تحذير بأن الملف نُزّل من قبل | Warning that the file was already downloaded | — |
| 41 | B-0595 | جدولة مرة واحدة أو متكررة | One-time or repeating schedule | — |
| 42 | B-0599 | اختياري: اضبط جدولة، أعد تشغيل الهاتف. هل بقيت الجدولة؟ | Optional: set a schedule, restart the phone. Is it still there? | FDM |
| 43 | B-0642 | الخروج من التطبيق عند اكتمال التنزيلات | Exit the app when downloads finish | — |
| 44 | B-0653 | خيارات «عند الاكتمال» لتنزيل واحد | "On completion" options for a single download | — |
| 45 | C-0071 | زر «+» العائم، وإعداد لإخفائه | Floating "+" button, and a setting to hide it | FDM |
| 46 | C-0193 | أثناء التنزيل: هل يعرض الإشعار الدائم السرعة والعدد؟ صوّره | During a download: does the ongoing notification show speed and count? Screenshot | FDM |
| 47 | C-0222 | صوّر أيقونة التطبيق على الشاشة الرئيسية | Screenshot the app icon on the home screen | 1DM |
| 48 | C-0235 | رابط أو ذكر لـ«ساعد في الترجمة» في «حول» أو الإعدادات | A "help translate" link or mention in About or Settings | 1DM, FDM |
| 49 | C-0238 | اجعل لغة الهاتف العربية: هل يظهر ADM بالعربية؟ هل يوجد اختيار للأرقام (١٢٣ أو 123)؟ صوّر | Phone language set to Arabic: is ADM in Arabic? Is there a numeral choice (١٢٣ or 123)? Screenshot | — |
| 50 | C-0367 | نصوص إرشاد أو تحذير صغيرة تحت خيارات الإعدادات | Small tips or warnings under settings options | FDM |
| 51 | C-0388 | تخطَّ (يتعلق بما داخل التطبيق) | Skip (concerns the app's internals) | — |
| 52 | C-0468 | اجعل حجم خط الهاتف الأكبر، وصوّر شاشة ADM الرئيسية | Set the phone's font size to largest; screenshot ADM's main screen | — |
| 53 | C-0473 | خيار «التحقق من التحديثات» داخل التطبيق | "Check for updates" inside the app | FDM |
| 54 | C-0511 | تخطَّ (يتعلق بسياسات المتاجر) | Skip (concerns store policy) | 1DM (skip) |

Group A 5 + Group B 13 + Group C 36 = 54 lines. That is the 13 T0 exceptions plus the 45-row list, minus 4 rows that are in both (A-0269, ADM-0551, ADM-0552, C-0151).
