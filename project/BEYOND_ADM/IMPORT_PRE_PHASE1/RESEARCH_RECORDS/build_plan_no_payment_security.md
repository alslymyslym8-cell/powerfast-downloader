# خطة البناء الكاملة لمدير تنزيلات Android / Complete Build Plan for an Android Download Manager

التاريخ: 18 نوفمبر 2026. المرحلة: تخطيط يسبق البرمجة. لا يوجد كود في هذه الوثيقة.
المُعِدّ: فريق المعمارية والتخطيط (معماري Android، مهندس محرك وشبكات، مهندس أمن، قائد جودة، مدير إصدارات، مدير منتج).

**مصادر الوثيقة.** تقارير الفرق 1–8 ومراجعات المجالس A و B و C في `/home/claude/research/`. حيث صحّح مجلسٌ فريقاً اعتمدنا قول المجلس. لم نُجرِ بحثاً جديداً على الويب.

**مفتاح الوسوم.**

| الوسم | المعنى |
|---|---|
| بلا وسم | حقيقة أكّدها أحد المجالس أو مصدر أولي ورد في التقارير |
| **[غ.م]** | غير مُتحقَّق منه. لا يُبنى عليه قبل اختبار أو مصدر |
| **[تقدير]** | حكم هندسي أو رقم تقديري من هذا الفريق |
| **[محامٍ]** | يحتاج رأي محامٍ قبل الاعتماد. لا شيء هنا مشورة قانونية |

**تنبيه على خط الأساس.** المجلس A رفض تقرير Team 1 كخط أساس كامل لـ ADM. الصفوف المؤكَّدة فيه صحيحة، لكن شاشات الإعدادات لم تُحصَ من التطبيق نفسه. لذلك تبدأ Phase 0 بجرد ADM على جهاز حقيقي. قائمة تكافؤ ADM النهائية تصدر بعد ذلك الجرد لا قبله.

---

> ملاحظة: أُزيلت أقسام الدفع ونموذج الربح ومراجعة الأمان من هذه النسخة بطلب صاحب المشروع (18 نوفمبر 2026).

## 1. تعريف المنتج / Product Definition

### 1.1 الرؤية / Vision

مدير تنزيلات واحد على Android يجمع الملفات والـ streams والـ torrents في طابور واحد وجدول واحد وميزانية بيانات واحدة. يعمل جيداً على اتصال ضعيف ومتقطع ومكلف. واجهته عربية أولاً. يُوزَّع كـ APK خارج Google Play.

الحد الأدنى للنطاق: كل ميزة موجودة في أي مدير تنزيلات. الترتيب: تكافؤ ADM، ثم بقية تطبيقات Android، ثم أدوات سطح المكتب (IDM، JDownloader، aria2، عملاء torrent، التقاط الوسائط بأسلوب yt-dlp)، ثم ميزات أصلية.

### 1.2 المستخدمون المستهدفون / Target Users

| الشريحة | الحاجة الأولى | الدليل في التقارير |
|---|---|---|
| مستخدم يمني بباقة صغيرة محدودة المدة | استئناف مضمون، تحكم في الصرف، جدولة ذكية | Team 8 §2.1: باقات 3–25 GB بصلاحية محدودة؛ سرعات بين 1.3 و 8.5 Mbps بحسب المصدر؛ انقطاع كهرباء طويل |
| صاحب هاتف ضعيف (2 GB RAM، تخزين صغير، SD card) | استهلاك ذاكرة منخفض، كتابة سليمة على SD | Team 8 الحاجتان 10 و 11 |
| مستخدم ADM/1DM الحالي | نفس الميزات بلا إعلانات وبلا توقف في الخلفية | Team 1 §3؛ Team 8 الحاجتان 1 و 12 |
| مستخدم متقدم | بروتوكولات كثيرة، API، تحكم عن بعد، قواعد أتمتة | Team 8 الحاجتان 16 و 18 |
| مستخدم قارئ الشاشة | تجربة TalkBack كاملة بالعربية | مجلس C: الابتكار 49 «غير موجود كميزة مصمَّمة» |

قيد مهم: الأدلة على الطلب ضعيفة. لم يُقرأ Reddit ولا XDA ولا 4PDA ولا المنتديات العربية. أولويات Team 8 فرضيات لا نتائج (مجلس C، التصحيح C20). بيانات إصدارات Android وموديلات الهواتف في اليمن غير موجودة في أي تقرير **[غ.م]**.

### 1.3 المبادئ الحاكمة / Guiding Principles

1. **الموثوقية أولاً / Reliability first.** لا يضيع بايت مؤكَّد. كل تنزيل يُستأنف بعد قتل العملية أو انقطاع الكهرباء. الميزة التي تهدد الاستئناف تُؤجَّل.
2. **الاتصال الضعيف أولاً / Weak-connectivity first.** نختبر على 1 Mbps مع فقد حزم قبل الاختبار على Wi-Fi سريع. كل قرار افتراضي يحترم الاتصال المحدود (metered).
3. **العربية أولاً / Arabic-first.** العربية لغة إطلاق مع الإنجليزية. RTL وTalkBack بالعربية شرطا قبول لا تحسينات لاحقة.
4. **بلا إعلانات وبلا تتبع.** لا ads SDK ولا analytics في البناء الأساسي. الإعلانات هي الشكوى الأولى في مراجعات ADM و 1DM.
5. **أقل صلاحيات ممكنة.** الصلاحيات الحساسة اختيارية وتُطلب في سياقها.
6. **محرك مملوك لنا.** منطق التقسيم والاستئناف والجدولة ملكية فكرية للمنتج ولا يعتمد على مكوّن GPL.
7. **الصدق مع المستخدم.** رسائل خطأ بلغة بسيطة مع حل مقترح. لا ادعاءات سرعة بلا قياس منشور.

### 1.4 خارج النطاق صراحةً / Explicit Non-Goals

| البند | السبب |
|---|---|
| تجاوز DRM (Widevine، PlayReady، FairPlay) أو فك تشفير بمفاتيح يلصقها المستخدم | محظور قانوناً (17 U.S.C. §1201 وما يماثله). التطبيق يكشف الحماية ويرفض مع شرح |
| فهرسة أو بحث عن محتوى، قوائم «الأكثر تنزيلاً»، بحث torrent مُعَدّ مسبقاً لمواقع قرصنة | يرفع خطر المسؤولية التبعية (Team 5 §6، Team 7 §7.3) |
| قراءة SMS أو USSD، خدمة Accessibility، مستمع الإشعارات، Device Admin | Play Protect يحجب تثبيت APK جانبي يطلبها في أسواق محددة (مجلس C، V37). الابتكاران 16 و 33 بصيغة SMS محذوفان |
| إعلانات، toolbars مرفقة، تعدين | سمعة أمنية سيئة موثقة (µTorrent) |
| أسماء أو شعارات خدمات طرف ثالث في اسم التطبيق أو تسويقه | وضعية قانونية: مدير تنزيلات عام |
| شبكة P2SP أو «تنزيل سحابي» يملكه البائع على طريقة Xunlei | يحتاج بنية خوادم وتكلفة متكررة. يُعاد بحثه فقط إن اختار العميل نموذج اشتراك |
| Android Auto / Automotive | ليست فئة مسموحة ولا قيمة للمستخدم أثناء القيادة **[غ.م]** |
| iOS | خارج العقد الحالي |

استثناءات التكافؤ تُسجَّل في «سجل الاستثناءات» مع السبب. لا تُحذف ميزة من القائمة بصمت.

---

## 2. قرارات على العميل اتخاذها قبل تجميد المعمارية / Client Decisions Before Architecture Freeze

القرارات D1 و D3 و D6 تغيّر حدود الموديولات ويجب حسمها في Phase 0.

### 2.1 القرار D1: استراتيجية الترخيص / Licence Strategy

حقائق مؤكَّدة من المجلس B:

- youtubedl-android هو GPL-3.0. الـ FFmpeg المرفق به بناء GPL-3.0 (فيه x264 و x265). NewPipe Extractor هو GPL-3.0-or-later. aria2 هو GPL-2.0-or-later مع استثناء OpenSSL. gallery-dl و par2cmdline و NZBGet هي GPL-2.0. yajsync و HTTrack و Seeker هي GPL-3.0. cobalt و SingleFile هما AGPL-3.0.
- yt-dlp نفسه (المصدر والـ wheel) تحت Unlicense. ملفات PyInstaller الجاهزة فقط هي GPLv3+. Chaquopy هو MIT. QuickJS-NG و Deno هما MIT.
- libtorrent هو BSD 3-clause. libtorrent4j و jlibtorrent هما MIT.
- قراءة المجلس B: منتج مغلق ممكن لمحرك torrent، وممكن للاستخراج إذا شُغِّل yt-dlp عبر Python runtime متساهل الترخيص بدل youtubedl-android. هذا يحتاج محامياً **[محامٍ]**.

| الخيار | ما يتيحه | ما يخسره أو يكلّفه | أثره على نموذج العمل |
|---|---|---|---|
| (أ) التطبيق كله GPL-3.0 مفتوح المصدر | ربط youtubedl-android و NewPipe Extractor و aria2 و gallery-dl مباشرة. إعادة استخدام كود Seal و YTDLnis و LibreTorrent. مسار «open-source registry» في التحقق من المطوّر قد ينطبق (تفاصيله لم تُقرأ **[غ.م]**) | يجب عرض المصدر لكل مستلم. أي أحد يعيد البناء بلا دفع. نسخ مقلَّدة قانونية | تبرعات أو خدمات فقط. Pro unlock ضعيف جداً |
| (ب) نواة مغلقة + plugin اختياري GPL يُوزَّع منفصلاً | النواة ملكية خاصة. تغطية مواقع بمستوى yt-dlp عبر الـ plugin. حجم APK الأساسي صغير. الاستخراج الخاص بالمواقع خارج النواة قانونياً | كفاية الفصل قانونياً غير محسومة وتعتمد على مدى «حميمية» الواجهة **[محامٍ]**. حزمتان للتسجيل والتوقيع والتحديث. خطوة تثبيت إضافية للمستخدم | يسمح بـ Pro unlock وبالتبرعات معاً |
| (ج) مغلق بلا أي مكوّن GPL | لا سؤال GPL إطلاقاً | يخسر: youtubedl-android، NewPipe Extractor، aria2 مضمَّناً، gallery-dl، rsync عبر yajsync، إصلاح PAR2 عبر par2cmdline، x264/x265 في FFmpeg، HTTrack، Seeker. ولا يستطيع استعمال SingleFile أو cobalt (AGPL). يبقى له: yt-dlp عبر Chaquopy (جهد التكامل **[غ.م]**)، التقاط عام لـ HLS/DASH، Media3، FFmpeg ببناء LGPL خاص | مثل (ب) لكن بتغطية أضعف أو بتكلفة صيانة أعلى |

**التوصية: (ب).** نواة مغلقة تعتمد مكتبات متساهلة فقط، مع «Extractor Pack» اختياري مفتوح المصدر GPL-3.0 في حزمة APK مستقلة تتحدث مع النواة عبر IPC موثَّق ومفتوح. الأسباب:

1. يحفظ خيارات العميل التجارية كلها ما دام لم يحسم نموذج العمل.
2. يعزل الخطر القانوني للاستخراج الخاص بالمواقع عن النواة (حكم هامبورغ في قضية youtube-dl/Uberspace).
3. يحل تعارض الحجم: هدف 25 MB للـ APK الأساسي لا يتوافق مع Python و JavaScript runtime و FFmpeg إلا إذا كانت اختيارية (مجلس C، X16).

شرطان: مراجعة محامٍ للفصل قبل كتابة الـ plugin. وخطة بديلة جاهزة: إن رفض المحامي الفصل، يُبنى الـ pack من مكوّنات متساهلة فقط (مصدر yt-dlp + Chaquopy + QuickJS-NG + FFmpeg LGPL خاص) فيسقط سؤال GPL. الواجهة بين النواة والـ pack واحدة في الحالتين، فلا تتغير المعمارية.

### 2.3 القرار D3: التسجيل في Google Developer Verification

حقائق مؤكَّدة:

- بدأ الإنفاذ في 30 سبتمبر 2026 في البرازيل وإندونيسيا وسنغافورة وتايلاند، وللتثبيت من سبعة متاجر مشاركة فقط. التثبيت الجانبي المباشر غير متأثر حالياً. التعميم العالمي «2027 وما بعد» بلا تاريخ.
- ينطبق على الأجهزة المعتمدة بـ Android 8 (API 26) فأعلى، هواتف وأجهزة لوحية.
- التوزيع الكامل: 25 USD مرة واحدة. الفرد يحتاج هوية حكومية بصورة، وإثبات عنوان، وبريداً وهاتفاً مُتحقَّقين برمز. المنظمة تحتاج D-U-N-S (حتى 28 يوماً) وموقعاً مُتحقَّقاً.
- التوزيع المحدود: مجاني بلا هوية، بحد 20 جهازاً.
- فقدان مفتاح التوقيع يعني استحالة تسجيل الحزمة. عند تنازع اسم الحزمة تُعطى الأولوية للمفتاح الأكثر تثبيتاً ثم للأسبق تسجيلاً.
- التطبيق غير المسجَّل بعد التعميم: ADB أو «advanced flow» بانتظار يوم كامل، والتحديثات تفشل إذا كان الـ flow مغلقاً.
- المطوّرون في دول خاضعة لعقوبات شاملة لا يستطيعون التحقق. Google لا تسمّي الدول. عقوبات اليمن الأمريكية قائمة أسماء (list-based) لا شاملة. اليمن مدعوم في تسجيل Play. قبول اليمن في Android Developer Console وطريقة دفع الرسم منه **[غ.م]**.

| الخيار | العواقب |
|---|---|
| التسجيل كفرد | يربط الهوية القانونية للعميل بتطبيق قادر على التقاط الوسائط. الأهلية والدفع من اليمن **[غ.م]** |
| التسجيل عبر حساب Play Console | اليمن مدعوم. يخضع لإنفاذ حسابات Play |
| توزيع محدود فقط | يصلح للاختبار لا للمنتج |
| عدم التسجيل | يعمل اليوم خارج الدول الأربع والمتاجر السبعة. بعد التعميم يخسر معظم المستخدمين الجدد وتتعطل التحديثات |

**التوصية: سجِّل الآن.** الخطوات بالترتيب:

1. جمِّد اسم الحزمة النهائي للنواة وللـ Extractor Pack فوراً.
2. ولِّد مفتاح التوقيع وانسخه احتياطياً (القسم 9.1) قبل أي APK عام.
3. نفِّذ محاولة تسجيل حية من موقع العميل (Spike S13). المسار الأول: حساب Play Console كفرد لأن دعم اليمن فيه مؤكَّد. المسار الثاني بالتوازي: منظمة أجنبية إن قرر العميل إنشاء كيان.
4. استخدم التوزيع المحدود للمختبرين إلى أن يكتمل التسجيل.

لا تعتمد الخطة على مسار واحد. Google قد ترفض أو تسحب التسجيل. لذلك تبقى قنوات لا تمر بالتحقق (Huawei بلا GMS **[غ.م]**، ADB، شرح الـ advanced flow) موثَّقة في موقع الدعم.

### 2.4 القرار D4: محرك المتصفح المدمج / Built-in Browser Engine

| المعيار | Android System WebView | GeckoView |
|---|---|---|
| الحجم | صفر (جزء من النظام، يتحدث تلقائياً) | نحو 50–80 MB لكل ABI **[غ.م]** |
| الترخيص | جزء من النظام | MPL-2.0 **[غ.م]** (المجلس C لم يجد نص الترخيص في الصفحة) |
| التقاط الوسائط | `shouldInterceptRequest` يعطي URL والطريقة والـ headers دون جسم الطلب. `blob:` و MSE ليست روابط قابلة للتنزيل فيُلتقط الـ manifest أو تُحقن JS hooks | قدرته على اعتراض الطلبات للالتقاط **[غ.م]** |
| الإضافات | لا يوجد extension API | WebExtensions حقيقية مع native messaging |
| حظر الإعلانات | محرك خارجي (adblock-rust، MPL-2.0، يحتاج JNI wrapper) | عبر إضافات |
| ملاءمة الأجهزة الضعيفة | جيدة | ضعيفة بسبب الحجم والذاكرة **[تقدير]** |

**التوصية: WebView في البناء الأساسي.** GeckoView يُقيَّم في Phase 4 كـ flavour اختياري منفصل لمن يريد إضافات. شرط معماري: موديول المتصفح يتعامل مع المحرك عبر واجهة `BrowserEngine`، فلا يتسرب نوع WebView إلى بقية الكود.

### 2.5 القرار D5: Kotlin Multiplatform أم Android فقط

حقائق: KMP مستقر على Android و desktop JVM و iOS. Room و DataStore و ViewModel لها إصدارات KMP. OkHttp هو JVM/Android فقط (أسقط KMP قبل 5.0).

| الخيار | الإيجابيات | السلبيات |
|---|---|---|
| Android فقط (Kotlin + Compose) | أبسط بناء. وصول مباشر لكل API. أسهل توظيفاً وأسهل لوكلاء AI | نسخة سطح المكتب لاحقاً تحتاج عملاً إضافياً إن اختلط المحرك بـ Android |
| KMP كامل مع Compose Multiplatform | محرك يُكتب مرة. سطح مكتب بتكلفة منخفضة لأن الهدفين JVM | تعقيد بناء أعلى. iOS يحتاج HTTP engine آخر. ثغرات Compose desktop (tray، حوارات ملفات) |
| وسط: Android أولاً بنواة Kotlin/JVM نقية | النواة تعمل وتُختبر على JVM العادي بلا محاكي. الباب مفتوح لسطح المكتب | يتطلب انضباطاً: لا `android.*` في موديولات النواة، يُفرض بقاعدة في CI |

**التوصية: الخيار الوسط.** موديولات `engine-core` و `rules-core` و `pipeline-core` تُكتب Kotlin/JVM نقية خلف واجهات (`Transport`، `StorageBackend`، `Clock`، `Journal`). الواجهة Compose على Android فقط. يُفعَّل KMP رسمياً عندما يموَّل هدف سطح المكتب. الفائدة فورية: حزمة اختبار الاستئناف تعمل على JVM بسرعة مع خادم حقن الأعطال.

### 2.6 القرار D6: أدنى إصدار Android / Minimum Android Version

| الخيار | ما يدعمه | الملاحظات |
|---|---|---|
| minSdk 24 (Android 7.0) | الحد التقني الأدنى | مكتبات jlibtorrent الأصلية مبنية لـ API 26 فأعلى (المجلس B). لا `StorageManager.allocateBytes` (API 26 **[غ.م]**) |
| **minSdk 26 (Android 8.0)** | يطابق نطاق developer verification، ويطابق jlibtorrent | ADM 14.0.x كان Android 8+ حتى 14.0.43 |
| minSdk 29 (Android 10) | أبسط تخزيناً (scoped storage فقط) | ADM 14.0.44 يطلب Android 10. يستبعد هواتف قديمة قد تكون شائعة في اليمن **[غ.م]** |

**التوصية: minSdk 26، targetSdk 36 عند الإطلاق.** ملاحظتان:

- لا يوجد في أي تقرير بيانات عن إصدارات Android لدى مستخدمي العميل (مجلس C، M20). على العميل تزويدنا بها. إن ظهرت نسبة مؤثرة على Android 7 يُعاد فتح القرار.
- المجلسان اختلفا على رقم jlibtorrent (C قال 24 و B قرأ في README أنه API 26). اعتمدنا قراءة B لأنها أدق، ويحسمها Spike S3.

عواقب targetSdk 36 (تصحيح المجلس C رقم C3): يُلغى خيار الخروج من edge-to-edge، ويعمل predictive back افتراضياً (`onBackPressed` لا يُستدعى)، ويُتجاهل `elegantTextHeight` ويُلغى خط الواجهة العربي. ارتفاع السطر العربي يُختبر في Spike S9. Play Protect يحذّر إذا كان targetSdk أقل من مستوى الجهاز بأكثر من مستويين، فالرفع سنوي إلزامي. الانتقال إلى target 37 يُخطَّط بعد مراجعة توافق (`ACCESS_LOCAL_NETWORK`، Certificate Transparency، مكتبات أصلية للقراءة فقط، تخطيطات متكيفة إلزامية).

### 2.7 ملخص التوصيات / Summary

| القرار | التوصية | يُحسم قبل |
|---|---|---|
| D1 الترخيص | نواة مغلقة + Extractor Pack منفصل GPL، بعد مراجعة محامٍ | نهاية Phase 0 |
| D3 التحقق من المطوّر | التسجيل الآن؛ تجميد اسم الحزمة والمفتاح أولاً | الأسبوع الأول من Phase 0 |
| D4 المتصفح | WebView؛ GeckoView flavour اختياري لاحقاً | نهاية Phase 0 |
| D5 KMP | Android أولاً بنواة Kotlin/JVM نقية | نهاية Phase 0 |
| D6 أدنى إصدار | minSdk 26، targetSdk 36 | نهاية Phase 0 بعد بيانات العميل |

---
## 3. المعمارية / Architecture

### 3.1 الفكرة المركزية / Core Idea

الخدمة الواحدة الدائمة من نوع `dataSync` انتهت على Android 15 فأعلى (حد 6 ساعات في كل 24 ساعة). لذلك:

- **المحرك آلة حالات قابلة للإيقاف في أي لحظة.** يفترض موت العملية بلا أي callback.
- **«مضيف التنفيذ» قابل للتبديل / Execution Host.** المحرك لا يعرف من يشغّله: UIDT job، أو foreground service، أو WorkManager worker، أو الـ activity الظاهرة.
- **الحالة في قاعدة البيانات لا في الذاكرة.** أي مضيف جديد يكمل من آخر checkpoint.

### 3.2 الموديولات ومسؤولياتها / Modules and Responsibilities

| # | الموديول | النوع | المسؤولية | لا يفعل |
|---|---|---|---|---|
| 1 | `app` (App shell / UI) | Android، Compose | الشاشات، التنقل، onboarding، فحص الجاهزية، الثيمات، الترجمة، widgets و tiles و shortcuts، الإشعارات | لا منطق تنزيل ولا وصول مباشر للشبكة |
| 2 | `engine-core` | Kotlin/JVM نقي | آلة حالات المهمة، مجدول التقسيم الديناميكي، منطق الاستئناف والتحقق، الطابور، rate limiter الهرمي، سياسة إعادة المحاولة، stall watchdog | لا `android.*`؛ لا يعرف HTTP ولا الملفات إلا عبر واجهات |
| 3 | `protocol-*` (Protocol adapters) | JVM/Android | محوّل لكل بروتوكول خلف واجهة `Transport`: `protocol-http` (OkHttp)، `protocol-h3` (Cronet اختياري)، `protocol-ftp`، `protocol-sftp`، `protocol-smb`، `protocol-webdav`، لاحقاً `protocol-ed2k` و `protocol-nntp` | لا يكتب في DB مباشرة |
| 4 | `torrent` | Android + native | جلسة libtorrent عبر wrapper، magnet، DHT/PEX/LSD، اختيار الملفات، البذر، حدود السرعة موصولة بالميزانية العامة | لا بحث عن محتوى |
| 5 | `media` (Media extraction, generic) | Android | محلل HLS/DASH/Smooth، اختيار الجودة، تنزيل المقاطع عبر `engine-core`، كشف DRM والرفض، دمج عبر Media3 | لا استخراج خاص بموقع بعينه |
| 6 | `browser` | Android، عملية منفصلة | متصفح WebView خلف `BrowserEngine`: تبويبات، incognito، ad block، userscripts اختيارية، مدير كلمات مرور | لا يبدأ تنزيلاً بصمت؛ يرسل «اكتشافات» إلى `capture` |
| 7 | `capture` | Android | كل مداخل الروابط: `VIEW`/`SEND`/`SEND_MULTIPLE`/`PROCESS_TEXT`، مخططات magnet و ed2k، الحافظة عند الواجهة فقط، QR، ملفات الاستيراد، intent API متوافق مع مفاتيح ADM و 1DM، مكتشف الوسائط من المتصفح، grabber الصفحة | لا يثق بأي مُدخَل؛ كل شيء يمر بشاشة تأكيد |
| 8 | `pipeline` (Post-processing) | core + Android | سلسلة خطوات بعد التنزيل: تحقق hash، دمج/تحويل، استخراج أرشيف، إعادة تسمية، نقل، فحص، وسوم، فتح/مشاركة | لا يعمل داخل عملية المحرك للخطوات الأصلية الثقيلة |
| 9 | `rules` (Rules / automation) | Kotlin/JVM نقي | قواعد «شرط ← فعل»: تصنيف تلقائي، packagizer، قواعد لكل host، شروط شبكة وبطارية وشحن وSSID، حصص، أحداث وwebhooks | لا ينفّذ كوداً خارجياً؛ يستدعي `plugin-host` |
| 10 | `plugin-host` | Android، عملية معزولة | تشغيل plugins بثلاث طبقات (القسم 3.12)، إدارة الصلاحيات والتواقيع، جسر IPC إلى الحزم المرافقة | لا يحمّل DEX ولا كوداً أصلياً من خارج APK |
| 11 | `storage` | Android | واجهة `StorageBackend` بثلاثة تطبيقات: direct file، MediaStore، SAF. فحص ما قبل التنزيل، الحجز المسبق، مراقبة المساحة | لا يخزّن مساراً فقط؛ يخزّن معرّفاً ثابتاً |
| 12 | `data` | Room/KMP | الكيانات، DAO، الهجرات، الـ journal، السجل والإحصاءات، النسخ الاحتياطي والاستيراد | لا منطق أعمال |
| 13 | `scheduler` (Scheduler / background) | Android | اختيار مضيف التنفيذ، UIDT jobs، FGS، exact alarms، boot receiver، تتبع ميزانية الـ 6 ساعات، كشف القتل عبر `ApplicationExitInfo` | لا يعرف تفاصيل البروتوكول |
| 14 | `net` | Android | مراقبة الشبكات، ربط متعدد الشبكات، proxies، DNS/DoH، كشف metered و Data Saver و VPN و captive portal | — |
| 15 | `remote` (Remote / API) | Android | خادم HTTP محلي اختياري: REST، JSON-RPC متوافق مع aria2، واجهة ويب، webhooks. وعميل تحكم في aria2/qBittorrent/Transmission البعيدة | مغلق افتراضياً؛ token إلزامي |
| 16 | `sync` | Android | نسخ احتياطي مشفَّر end-to-end، تصدير واستيراد، تسليم تنزيل غير مكتمل لجهاز آخر | لا حساب إلزامياً |
| 17 | `diagnostics` (Telemetry-free) | Android | سجل أحداث محلي، مفسِّر الأخطاء، حزمة تشخيص يراها المستخدم قبل الإرسال، تقارير أعطال opt-in | لا معرّفات جهاز، لا analytics |
| 18 | `updater` | Android | manifest موقَّع، تحقق من الموقِّع، `PackageInstaller` session، تحديث القواعد والـ plugins، تحديث offline من هاتف لهاتف | لا يثبّت شيئاً غير موقَّع |
| 20 | `security` | Android | مطهِّر الأسماء الموحَّد، Keystore، الخزنة الخاصة، سياسة WebView، التحقق من الـ intents | — |
| 21 | `hosters` | Android | حسابات المواقع وخدمات debrid وواجهات السحابة (API لا بروتوكول) | يُشحن بعد مراجعة قانونية |

### 3.3 اتجاهات الاعتماد / Dependency Directions

القاعدة: الاعتماد يتجه إلى الداخل نحو النواة النقية. تُفرض في CI بفحص للـ module graph.

1. `app` ← يعتمد على كل موديولات الميزات عبر واجهاتها العامة فقط.
2. `browser`، `capture`، `remote`، `hosters`، `torrent`، `media` ← تعتمد على `engine-core` و `data` و `security`. لا يعتمد أحدها على الآخر. التواصل بينها عبر أحداث يملكها `engine-core`.
3. `scheduler` ← يعتمد على `engine-core` و `net` و `data`. المحرك لا يعتمد على `scheduler`.
4. `protocol-*` و `storage` ← تطبّق واجهات معرَّفة في `engine-core` (انعكاس الاعتماد).
5. `engine-core`، `rules`، `pipeline-core` ← لا تعتمد على شيء من Android.
6. `plugin-host` ← يعتمد على واجهات `capture` و `rules` و `pipeline` فقط. لا موديول مغلق يعتمد على كود أي plugin.
7. موديولات النواة المغلقة ← ممنوع عليها أي اعتماد GPL أو AGPL. فحص ترخيص في CI يُفشل البناء.

### 3.4 نموذج العمليات والعزل / Process and Isolation Model

| العملية | ما بداخلها | السبب |
|---|---|---|
| الرئيسية | `app`، `engine-core`، `protocol-*`، `torrent`، `scheduler`، `data`، `remote` | كاتب واحد لقاعدة البيانات. لا IPC بين الواجهة والمحرك |
| `:browser` | WebView والتبويبات | أكبر سطح هجوم وأكبر مستهلك ذاكرة. تعطّله لا يقتل التنزيلات |
| `:media` | FFmpeg، استخراج الأرشيف، التحويل | كود أصلي يعالج مدخلات غير موثوقة. يعمل تحت FGS من نوع `mediaProcessing` بميزانية منفصلة |
| `:sandbox` | محرك JS للـ plugins في خدمة `isolatedProcess` | لا شبكة ولا ملفات إلا عبر وسيط بصلاحيات معلنة |
| حزمة مرافقة (APK آخر) | Extractor Pack: Python و yt-dlp و JS runtime | عزل الترخيص والحجم والخطر القانوني |

قواعد:

- **قاعدة الكاتب الواحد.** العملية الرئيسية وحدها تكتب في DB. الباقي يرسل رسائل عبر Binder.
- **سبب الفصل الإضافي.** محدِّد الذاكرة في Android 17 يقتل العمليات الشاذة. جمع المتصفح و torrent و Python و FFmpeg في عملية واحدة خطر (Team 7 §1.4). يُقاس في Spike S17.
- توفر عزل عمليات WebView وواجهة الـ profiles المتعددة عبر إصدارات WebView **[غ.م]**؛ يُحسم في Spike S5.

### 3.5 نموذج البيانات / Data Model

| الكيان | الحقول الرئيسية |
|---|---|
| `Task` | id، kind (http/torrent/stream/ftp/…)، state، queueId، categoryId، priority، displayName، destinationRef، totalBytes، doneBytes، createdAt، completedAt، sourcePageUrl، errorCode، retryCount، networkPolicy، speedLimit، maxConnections، profileId |
| `Source` | taskId، url، mirrorRank، headers، cookiesRef، credentialRef، validator (strong ETag أو Last-Modified)، contentLength، acceptsRanges، expiresAt، failureCount |
| `Segment` | taskId، index، startOffset، endOffset، committedOffset، state، sourceId، networkTag، lastSpeed |
| `JournalEntry` | taskId، segmentIndex، committedOffset، fileSyncEpoch، timestamp |
| `Queue` | name، maxParallel، speedLimit، schedule، networkRule، postAction، order |
| `Category` | name، folderRef، matchRules (امتداد، MIME، host)، icon |
| `Rule` | trigger، conditions (JSON)، actions (JSON)، enabled، order، scope |
| `Schedule` | type (ساعة، نافذة تعرفة، شرط)، daysMask، start، end، exactAlarm، targetQueueId |
| `SiteProfile` | hostPattern، maxConnections، userAgent، headers، proxyId، credentialRef، cookiesPolicy، speedLimit |
| `Credential` | scope (host أو بادئة URL)، username، encryptedSecret، type (basic/ftp/proxy/hoster token) |
| `Proxy` | type (HTTP/SOCKS5/PAC)، host، port، credentialRef، bypassList |
| `TorrentMeta` | taskId، infoHashV1، infoHashV2، trackers، seedRatioLimit، seedTimeLimit، uploadedBytes، sequential |
| `TorrentFile` | taskId، path، size، priority، doneBytes |
| `StreamJob` | taskId، manifestUrl، type (HLS/DASH/SS)، chosenVariant، audioTracks، subtitleTracks، isLive، segmentCount، drmDetected |
| `PipelineStep` | taskId، order، type، params، state، outputRef |
| `DataLedger` | day، networkType، simSlot أو SSID، bytesDown، bytesUp، taskId، estimatedCost |
| `DataBudget` | name، network، capBytes، validFrom، validUntil، pricePerUnit، currency |
| `EventLog` | time، taskId، level، code، message |
| `PluginInstall` | id، tier، version، signer، grantedCapabilities، enabled |
| `BrowserData` | bookmarks، history، tabs، site permissions (في DB منفصلة لعملية `:browser`) |
| `Entitlement` | licenceKey، features، issuedAt |
| `ExecutionRecord` | host، startedAt، endedAt، stopReason، fgsBudgetUsed |

ملاحظات:

- `destinationRef` معرّف مجرَّد (URI أو مسار + volume id). MediaStore قد يغيّر الاسم أو المكان، فلا يُخزَّن المسار وحده.
- الأسرار تُشفَّر بمفتاح AES-GCM في Android Keystore وتُستثنى من النسخ الاحتياطي ومن السجلات.
- بيانات الملفات الجزئية تبقى في DB لا في ملفات جانبية على وسيط قابل للإزالة.

### 3.6 الحفظ والـ journaling الآمن ضد الانهيار / Persistence and Crash-Safe Journaling

الهدف: استئناف مطابق بايتاً ببايت بعد `kill -9` أو قطع الكهرباء.

1. **ترتيب الكتابة ثابت.** أولاً تُكتب البيانات في الملف. ثم تُثبَّت دورياً على القرص (`fdatasync`). ثم يُسجَّل `committedOffset` في الـ journal. الإزاحة المسجَّلة لا تسبق أبداً بيانات مثبَّتة.
2. **إيقاع الـ checkpoint.** معاملة واحدة مجمَّعة لكل المقاطع النشطة كل ثانيتين تقريباً، وعند كل تغيّر حالة. الهدف المقترح: فقد لا يزيد على ثانيتين من البيانات لكل مقطع. الرقم النهائي يُضبط في Spike S2 لأن `fsync` المتكرر مكلف على التخزين الضعيف **[تقدير]**.
3. **قاعدة البيانات.** Room فوق SQLite بوضع WAL. سلوك WAL عند قطع الكهرباء على أجهزة رخيصة يُختبر ولا يُفترض **[غ.م]**.
4. **عند الاستئناف.** نثق بـ `committedOffset` فقط. نتحقق أن طول الملف لا يقل عن أكبر إزاحة. نرسل `If-Range` مع كل نطاق مستأنف. الرد 200 يعني أن المورد تغيّر فنعيد البدء. الرد 416 يعني عدم تطابق الطول فنعيد الفحص.
5. **استئناف مُتحقَّق منه (ميزة تميّز).** إعادة جلب آخر N كيلوبايت قبل الإزاحة ومقارنتها بما على القرص. مع weak ETag: مقارنة الطول و Last-Modified وعرض تحقق hash لآخر كتلة.
6. **الروابط المنتهية.** `Source.expiresAt` و `sourcePageUrl` يسمحان بإعادة التقاط الرابط من الصفحة الأصلية ثم المتابعة على نفس الملف.
7. **كشف القتل.** عند الإقلاع يُقرأ `ApplicationExitInfo`. إن كانت الجلسة السابقة قُتلت، يُعرض السبب والحل.
8. **الخصائص تُثبَت بالاختبار.** اختبار property-based: أي تداخل من pause/kill/resume ينتج ملفاً مطابقاً.

### 3.7 استراتيجية التنفيذ في الخلفية / Background-Execution Strategy

**قواعد المنصة المؤكَّدة التي تحكم التصميم:**

| القاعدة | الأثر |
|---|---|
| UIDT job: من Android 14 فقط. يحتاج `RUN_USER_INITIATED_JOBS`. يُجدوَل فقط والتطبيق ظاهر. إشعار إلزامي | مضيف مثالي لـ «ضغط المستخدم تنزيل» فقط |
| **UIDT يجب أن يحمل قيد شبكة** عبر `setRequiredNetwork` أو `setRequiredNetworkType`، ويحتاج `ACCESS_NETWORK_STATE` (تصحيح المجلس C رقم C1) | الـ job يتوقف عند فقد القيد. «Wi-Fi فقط» مقابل «أي شبكة» قرار على مستوى الـ job. التنزيل على شبكتين لا يعتمد على `getNetwork()` لـ job واحد |
| UIDT قد يوقفه النظام (حرارة، ذاكرة، «عمل أطول من اللازم»). `onStopJob()` غير مضمون. زر Stop في Task Manager يقتل العملية بلا callback ولا إعادة جدولة | الـ journal المستمر شرط |
| `dataSync` و `mediaProcessing`: 6 ساعات لكل نوع في كل 24 ساعة عند target 35 فأعلى. عند الحد يُستدعى `onTimeout` وأمام الخدمة ثوانٍ. المؤقت يُصفَّر عند إحضار التطبيق للواجهة | يجب تنفيذ `onTimeout` وتتبع الميزانية ذاتياً |
| `BOOT_COMPLETED` لا يستطيع بدء `dataSync` عند target 35 فأعلى | لا «استئناف عند الإقلاع» بخدمة |
| Android 16، كل التطبيقات: الـ jobs المستمرة بعد إخفاء التطبيق، والـ jobs المتزامنة مع FGS، تخضع لحصة زمن التشغيل. هل UIDT مستثنى؟ الوثائق لا تقول **[غ.م]** | لا نشغّل job و FGS معاً. يُختبر في Spike S6 |
| Android 15، كل التطبيقات: الطلبات الشبكية خارج دورة حياة صالحة تفشل بأخطاء host-lookup أو socket (مجلس C، M3) | كل طلب للمحرك يجري داخل job أو FGS أو والتطبيق ظاهر. لا retries من عملية cached |
| Android 15: الحالة stopped تلغي الـ pending intents، و `BOOT_COMPLETED` لا يصل إلا بعد فتح التطبيق مجدداً (M2) | المنبهات تختفي بعد force stop. يُعاد بناؤها عند كل فتح |
| Private Space (Android 15): التطبيقات فيه تتوقف عند قفله (M6) | التطبيق يكشف ذلك ويحذّر |
| `systemExempted` ليس مضيف تنزيل (تصحيح C9). `shortService` نحو 3 دقائق | لا يُستخدمان للتنزيل |
| `specialUse` FGS: لا حد زمني معلن. Seal و YTDLnis يصرّحان به في الـ manifest (مجلس A). إنفاذه على التطبيقات الجانبية **[غ.م]** | وضع اختياري للبذر والطوابير الطويلة |
| Exact alarms: `SCHEDULE_EXACT_ALARM` لا تُمنح تلقائياً لتطبيقات target 33 فأعلى. المنبه الدقيق يسمح ببدء FGS من الخلفية | الجدولة تعمل بإذن المستخدم مع بديل غير دقيق |
| Doze: `setExactAndAllowWhileIdle` مرة كل 9 دقائق لكل تطبيق. `setAlarmClock` يعمل دائماً. هل FGS يحتفظ بالشبكة في Doze العميق بلا إعفاء بطارية؟ **[غ.م]** | يُختبر في Spike S7 |

**مصفوفة المضيف حسب المشغِّل والإصدار:**

| المشغِّل | Android 8–13 | Android 14 | Android 15–17 |
|---|---|---|---|
| المستخدم يضغط «تنزيل» والتطبيق ظاهر | FGS `dataSync` | UIDT job بقيد شبكة | UIDT job بقيد شبكة |
| بدء مجدوَل أو عودة Wi-Fi | Exact alarm ← FGS `dataSync` | Exact alarm ← FGS `dataSync`، أو job مثبَّت بقيد شبكة | Exact alarm ← FGS `dataSync` ضمن ميزانية 6 ساعات مع تسليم عند `onTimeout`؛ job مثبَّت كمسار ثانٍ |
| بعد إعادة التشغيل | Boot receiver ← FGS | Boot receiver ← FGS | لا `dataSync` من الإقلاع. job مثبَّت حيث يعيد النظام تشغيله **[غ.م]**، وإلا إشعار «استئناف التنزيلات» بضغطة واحدة |
| دمج FFmpeg، استخراج أرشيف | FGS `dataSync` | FGS `dataSync` | FGS `mediaProcessing` للوسائط؛ UIDT أو `dataSync` للباقي |
| بذر torrent أو طابور طويل جداً بلا مراقبة | FGS `dataSync` | FGS `dataSync` | وضع اختياري `specialUse` واضح للمستخدم، بعد اختباره |
| مشاركة رابط من تطبيق آخر | شاشة تأكيد ظاهرة ثم المضيف المناسب | شاشة تأكيد ظاهرة ← UIDT | شاشة تأكيد ظاهرة ← UIDT |

**قواعد داعمة:**

1. `onTimeout()`: checkpoint، توقف خلال ثانية، ثم إشعار «متابعة» بضغطة. الضغطة تُظهر التطبيق فتُصفَّر الميزانية ويُسمح بـ UIDT.
2. `setEstimatedNetworkBytes()` يُحدَّث باستمرار. تقدير خاطئ قد يقصّر عمر الـ job.
3. Job واحد لكل سياسة شبكة: job لـ «غير محدود» (`NETWORK_TYPE_UNMETERED`) و job لـ «أي شبكة». التنزيل على شبكتين يستخدم job بقيد «أي شبكة» مع طلب الشبكة الثانية صراحةً عبر `ConnectivityManager`؛ سلوكه يُتحقق منه في Spike S10.
4. **فحص الجاهزية / Reliability check-up** في onboarding: إذن الإشعارات، إعفاء البطارية، إذن المنبه الدقيق، تعليمات autostart لكل مصنِّع من API موقع dontkillmyapp، واختبار ذاتي يكشف القتل.
5. **قتلة الخلفية عند المصنِّعين.** ترتيب dontkillmyapp: Huawei و Xiaomi و OnePlus و Samsung الأسوأ (5/5). لا شيء في AOSP يضمن البقاء عليها. الخطوات التفصيلية لكل واجهة في 2026 **[غ.م]** وتُجمع يدوياً في Phase 0.
6. الإشعار: تقدم قياسي. طلب Live Update (`POST_PROMOTED_NOTIFICATIONS`) للتنزيل النشط الأهم فقط، مع تراجع صامت عند الرفض.
7. إشعارات الصوت عند الاكتمال والمشغّل المدمج تراعي تشديد الصوت في الخلفية في Android 17 (M11).

### 3.8 استراتيجية التخزين / Storage Strategy

ثلاثة back-ends خلف واجهة `StorageBackend` واحدة:

| الوضع | الآلية | متى | القيود المؤكَّدة |
|---|---|---|---|
| الافتراضي (بلا صلاحيات) | `MediaStore.Downloads` مع `IS_PENDING`، أو تخزين التطبيق الخارجي ثم النشر | من أول تشغيل | الوصول العشوائي عبر المسارات المباشرة قد يكون أبطأ حتى الضعف. MediaStore يصف الـ volume الأساسي فقط كقابل للتعديل؛ الكتابة على SD عبره **[غ.م]** |
| القوة (اختياري) | `MANAGE_EXTERNAL_STORAGE` (all-files access) | لمن يريد أي مجلد و SD/USB ومدير ملفات | يعطي جذور SD و USB-OTG بمسارات مباشرة. لا يعطي `Android/data`. قول «مراجعة Play لا تنطبق خارجه» استنتاج لا نص |
| SAF | `ACTION_OPEN_DOCUMENT_TREE` مع `takePersistableUriPermission` | لمن يرفض all-files ويريد مجلداً مخصصاً | من Android 11 لا يمنح جذر التخزين الداخلي ولا جذر SD «الموثوق» ولا مجلد `Download`. `DocumentFile.canWrite()` غير موثوق. الإذن يُفقد إذا نُقل المجلد |

**استراتيجية الكتابة حسب الوجهة:**

- ext4/f2fs داخلي: تحديد حجم الملف مسبقاً (sparse أو `fallocate`) وكتابة المقاطع في مكانها. لا خطوة دمج.
- FAT32/exFAT أو provider غير قابل للـ seek: لا sparse files **[غ.م]**. خياران: مقاطع في ملفات مؤقتة داخلية ثم ضم (يحتاج ضعف المساحة مؤقتاً)، أو مقاطع قليلة مرتبة. الافتراضي هو المسار الآمن. القرار النهائي بعد Spike S1.
- الحجز المسبق عبر `StorageManager.allocateBytes` (API 26) **[غ.م]**؛ عمله على الـ volumes العامة **[غ.م]** (Spike S19).

**فحص ما قبل التنزيل:** المساحة الحرة مع هامش الملفات المؤقتة والدمج. حد 4 GiB على FAT32. شرعية الاسم على نظام الملفات الهدف (محارف محجوزة، 255 بايت، تصادم حالة الأحرف).

**أثناء التنزيل:** مراقبة المساحة. إيقاف مؤقت لا فشل عند العتبة. `setRequiresStorageNotLow()` على الـ jobs. كل خطأ كتابة قابل للاستئناف (نزع OTG). تحقق من طول الملف عند الاستئناف.

**الوسائط والمعرض:** مدير الملفات المدمج بلا all-files يحتاج `READ_MEDIA_*` والوصول الجزئي `READ_MEDIA_VISUAL_USER_SELECTED` (M7). المشاركة تستخدم `FLAG_GRANT_READ_URI_PERMISSION` صريحاً لأن المنح الضمني يُزال في Android 18.

### 3.9 استراتيجية الشبكات / Networking Strategy

1. **النقل الأساسي: محرك خاص فوق OkHttp 5.** آخر إصدار رآه المجلس C هو 5.5.1. لا HTTP/3 فيه. Apache-2.0.
2. **التقسيم على اتصالات TCP منفصلة.** HTTP/2 يضع كل الـ streams على اتصال واحد ونافذة ازدحام واحدة. لذلك نفرض HTTP/1.1 للتنزيل المقسَّم أو نخصص pool لكل مقطع. الطريقة تُحسم في Spike S16.
3. **الفحص الأولي / Probe.** طلب واحد بـ `Range: bytes=0-` لمعرفة دعم 206 والطول والـ validators. نطلب `identity` للنطاقات.
4. **التقسيم الديناميكي بأسلوب IDM.** نبدأ باتصال واحد. كل اتصال جديد أو محرَّر ينصّف أكبر مقطع متبقٍّ. حد أدنى لحجم المقطع (1–4 MiB قابل للضبط). نضيف ما لا يوثّقه IDM: قياس سرعة لكل اتصال، work-stealing من الاتصالات البطيئة، تراجع عند 429/503، تخفيض تلقائي للاتصالات لكل host.
5. **افتراضيات محافظة.** 4–8 اتصالات مع سقف صلب، لأن CDNs كثيرة تحدّ الاتصالات لكل IP. ADM يعلن 16 جزءاً و 1DM+ يعلن 32؛ نطابق السقف كخيار لا كافتراضي.
6. **وضع الاتصال البطيء جداً / Trickle mode.** اتصال واحد، مهلات طويلة، مقاطع صغيرة، بلا إعادة من الصفر. (الابتكار 5: غير موجود في أي منتج مدروس.)
7. **Stall watchdog.** إسقاط اتصال تحت أرضية سرعة وإعادة توزيع عمله.
8. **HTTP/3 اختياري.** نقل Cronet خلف نفس الواجهة للتنزيل بتيار واحد أو قليل نحو hosts تعلن `h3`. لا يمر عبر جسر OkHttp لأنه يُسقط الـ interceptors والـ proxies والـ pinning. ربط Cronet بشبكة محددة لكل طلب **[غ.م]** (Spike S20).
9. **تعدد الشبكات.** `requestNetwork()` لـ Wi-Fi والخلوي، وعميل OkHttp لكل `Network` (socket factory و DNS مربوطان بها) **[غ.م: من معرفة API قديمة لم تُقرأ صفحتها]**. موجود في Turbo Download Manager؛ الجديد عندنا حدود بايت لكل شبكة. مغلق افتراضياً ويسأل قبل استخدام بيانات الهاتف.
10. **Proxy و VPN.** HTTP(S) proxy لكل تنزيل. SOCKS5 بمصادقة عبر socket factory مخصص (دعم OkHttp الأصلي **[غ.م]**). PAC وقوائم تجاوز في Phase 3. كشف VPN والتحذير من أن الربط بالشبكة التحتية يتجاوزه.
11. **DNS.** محلّل النظام افتراضياً. DoH اختياري عبر موديول OkHttp. حل الأسماء على الشبكة المربوطة.
12. **TLS.** مخزن ثقة النظام مع Network Security Config. لا شهادات مستخدم افتراضياً. pinning لنقاط التحديث والترخيص فقط. «السماح بخادم غير آمن» لكل تنزيل مع تحذير، لا مفتاحاً عاماً. TLS 1.0/1.1 غير متاحة عبر مكدس المنصة عند target 35.
13. **محدِّد السرعة.** token bucket هرمي: عام ← لكل شبكة ← لكل طابور ← لكل تنزيل ← لكل اتصال، مع جدول زمني. يشمل torrents عبر إعدادات libtorrent لتغطي ميزانية واحدة الجميع.
14. **المرايا والمصادر المتعددة.** عدة URLs لكل ملف و Metalink مع hashes للقطع. توزيع المقاطع على المرايا وتخفيض رتبة الفاشلة.
15. **كشف captive portal.** رد HTML بدل الملف يُكشف ويُعرض زر تسجيل دخول للبوابة.

### 3.10 الالتقاط والمتصفح والوسائط / Capture, Browser, Media

- **بلا Accessibility وبلا SMS.** الالتقاط من التطبيقات الأخرى عبر share targets و `VIEW` و `PROCESS_TEXT`، والحافظة عند الواجهة فقط (Android 10 يمنع قراءتها في الخلفية)، وزر «لصق وابدأ» في tile وإشعار.
- **Overlay اختياري.** الفقاعة العائمة ضمن «restricted settings» للتطبيقات الجانبية.
- **Intent API متوافق.** نقبل مفاتيح ADM (`com.dv.get.ACTION_LIST_ADD`، `ACTION_LIST_PATH`، headers bundle) ومفاتيح 1DM (`extra_filename`، `extra_cookies`، `extra_referer`، `extra_useragent`، قوائم متعددة) كما وثّقها المجلس A. تطبيقات الوسائط تختار المدير الخارجي باسم الحزمة، فنوثّق واجهتنا علناً.
- **الالتقاط في المتصفح.** `shouldInterceptRequest` و `DownloadListener` و scripts محقونة. حدود الخدمة: service workers و blob/MSE وروابط مقاطع مربوطة بـ token (Spike S5).
- **الوسائط العامة في النواة.** HLS و DASH و Smooth، AES-128 القياسي، اختيار الجودة والمسارات، تسجيل البث الحي ضمن قيود الخلفية.
- **كشف DRM.** قائمة إشارات (HLS key-format، DASH scheme UUID، أحداث EME) تُجمع وتُختبر **[غ.م]**. عند الكشف: رسالة «محتوى محمي لا يمكن تنزيله».
- **الاستخراج الخاص بالمواقع** يعيش في Extractor Pack فقط.

### 3.11 الـ pipeline والقواعد / Pipeline and Rules

- خطوات الـ pipeline قابلة للتركيب، وكل خطوة idempotent وتُسجَّل حالتها لتُستأنف.
- الدمج: Media3 Muxer/Transformer أولاً (Apache-2.0، codecs العتاد). FFmpeg ببناء LGPL خاص كموديول اختياري للـ remux والتحويل الواسع.
- الأرشيف: استخراج إلى مجلد خاص فارغ ثم نقل. حدود على النسبة والحجم والعدد والعمق. RAR5 والرؤوس المشفَّرة تُختبر بين libarchive-android و 7-Zip-JBinding (محركه 7-Zip 16.02 من 2016).
- محرك القواعد يغطي: فئات IDM، Packagizer و LinkCrawler rules في JDownloader، شروط Download Navi (شحن، عتبة بطارية، roaming)، ملفات تعريف SSID في Aria2App، الحصص («N MB كل M ساعة»)، نوافذ التعرفة.
- الأحداث تخرج إلى: إشعارات، webhooks، intents لتطبيقات مثل Tasker، وplugins.

### 3.12 استراتيجية الـ plugins وعزل GPL / Plugin Strategy and GPL Isolation

**القاعدة المكتوبة للكود بعد التثبيت** (تحسم التعارض X9 الذي طلب المجلس C حسمه):

- **R1.** لا كود أصلي (`.so`) يُحمَّل من خارج APK موقَّع، في أي حزمة لنا.
- **R2.** النواة لا تحمّل DEX ولا JAR ولا APK ديناميكياً.
- **R3.** كل ما يُحدَّث بعد التثبيت (قواعد، scripts) موقَّع بمفتاح offline، بإصدار متزايد فقط، ويُخزَّن للقراءة فقط (قاعدة target 34 للـ DEX وقاعدة target 37 للمكتبات الأصلية).
- **R4.** تحديث yt-dlp (ملفات Python مصدرية) يجري داخل Extractor Pack فقط، مع تحقق hash مقابل manifest موقَّع. توافق ذلك مع قواعد target 37 **[غ.م]** (Spike S4).

**ثلاث طبقات:**

| الطبقة | المحتوى | التشغيل | التحديث | أمثلة |
|---|---|---|---|---|
| T1 بيانات تصريحية | قواعد JSON: أنماط روابط، site profiles، أنماط sniffing، قواعد crawler | مفسِّر داخل النواة | manifest موقَّع، صغير الحجم | قواعد LinkCrawler، قوائم trackers، فلاتر ad block |
| T2 سكربتات JS | plugin بـ manifest وصلاحيات معلنة وأنماط URL | QuickJS-NG في `:sandbox` (`isolatedProcess`)؛ الشبكة والملفات عبر وسيط | مستودع موقَّع؛ لا plugin غير موقَّع إلا في «وضع المطوّر» بتحذير | hosters، decrypters، event scripts، بحث torrent يثبّته المستخدم |
| T3 حزم مرافقة (APK مستقل) | تطبيق منفصل بتوقيعه وترخيصه | عمليته الخاصة؛ IPC عبر bound service بواجهة موثَّقة ومُرقَّمة | يحدّث نفسه بقاعدة R1–R4 | Extractor Pack (GPL-3.0)، جسر aria2 لمن يريده |

**عزل GPL في T3:**

- الواجهة عامة ومنشورة: «أعطني URL ← أعيد قائمة variants مع headers وبيانات وصفية» بصيغة JSON. أي طرف ثالث يستطيع تنفيذها.
- لا كود مشترك ولا مكتبة مشتركة بين الحزمتين. النواة لا تتضمن سطراً من الـ pack والعكس.
- النواة تعمل كاملة بدون الـ pack. الـ pack اختياري ويُنزَّل من صفحة مستقلة مع مصدره.
- التنزيل الفعلي للبايتات يجريه محرك النواة بالروابط العائدة، لا الـ pack.
- هذا النمط شائع، لكن كفايته القانونية سؤال لمحامٍ لا حقيقة هندسية **[محامٍ]**.
- بناء «store-safe» بلا أي ذكر للـ pack للمتاجر الصارمة.

### 3.13 مخطط المعمارية بالكلمات / Architecture Diagram in Words

يرسمه القائد كطبقات أفقية من الأعلى إلى الأسفل. الأسهم تتجه للأسفل فقط، عدا الأحداث التي تصعد عبر Flow.

1. **طبقة المداخل الخارجية / Entry points.** Share و VIEW intents، magnet و ed2k schemes، Quick Settings tile، widget، app shortcuts، إشعارات، Remote API (REST و JSON-RPC و Web UI)، حزم مرافقة عبر IPC.
2. **طبقة العرض / Presentation.** `app`: شاشات Compose (القائمة، التفاصيل، الإضافة، الطوابير، الإعدادات، onboarding وفحص الجاهزية)، ViewModels، الثيمات، RTL، الوضع البسيط والمتقدم. بجانبها في عملية `:browser`: واجهة المتصفح.
3. **طبقة الميزات / Feature.** `capture`، `browser`، `media`، `torrent`، `hosters`، `remote`، `sync`، `updater`، `diagnostics`.
4. **طبقة الأتمتة / Automation.** `rules`، `pipeline`، `plugin-host` (مع `:sandbox` و IPC إلى T3).
5. **طبقة النواة / Core.** `engine-core`: آلة الحالات، الطابور، مجدول المقاطع، الاستئناف، rate limiter، watchdog. Kotlin/JVM نقي.
6. **طبقة المحوّلات / Adapters.** `protocol-http`، `protocol-h3`، `protocol-ftp/sftp/smb/webdav`، جلسة libtorrent، `storage` (direct، MediaStore، SAF)، `net` (ربط الشبكات، proxy، DNS).
7. **طبقة التنفيذ / Execution.** `scheduler`: محدِّد المضيف، UIDT jobs، FGS (`dataSync`، `mediaProcessing`، `specialUse` الاختياري)، exact alarms، boot receiver، متتبع الميزانية.
8. **طبقة البيانات / Data.** `data`: Room/SQLite WAL، الـ journal، DataStore للإعدادات، Keystore للأسرار، الخزنة المشفَّرة.
9. **طبقة المنصة / Platform.** JobScheduler، AlarmManager، ConnectivityManager، MediaStore، SAF، PackageInstaller، System WebView، المكتبات الأصلية (libtorrent، FFmpeg، Cronet).

على الجانب عمودياً: `security` (مطهِّر الأسماء، سياسة الـ intents) يمر بكل الطبقات. وصندوق خارجي منفصل بخط متقطع: **Extractor Pack APK** (Python و yt-dlp و JS runtime) موصول بـ `plugin-host` بسهم IPC واحد مكتوب عليه «واجهة عامة موثَّقة».

---

## 4. جدول الاختيارات التقنية / Technology Choices

الترخيص كما قرأه المجلس B من ملف الترخيص، إلا حيث وُسم.

| المكوّن | الاختيار | الترخيص | البديل | السبب | الخطر |
|---|---|---|---|---|---|
| اللغة | Kotlin | Apache-2.0 **[غ.م]** | Rust/C++ للنواة | وصول مباشر لكل API؛ أفضل دعم من وكلاء AI | — |
| الواجهة | Jetpack Compose + Material 3 adaptive | Apache-2.0 **[غ.م]** | Compose Multiplatform؛ Flutter | RTL تلقائي؛ تخطيطات متكيفة إلزامية عند target 37 | أخطاء RTL دقيقة في متصفح ومدير ملفات |
| النواة | Kotlin/JVM نقي خلف واجهات | — | KMP كامل | اختبار سريع على JVM؛ باب سطح المكتب مفتوح | انضباط الحدود |
| التزامن | kotlinx.coroutines / Flow | Apache-2.0 **[غ.م]** | — | قياسي | — |
| حقن الاعتماد | Koin في `app`؛ constructor injection في النواة | Apache-2.0 **[غ.م]** | Hilt | يعمل مع KMP لاحقاً | أخطاء وقت التشغيل لا وقت الترجمة |
| قاعدة البيانات | Room (KMP) فوق SQLite WAL | Apache-2.0 / public domain **[غ.م]** | SQLDelight | نسخة KMP متوفرة (Room 2.8.5 بحسب Team 7) | سلوك WAL عند قطع الكهرباء يُختبر |
| الإعدادات | DataStore | Apache-2.0 **[غ.م]** | SharedPreferences | آمن ضد التلف | — |
| HTTP | OkHttp 5.x (5.5.1 آخر ما رُئي) | Apache-2.0 | libcurl عبر JNI (ترخيص curl) | تحكم كامل في sockets و DNS لكل `Network`؛ interceptors؛ DoH | لا HTTP/3؛ SOCKS5 auth **[غ.م]** |
| HTTP/3 | Cronet، موديول اختياري | BSD 3-clause | `HttpEngine` في النظام من Android 14 **[غ.م]** | QUIC و Brotli | نحو 5 MB لكل ABI **[غ.م]**؛ التزام 16 KB؛ ربط الشبكة **[غ.م]** |
| Torrent engine | libtorrent (arvidn) | BSD 3-clause | — | يغطي v1/v2، DHT، PEX، LSD، uTP، web seeds، sequential | WebTorrent يوسّع سطح الهجوم: مغلق افتراضياً |
| Torrent wrapper | jlibtorrent (FrostWire) | MIT | libtorrent4j (MIT) | يعلن توافق 16 KB؛ مكتباته لـ API 26+ | حالة 16 KB في libtorrent4j **[غ.م]**؛ الحسم في S3 |
| تشغيل وتحليل الوسائط | Media3 (ExoPlayer، Transformer، Muxer) | Apache-2.0 | محلل خاص | HLS/DASH، دمج MP4، codecs العتاد | الناتج cache يحتاج تصديراً لملف عادي |
| Remux/تحويل | FFmpeg ببناء خاص LGPL، ربط ديناميكي، بلا x264/x265، NDK r28+ | LGPL-2.1-or-later | FFmpegKitNext (مصدر فقط؛ ترخيصه **[غ.م]**) | ffmpeg-kit متقاعد؛ امتلاك سكربت البناء هو الحل الدائم | قائمة التزامات LGPL كاملة؛ براءات codecs **[محامٍ]** |
| الاستخراج (داخل الـ pack) | yt-dlp مع Python 3.11+ | Unlicense (المصدر والـ wheel) | NewPipe Extractor (GPL-3.0+، خمس خدمات) | نحو 1,900 extractor | انكسار أسبوعي؛ سباق JS/PO-token على YouTube |
| حاضن Python (داخل الـ pack) | youtubedl-android | GPL-3.0 | Chaquopy (MIT) | مثبَت في Seal و YTDLnis؛ 16 KB منذ 0.18.0 | يفرض GPL على الـ pack؛ يتطلب `extractNativeLibs=true` |
| JS runtime | QuickJS-NG | MIT | Deno (MIT)، Node | صغير؛ يخدم EJS في الـ pack و plugins في T2 | بطء على ARM ضعيف **[غ.م]** (S4) |
| المتصفح | Android System WebView | جزء من النظام | GeckoView (MPL-2.0 **[غ.م]**) | حجم صفر وتحديث تلقائي | لا extension API؛ حدود الالتقاط |
| Ad block | adblock-rust | MPL-2.0 | AdblockAndroid (LGPL-2.1، نشاطه غير واضح) | صيغة uBO؛ نشط | لا binding رسمي لـ Android؛ يلزم JNI wrapper |
| الأرشيف | libarchive-android | Apache-2.0 | 7-Zip-JBinding-4Android (LGPL-2.1) | ترخيص متساهل | عمق دعم RAR يُختبر؛ شروط unRAR **[غ.م]** |
| SFTP/SCP | sshj | Apache-2.0 | libcurl | نشط (0.40.0) | — |
| SMB | smbj | Apache-2.0 (يُؤكَّد من POM) | jcifs-ng (LGPL-2.1) | متساهل | — |
| FTP/FTPS | Apache Commons Net | Apache-2.0 **[غ.م: بحسب Team 5، لم يُعِد المجلس قراءته]** | libcurl | ناضج | — |
| WebDAV | sardine-android | Apache-2.0 | OkHttp مباشرة | جاهز | — |
| السحابة | MEGA SDK (BSD 2-clause، يحتاج Android 9)، Dropbox SDK (MIT)، pCloud SDK (Apache-2.0)، rclone/librclone (MIT) | كما ذُكر | واجهات REST مباشرة | تغطية واسعة عبر rclone | حجم؛ شروط كل خدمة |
| OAuth | AppAuth-Android | Apache-2.0 | — | device-code و PKCE لخدمات debrid | — |
| تشفير الأسرار | Android Keystore + AES-GCM | النظام | — | Jetpack Security أُهمل في 2025 **[غ.م]** | مفاتيح مربوطة بالبصمة تبطل عند تغييرها |
| تشفير DB (اختياري) | SQLCipher community | BSD-style **[غ.م]** | — | للخزنة الخاصة | أداء |
| توقيع الإصدارات | APK Signature Scheme v3/v3.1 **[غ.م]** + minisign للـ manifest | — | Sigstore | lineage للتدوير | فقدان المفتاح قاتل |
| تقارير الأعطال | ACRA إلى خادم ذاتي | Apache-2.0 **[غ.م]** | Sentry مستضاف ذاتياً | بلا تتبع؛ opt-in | من يستضيف وتحت أي ولاية (M22) |
| QR | ZXing | Apache-2.0 | — | — | — |
| PGP | PGPainless | Apache-2.0 | — | تحقق تواقيع الملفات | — |
| المشاركة المحلية | بروتوكول LocalSend | Apache-2.0 | Wi-Fi Direct خاص | اكتشاف multicast مع بديل HTTP | صلاحيات nearby/location **[غ.م]** |
| Tor / I2P (اختياري) | tor-android / i2pd-android | BSD 3-clause | — | مواقع محجوبة | حجم؛ تراخيص المكوّنات |
| Telegram (اختياري) | TDLib | BSL-1.0 | — | مصدر ملفات | شروط المنصة |
| ed2k (اختياري) | jed2k | غامض (Apache-2.0 أو BSD) **[محامٍ]** | محرك Gopeed (GPL-3.0، في plugin فقط) | الوحيد على JVM | Kad جزئي؛ تاريخ إنفاذ قانوني |
| الخلفية | JobScheduler (UIDT) + FGS + AlarmManager؛ WorkManager للمهام القصيرة المؤجَّلة | النظام / Apache-2.0 | — | بحسب إرشاد Google | تغيّر القواعد في Android 18 |
| البناء | AGP 8.5.1+، NDK r28+ | — | — | محاذاة 16 KB افتراضية | كل `.so` يجب أن يمتثل |

**نظافة التراخيص.** شاشة OSS notices و SBOM يولَّدان في CI. البناء يفشل عند أي اعتماد GPL/AGPL في الموديولات المغلقة. المفردات: معرّفات SPDX، و«or-later» فقط حيث قُرئت.

---
## 5. خارطة الطريق المرحلية / Phased Roadmap

**افتراضات التقدير.** كل المدد تقديرات **[تقدير]** بهامش ±30%. لا يوجد في التقارير قياس إنتاجية.

- **(i) مطوّر منفرد مع وكلاء AI:** مهندس Android خبير بدوام كامل، يستخدم وكلاء برمجة AI يومياً، مع مساندة جزئية خارجية (مصمم، مراجع عربي، محامٍ). عنق الزجاجة عنده اختبار الأجهزة والمراجعة لا كتابة الكود.
- **(ii) فريق من 4:** مهندس محرك وشبكات، مهندسا Android (واجهة ومنصة)، مهندس جودة وإصدارات. الفريق يستخدم وكلاء AI أيضاً. المنتج والتصميم والقانون خارج الأربعة بدوام جزئي.
- قرارات العميل D1–D6 تُحسم في Phase 0 دون تأخير. كل أسبوع تأخير يُضاف كما هو.
- «قائمة التكافؤ» لكل مرحلة هي صفوف التقارير المؤكَّدة بعد تطبيق تصحيحات المجالس، ناقص «سجل الاستثناءات».

### 5.1 جدول الخارطة / Roadmap Table

| المرحلة | الهدف | معيار الخروج الرئيسي | منفرد + AI (أسابيع) | فريق من 4 (أسابيع) |
|---|---|---|---|---|
| Phase 0 الأساسات والـ spikes | حسم القرارات، تنفيذ الـ spikes، هيكل المشروع و CI، جرد ADM على جهاز | كل spike له حكم نجاح أو فشل مكتوب؛ قائمة «جاهز للبرمجة» 100% | 6–8 | 4–5 |
| Phase 1 MVP: نواة تكافؤ ADM | محرك HTTP مقسَّم موثوق + واجهة عربية + متصفح والتقاط + torrent أساسي | ≥ 95% من قائمة ADM المؤكَّدة؛ 10,000 دورة kill/resume مطابقة 100%؛ soak 72 ساعة على Pixel و Samsung و Xiaomi بلا فقد | 18–22 | 10–12 |
| Phase 2 تكافؤ سوق Android | مطابقة 1DM و FDM و AB DM و Download Navi و Turbo DM و Gopeed | ≥ 90% من قائمة Android الموحَّدة؛ crash-free ≥ 99.5% في beta عام | 16–20 | 9–11 |
| Phase 3 تكافؤ سطح المكتب | مطابقة IDM و JDownloader و aria2 وعملاء torrent | ≥ 85% من القائمة القابلة للنقل؛ توافق JSON-RPC مع AriaNg مُثبَت | 20–26 | 12–15 |
| Phase 4 المصادر الشاملة والـ plugins | Extractor Pack، SDK للـ plugins، hosters، سحابة، بروتوكولات إضافية | إصلاح extractor مكسور يصل للمستخدم خلال ≤ 72 ساعة؛ 3 plugins من طرف ثالث تعمل بالـ SDK | 18–24 | 10–14 |
| Phase 5 الابتكارات المميِّزة | اقتصاد البيانات، المشاركة offline، سهولة الاستخدام | الابتكارات العشرة الباقية بعد مراجعة المجلس مشحونة ومقاسة | 12–16 | 7–9 |
| **المجموع** | | | **90–116** | **52–66** |

للفريق يمكن تداخل Phase 4 و Phase 5 جزئياً فيقصر المجموع **[تقدير]**. المسارات المستمرة (5.8) تجري طوال الوقت ومدتها محسوبة داخل المراحل.

### 5.2 Phase 0: الأساسات والـ spikes / Foundations and Spikes

- **الأهداف.** حسم D1–D6. تنفيذ spikes القسم 6. جرد ADM 14.0.44 على جهاز (كل شاشة وإعداد وقائمة) واستخراج `strings.xml` والـ manifest، كما أمر المجلس A. قياس خط الأساس لـ ADM و 1DM. بناء الهيكل: الموديولات، CI، فحص التراخيص، فحص 16 KB، خادم حقن الأعطال. تسجيل المطوّر وتوليد المفاتيح.
- **الفئات.** لا ميزات للمستخدم. أساس: engine، storage، background execution، security، platform integration.
- **معايير الخروج.**
  1. حكم مكتوب لكل spike.
  2. قائمة تكافؤ ADM النهائية موقَّعة، وفيها إجابات «نعم/لا» عن: proxy، retry، timeout، buffer، إعدادات torrent، خوارزميات checksum، صيغة النسخ الاحتياطي.
  3. قرارات العميل موقَّعة ورأي المحامي في D1 مكتوب.
  4. اسم الحزمة مسجَّل أو محاولة التسجيل موثَّقة بنتيجتها.
  5. نموذج أولي: تنزيل مقسَّم يُستأنف بعد `kill -9` على ثلاثة back-ends للتخزين.
- **المخاطر.** تأخر العميل أو المحامي. فشل spike أساسي (SAF أو UIDT على المصنِّعين) يغيّر التصميم. رفض التسجيل من اليمن.

### 5.3 Phase 1: MVP = نواة تكافؤ ADM / ADM Parity Core

- **الأهداف.** منتج يستبدل ADM عند مستخدم يمني من أول يوم، بلا إعلانات، وبموثوقية أعلى.
- **الفئات المشمولة.**

| الفئة | ما يدخل |
|---|---|
| Engine | تقسيم ديناميكي حتى 16 جزءاً على الأقل، استئناف مُتحقَّق منه، journal، retry و timeout، stall watchdog، كشف التكرار، checksum |
| Protocols | HTTP/HTTPS؛ مصادقة basic؛ headers و cookies و referer و User-Agent لكل تنزيل |
| Network | Wi-Fi فقط، «انتظر Wi-Fi فوق حجم معيّن»، كشف metered، حد سرعة عام ولكل تنزيل، proxy أساسي |
| Queues | طابور واحد بترتيب وأولوية، حد التنزيلات المتزامنة (5 على الأقل كما في ADM)، بدء/إيقاف الكل |
| Link capture | share و VIEW intents، الحافظة عند الواجهة، إضافة متعددة، استيراد من txt، intent API المتوافق |
| Built-in browser | تبويبات، incognito، مسح البيانات، كاشف وسائط MP3/MP4 |
| Media/streams | m3u8 و MPEG-DASH، دمج TS إلى MP4 عبر Media3، كشف DRM والرفض |
| Torrent | ملف torrent و magnet، اختيار الملفات، بذر اختياري بحد رفع، force check و announce |
| Scheduling | جدولة بالساعة للتطبيق ولكل تنزيل، شروط شحن وبطارية |
| UI | قائمة، فلاتر، فرز، محرِّر التنزيل، رسم السرعة، الوضع البسيط افتراضياً |
| Notifications/widgets | إشعار تقدم بأزرار، widget، Quick Settings tile، app shortcuts |
| Appearance | فاتح، داكن، تلقائي، ألوان |
| File management | فئات تلقائية، مجلد لكل فئة، فتح ومشاركة، تثبيت APK بتأكيد |
| Settings/backup | تصدير واستيراد الإعدادات والقائمة، site profiles |
| Security/privacy | مطهِّر الأسماء، تشديد WebView، صفر trackers |
| Statistics/logs | إحصاءات التنزيل، سجل أحداث، مفسِّر أخطاء أساسي |
| Platform/accessibility | فحص الجاهزية، TalkBack كامل، RTL، عربية وإنجليزية |
| Updater | تحديث ذاتي موقَّع |

- **معايير الخروج.**
  1. ≥ 95% من صفوف قائمة ADM المؤكَّدة تعمل، والباقي في سجل الاستثناءات بسبب مكتوب.
  2. 10,000 دورة kill/resume عشوائية: تطابق بايتي 100%.
  3. محاكاة قطع الكهرباء: 200 قطع على 3 أجهزة بلا ملف تالف صامت.
  4. soak 72 ساعة على Pixel و Samsung و Xiaomi: لا تنزيل يضيع، وكل قتل يُكتشف ويُشرح.
  5. مرور TalkBack اليدوي بالعربية على كل شاشة. صفر عيوب RTL من الدرجة الأولى.
  6. crash-free ≥ 99.5% و ANR < 0.2% لدى ≥ 200 مختبِر beta.
  7. APK أساسي لكل ABI ضمن الهدف المحدَّد بعد قياس Phase 0 (المقترح < 25 MB).
  8. مراجعة أمنية داخلية بقائمة القسم 7.5 بلا بند حرج مفتوح.
- **المخاطر.** قتلة الخلفية عند المصنِّعين. أداء SD card. تضخم النطاق من جرد ADM. انحدار torrent كما في ADM 14.0.43.

### 5.4 Phase 2: تكافؤ سوق Android / Android-Market Parity

- **الأهداف.** لا سبب يبقي المستخدم على 1DM أو FDM أو AB DM أو Download Navi أو Turbo DM أو Gopeed.
- **الفئات المشمولة.**
  - Engine/Network: حتى 32 جزءاً و 30 تنزيلاً متزامناً (1DM+)، أجزاء لكل نطاق، قواعد لكل host، ثلاثة أوضاع سرعة (FDM)، SOCKS5 و proxy بمصادقة، DNS مخصص، تعدد الشبكات (Turbo DM)، حد بيانات يومي (1DM)، شروط roaming.
  - Protocols: FTP/FTPS.
  - Torrent: تحرير trackers، قوائم trackers من URL، PeX، IP filter، حدود نسبة ووقت البذر، sequential.
  - Browser: ad block، userscripts اختيارية، مدير كلمات مرور، desktop mode، grabber الصفحة، معاينة قبل التنزيل، مشغّل مدمج مع PiP.
  - Queues/Scheduling: طوابير متعددة، جدولة بأيام الأسبوع، حد تنزيل داخل الجدولة.
  - File management: مجلد مخفي/خاص، hashes (MD5، SHA-1، SHA-256)، حل التكرار بأربع طرق (AB DM)، مدير ملفات مدمج.
  - Settings/backup: نسخ احتياطي سحابي مشفَّر، استيراد قوائم ADM و 1DM.
  - Remote: REST API و webhooks (Gopeed)، عميل تحكم في aria2 بعيد (Aria2App).
  - UI/Notifications: حتى أربع tiles قابلة للتخصيص، معالج صلاحيات مع الأسباب، مفسِّر أخطاء كامل مع حلول.
- **معايير الخروج.** ≥ 90% من القائمة الموحَّدة. crash-free ≥ 99.5% في beta عام. اختبار اختراق خارجي للـ WebView والـ intents ومعالجة الملفات بلا بند حرج. أول عملية بيع حقيقية بمفتاح ترخيص. مقارنة أداء منشورة مع ADM و 1DM و FDM على نفس الجهاز.
- **المخاطر.** أقسام التطبيقات المغلقة (FDM، Turbo DM) مبنية على صفحة أو اثنتين؛ قد يظهر نطاق جديد. فواتير بيانات المستخدم مع تعدد الشبكات. مسار الدفع.

### 5.5 Phase 3: تكافؤ سطح المكتب / Desktop Parity

- **الأهداف.** نقل ما يُنقل من IDM و JDownloader و aria2 و FDM و XDM و عملاء torrent.
- **الفئات المشمولة.**
  - Queues/Scheduling (IDM): طوابير مسماة بتزامن وجدول وأفعال لاحقة لكل طابور، synchronization queue، حصة «N MB كل M ساعة»، جدول استثناءات لكل خادم، أفعال لاحقة قابلة للإلغاء.
  - Site capture: Site Grabber بمشاريع وعمق وفلاتر وتحويل روابط للتصفح offline، FTP/SFTP/WebDAV browser، معاينة محتوى ZIP عن بعد واختيار ملفات منه بطلبات range.
  - Automation (JDownloader): LinkGrabber، Packagizer، خمسة أنواع LinkCrawler rules، Folder Watch عبر SAF، حاويات واستيراد (Metalink، NZB كقراءة، ملفات اختصارات)، مطابق Event Scripter عبر `rules` و T2، قواعد استخدام الحسابات، حل captcha في WebView.
  - Post-processing: استخراج أرشيف متعدد الأجزاء بقائمة كلمات مرور، حذف بعد الاستخراج، استخراج أثناء التنزيل لـ ZIP.
  - Engine/Network (aria2): مرايا و Metalink بـ hashes للقطع، خيارات متقدمة، PAC، قوائم تجاوز، NTLM.
  - Protocols: SFTP، SMB، WebDAV.
  - Remote: JSON-RPC متوافق مع aria2 (36 method و 6 notifications كمرجع)، واجهة ويب منزلية، تحكم في qBittorrent و Transmission و Deluge.
  - Torrent (تكافؤ العملاء): RSS مع قواعد، فئات ووسوم، إنشاء torrent، web seeds، ربط بواجهة شبكة، watched folders، حدود بديلة مجدوَلة.
  - Platform: تخطيطات tablet و foldable و Chromebook، اختصارات لوحة مفاتيح، drag-and-drop.
- **معايير الخروج.** ≥ 85% من القائمة القابلة للنقل. AriaNg يدير التطبيق بلا تعديل. 50 موقعاً مرجعياً في اختبار Site Grabber. soak 72 ساعة مع خادم API يعمل.
- **المخاطر.** خادم طويل العمر يصطدم بحد 6 ساعات وبإذن الشبكة المحلية. فجوات البحث: FDM 6 بلا مرجع إعدادات، Xunlei و Synology من مصادر ثانوية. بدائل Android لإعادة الاتصال وإطفاء الجهاز محدودة بلا root.

### 5.6 Phase 4: المصادر الشاملة والـ plugins / Universal Sources and Plugins

- **الأهداف.** «تطبيق واحد لكل شيء» عبر نظام plugins مستدام.
- **الفئات المشمولة.**
  - Plugins: SDK موثَّق لـ T2، مستودع موقَّع، وضع مطوّر، واجهة T3 المنشورة.
  - Media/streams: Extractor Pack (قوائم تشغيل، قنوات، «observe sources»، ترجمات، SponsorBlock بعد حسم ترخيص بياناته **[غ.م]**، قص متعدد، قوالب أسماء).
  - Hoster accounts: Real-Debrid و AllDebrid و Premiumize و TorBox عبر واجهاتها الموثَّقة (device-code و PIN)، بعد مراجعة قانونية **[محامٍ]**.
  - Cloud: MEGA، Dropbox، Google Drive، pCloud، rclone؛ دفع الملفات المكتملة إلى السحابة.
  - Protocols: Usenet/NZB (إصلاح PAR2 بلا مكتبة متساهلة: فجوة معلنة)، ed2k (بعد حسم ترخيص jed2k)، IPFS عبر HTTP gateways موثوقة التحقق، Tor و I2P اختياريان.
  - Site capture: حفظ صفحات، معارض صور (gallery-dl هو GPL-2.0: داخل plugin فقط)، كتب إلكترونية من سلاسل ويب.
  - Browser: تقييم GeckoView flavour.
  - Platform: واجهة Android TV منفصلة مع «أرسل رابطاً من الهاتف».
- **معايير الخروج.** زمن وصول إصلاح extractor ≤ 72 ساعة من إصدار yt-dlp. ثلاثة plugins خارجية تعمل بالـ SDK وحده. اختبار هروب من الـ sandbox بلا نجاح. حجم الـ pack وزمن حل EJS ضمن حدود S4.
- **المخاطر.** دعوى أو إنذار بسبب الاستخراج. سحب تسجيل المطوّر. تقييد واجهات debrid تحت ضغط قانوني (حدث مع Real-Debrid). انكسار أسبوعي للـ extractors.

### 5.7 Phase 5: الابتكارات المميِّزة / Signature Innovations

المجلس C أبقى 15 ابتكاراً من 50 بحالة «غير موجود»، ووجد 8 موجودة و 27 موجودة جزئياً. الفرصة في البنود «الجزئية» هي جمعها وإتقانها لا السبق.

- **تُشحن هنا (غير موجودة في أي منتج مدروس، جدوى عالية أو متوسطة):** معاينة التكلفة بالعملة المحلية (14)، سجل الصرف لكل ملف وموقع ويوم (15)، مخطِّط الموعد النهائي (18)، خريطة سرعة متعلَّمة (19)، مشاركة offline مدمجة (27)، تحديث التطبيق والمحرك offline من هاتف لهاتف (31)، كتالوج حزم مكتبة offline (46).
- **تُتقَن هنا (موجودة جزئياً):** دفتر ميزانية البيانات بتاريخ انتهاء لكل SIM (13)، جدولة نوافذ التعرفة (17)، رفع torrent داخل الميزانية (26)، ترحيل التنزيل عبر هاتف آخر (29)، تسليم تنزيل غير مكتمل بخطوة واحدة (28)، مستشار النسخة الأصغر (22).
- **سُحبت إلى مراحل أبكر لأنها مبادئ لا إضافات:** وضع trickle (5) والاستئناف المُتحقَّق منه (2) ومعالج البقاء في الخلفية (47) والعربية أولاً (48) وتجربة قارئ الشاشة (49) والوضع البسيط/المتقدم مع مساعدة عربية (50) في Phase 1. إعادة التقاط الرابط آلياً (1) وكاشف captive portal (7) في Phase 2.
- **مستبعدة أو مؤجَّلة:** قراءة الرصيد من SMS/USSD (16) والاستقبال عبر SMS (33) محذوفتان؛ البديل لصق يدوي لرد المشغِّل. الباحث عن المصادر الشرعية (40) والتحديثات التفاضلية (24) والقواعد باللغة الطبيعية (36): قيمة أو جدوى منخفضة.
- **معايير الخروج.** كل ابتكار له مقياس نجاح محدَّد سلفاً ويُقاس في beta (مثال: نسبة المستخدمين الذين فعّلوا ميزانية بيانات؛ دقة تقدير التكلفة ±10% مقابل ما يدخله المستخدم). اختبار قابلية استخدام مع ≥ 10 مستخدمين يمنيين لكل ميزة.
- **المخاطر.** أدلة الطلب ضعيفة. هياكل الباقات والعروض الليلية وشبكات كروت Wi-Fi في اليمن **[غ.م]** وتؤخذ من العميل. صلاحيات المشاركة القريبة **[غ.م]**. قراءة استهلاك الجهاز كله تحتاج usage access وهو إعداد مقيَّد للتطبيقات الجانبية.

### 5.8 المسارات المستمرة / Continuous Tracks

| المسار | النشاط | الإيقاع |
|---|---|---|
| الجودة / Quality | بوابات الإصدار، soak لكل مصنِّع، مجموعة «سوء سلوك الخوادم» الملتقطة من الواقع | كل إصدار؛ soak شهري |
| الأمن / Security | مراجعة الاعتمادات والتراخيص، fuzzing للـ intents والأسماء، اختبار اختراق خارجي قبل 1.0 ثم سنوياً | أسبوعي آلي؛ سنوي خارجي |
| الترجمة / Localisation | مراجعة لغوية عربية من متحدث أصلي، pseudo-locale و RTL قسري في CI، محتوى مساعدة عربي | كل إصدار |
| صيانة الـ extractors | متابعة إصدارات yt-dlp، اختبار يومي آلي على مواقع مرجعية، نشر قواعد T1 | يومي آلي؛ نشر عند الحاجة |
| المنصة / Platform | متابعة معاينات Android 18، رفع targetSdk سنوياً، متابعة تواريخ developer verification | ربع سنوي |
| القانون / Legal | سجل الشكاوى، مراجعة الصياغة التسويقية، متابعة Yout v. RIAA | شهري |

---

## 6. الـ spikes التقنية قبل البرمجة / Technical Spikes Before Coding

كل spike محدود بـ 2–5 أيام عمل **[تقدير]**، وينتهي بمذكرة صفحة واحدة وحكم.

| # | الـ spike | السؤال الذي يجيب عنه | معيار النجاح / الفشل |
|---|---|---|---|
| S1 | أداء الكتابة العشوائية عبر SAF و FUSE | كم تكلفة 8–32 كاتباً موضعياً عبر SAF على SD (FAT32، exFAT) و USB-OTG مقابل المسار المباشر والداخلي، على Android 14–17؟ | نجاح: ≥ 70% من throughput المسار المباشر على نفس الوسيط **[تقدير للعتبة]**. فشل: يُعتمد «مقاطع مؤقتة داخلية ثم ضم» كافتراضي للوسائط القابلة للإزالة |
| S2 | صحة الاستئناف المقسَّم والـ journal | هل ترتيب «كتابة ← تثبيت ← تسجيل» يعطي تطابقاً بايتياً بعد `kill -9` وقطع كهرباء؟ ما تكلفة checkpoint كل ثانيتين؟ | نجاح: 1,000 دورة قتل و 50 قطع كهرباء بلا اختلاف بايت، وتكلفة ≤ 5% من throughput. فشل: تغيير الإيقاع أو آلية الـ journal |
| S3 | wrapper الـ torrent على أجهزة 16 KB | هل jlibtorrent و libtorrent4j يعملان على جهاز بصفحات 16 KB وعلى API 26؟ أي إصدار libtorrent يتبعان؟ | نجاح: تحميل وتنزيل magnet كامل على Pixel بوضع 16 KB ومحاكي API 26 بلا حوار توافق. يُختار الناجح الأحدث |
| S4 | تشغيل yt-dlp على Android | الحجم لكل ABI مع Python 3.11+ و QuickJS-NG و yt-dlp-ejs؟ زمن حل EJS على ARM ضعيف؟ Chaquopy أم youtubedl-android؟ هل تحديث ملفات Python يعمل عند target 37؟ | نجاح: استخراج من 10 مواقع مرجعية؛ زمن حل ≤ 10 ثوانٍ على جهاز 2 GB **[تقدير للعتبة]**؛ الحجم يُسجَّل ويُعرض على العميل. فشل Chaquopy: يبقى youtubedl-android (GPL) داخل الـ pack |
| S5 | حدود الالتقاط في WebView | ماذا يصل إلى `shouldInterceptRequest`؟ طلبات service workers؟ blob/MSE؟ هل يعمل العزل بعملية و profile منفصلين للـ incognito؟ ما إشارات DRM الموثوقة؟ | نجاح: التقاط الـ manifest في ≥ 80% من 30 صفحة مرجعية غير محمية؛ كشف DRM في 100% من 10 صفحات محمية معروفة. فشل: توسيع JS hooks أو تقديم تقييم GeckoView |
| S6 | سلوك UIDT على أجهزة المصنِّعين | هل job مثبَّت يعود بعد إعادة التشغيل دون ظهور التطبيق؟ هل يخضع UIDT لحصة Android 16؟ ماذا يحدث عند فقد قيد الشبكة وعودته؟ السلوك على HyperOS و One UI و EMUI و ColorOS؟ | نجاح: تنزيل 20 GB يكتمل والشاشة مطفأة على 4 مصنِّعين بعد تطبيق فحص الجاهزية. فشل على مصنِّع: مسار FGS بديل لذلك المصنِّع وتوثيق |
| S7 | FGS في Doze العميق وتسليم الـ 6 ساعات | هل يحتفظ FGS بالشبكة في Doze بلا إعفاء بطارية؟ هل نافذة 6 ساعات منزلقة أم ثابتة؟ هل تسليم `onTimeout` نظيف؟ | نجاح: لا crash عند المهلة في 20 محاولة بمهلة مقصَّرة عبر adb؛ إجابة موثَّقة للسؤالين |
| S8 | الحالة stopped وقتل السحب | هل السحب من Recents يعادل force stop على Xiaomi و Samsung و Huawei؟ هل تُعاد المنبهات عند الفتح التالي؟ | نجاح: المنبهات والـ jobs تُبنى من جديد خلال ثانية من الفتح؛ جدول سلوك لكل مصنِّع |
| S9 | النص العربي عند target 36 | هل ارتفاع السطر والاقتطاع سليمان بعد تجاهل `elegantTextHeight` وإلغاء خط الواجهة العربي؟ أي خط نرفق؟ | نجاح: لا قص للحركات أو الحروف في 30 شاشة نموذجية بمقياس خط حتى 200% |
| S10 | ربط متعدد الشبكات | هل يعمل عميلان مربوطان بـ Wi-Fi والخلوي معاً داخل UIDT job واحد؟ ما الكسب الفعلي؟ | نجاح: كسب ≥ 30% من مجموع السرعتين الأضعف **[تقدير للعتبة]** بلا تسرب خارج سياسة الشبكة |
| S11 | بناء FFmpeg خاص وتغطية Media3 | هل بناء LGPL فقط (بلا GPL)، ديناميكي، محاذى 16 KB، ينجح بـ NDK r28+؟ ما الذي يغطيه Media3 وحده؟ | نجاح: دمج HLS ← MP4 و DASH ← MP4/MKV لعشر عينات؛ فحص محاذاة ناجح؛ سطر configure موثَّق |
| S12 | واجهة T3 والفصل القانوني | هل واجهة IPC العامة تكفي وظيفياً؟ هل يراها المحامي فصلاً كافياً عن GPL؟ | نجاح: نموذج يستخرج عبر IPC فقط بلا كود مشترك، ورأي مكتوب من المحامي. فشل: المسار المتساهل (Chaquopy) |
| S13 | تسجيل المطوّر من اليمن | هل تُقبل وثائق العميل ورسم 25 USD من موقعه؟ عبر Play Console أم Android Developer Console؟ | نجاح: حساب مُتحقَّق وحزمة مسجَّلة. فشل: مسار المنظمة الأجنبية أو الشريك |
| S15 | التحديث الذاتي | ما شروط التحديث الصامت عبر `PackageInstaller` على Android 14–17؟ كيف يتفاعل مع التحقق والـ advanced flow؟ | نجاح: تحديث بنقرة واحدة على الأقل في كل الإصدارات؛ الشروط موثَّقة |
| S16 | OkHttp للتقسيم | فرض HTTP/1.1 أم pool لكل مقطع؟ هل SOCKS5 بمصادقة يعمل؟ ما حالة HTTP/3 في OkHttp الآن؟ | نجاح: N اتصال TCP فعلي مُثبَت بالتقاط حزم نحو خادم HTTP/2 |
| S17 | محدِّد الذاكرة في Android 17 | هل يُقتل التطبيق مع متصفح و torrent و FFmpeg نشطة؟ هل يكفي فصل العمليات؟ | نجاح: لا قتل `MemoryLimiter` في ساعة ضغط على جهاز 4 GB؛ ذاكرة المحرك تُقاس |
| S18 | خط الأساس وجرد ADM | ما أرقام ADM و 1DM و FDM على أجهزتنا (سرعة، CPU، ذاكرة، بطارية، إقلاع)؟ ما القائمة الكاملة لإعدادات ADM؟ | نجاح: جدول قياسات بمنهج قابل للتكرار؛ قائمة تكافؤ ADM موقَّعة |
| S19 | الحجز المسبق والـ volumes | هل `allocateBytes` يعمل على الـ volumes العامة؟ هل MediaStore يُدرج في volume ثانوي (SD)؟ سلوك exFAT في الكتابة الموضعية؟ | نجاح: مصفوفة سلوك موثَّقة لكل تركيبة |
| S20 | ربط Cronet بالشبكة | هل Cronet أو `HttpEngine` يربط الطلب بشبكة محددة على Android 14+؟ | نجاح أو فشل يحدد إن كان HTTP/3 متاحاً مع تعدد الشبكات |

الأولوية: S2 و S6 و S1 و S13 و S12 أولاً لأن فشلها يغيّر المعمارية أو الجدوى.

---

## 7. خطة الجودة / Quality Plan

### 7.1 استراتيجية الاختبار / Test Strategy

| المستوى | ما يُختبر | الأدوات والطريقة |
|---|---|---|
| Unit (JVM) | مجدول التقسيم، حساب النطاقات، مصفوفة مدقق الاستئناف (strong/weak ETag، Last-Modified، لا شيء، طول متغيّر)، مطهِّر الأسماء (fuzzing)، rate limiter، آلة حالات الطابور، محرك القواعد | property-based: أي تداخل pause/kill/resume ينتج ملفاً مطابقاً |
| Integration مع خادم يحقن الأعطال | قطع وسط الجسم، تجمّد، خنق، 200 رداً على range، `Content-Length` خاطئ، تغيّر ETag أثناء التنزيل، 429/503 مع `Retry-After`، حلقات redirect، روابط موقَّعة تنتهي، HTTPS ← HTTP، gzip على ranges، HTTP/2 GOAWAY، صفحة captive portal | خادم محلي (MockWebServer أو rig مخصص). تشكيل الشبكة بـ `tc netem` أو Toxiproxy: تأخير، فقد، إعادة ترتيب، درجات سرعة |
| Instrumentation على الأجهزة | مصفوفة المضيف (3.7) بمفاتيح adb: مهلة FGS مقصَّرة، `cmd jobscheduler`، standby buckets، Doze قسري، قتل العملية، إعادة تشغيل، Stop من Task Manager، انتقال Wi-Fi ↔ خلوي، وضع الطيران، VPN، Data Saver، امتلاء التخزين، نزع SD/OTG، سحب صلاحية أثناء التنزيل، تغيير المنطقة الزمنية والساعة | آلي حيث أمكن، يدوي للباقي |
| مصفوفة التخزين | داخلي ext4/f2fs، MediaStore، SAF على SD (FAT32، exFAT)، USB-OTG، ملفات > 4 GiB، torrent بـ 100,000 ملف، أسماء طويلة وعربية و emoji و RTL-override | آلي + يدوي |
| Soak طويل | طابور 72 ساعة لكل مصنِّع مع قتل عشوائي؛ تشغيل يومي آلي مقابل CDNs حقيقية | أجهزة مملوكة لا مزرعة |
| محاكاة قطع الكهرباء | قطع فعلي للطاقة أثناء الكتابة (جهاز ببطارية قابلة للفصل أو `reboot -p` و `sysrq` حيث يُتاح)؛ بعده تحقق hash كامل | 200 قطع قبل كل إصدار رئيسي |
| الأمن | fuzzing للمكوّنات المصدَّرة، مجموعة أرشيفات traversal و bombs، تأكيدات إعداد WebView، تشغيل عبر MITM proxy، Android Lint و detekt و MobSF، فحص الاعتمادات والتراخيص | CI + يدوي |
| بوابات الإصدار | macrobenchmark و baseline profiles، كشف التسريب، StrictMode نظيف، فحص محاذاة 16 KB، فحص التراخيص، فحص قابلية إعادة البناء | CI؛ فشل أي بوابة يوقف الإصدار |

### 7.2 مصفوفة الأجهزة / Device Matrix

| الفئة | الأجهزة (الحد الأدنى) |
|---|---|
| مرجع AOSP | Pixel على Android 14 و 15 و 16 و 17، أحدها بصفحات 16 KB |
| Samsung One UI | جيلان، أحدهما tablet أو foldable |
| Xiaomi/Redmi/POCO HyperOS | جهاز متوسط وجهاز رخيص |
| Huawei (EMUI/HarmonyOS بلا GMS) | جهاز واحد على الأقل |
| Oppo/realme/OnePlus | جهاز واحد |
| Tecno/Infinix | جهاز واحد (مهم في المنطقة) |
| ذاكرة منخفضة | جهاز 2 GB RAM على Android 8–10، وجهاز Android Go على 12–13 |
| أدنى إصدار | جهاز أو محاكي API 26 |
| لاحقاً | Chromebook، Android TV |

الموديلات الشائعة في اليمن **[غ.م]**؛ تُعدَّل المصفوفة ببيانات العميل. مزرعة أجهزة تصل لـ Huawei و Tecno و Xiaomi بتكلفة مقبولة من موقع العميل: سؤال مفتوح.

### 7.3 أهداف الأداء / Performance Targets

لا يوجد benchmark عام موثوق لمديري التنزيل على Android. ادعاء IDM «حتى 5×» تسويق بلا منهج منشور. لذلك: المقاييس معرَّفة الآن؛ الأرقام المقترحة من Team 7 **اقتراحات لا حقائق**؛ الهدف النهائي يُثبَّت بعد قياس ADM و 1DM (و FDM و Chrome) على نفس الجهاز والشبكة والملفات في S18، ويُنشر المنهج.

| المقياس | التعريف | الرقم المقترح مؤقتاً | كيف يُثبَّت الهدف |
|---|---|---|---|
| Throughput | نسبة السرعة إلى خط أساس curl على نفس الخادم والشبكة | ≥ 95% حتى 1 Gbit/s | بعد القياس؛ لا يقل عن أفضل منافس على نفس الجهاز |
| سرعة على رابط ضعيف | زمن إكمال 100 MB على 1 Mbps مع فقد 5% | لا رقم | يُحدَّد بعد قياس ADM/1DM على نفس الشروط |
| CPU المحرك | استهلاك عند 100 MB/s على SoC متوسط | < 15% من نواة كبيرة | بعد القياس |
| ذاكرة المحرك | 8 تنزيلات × 8 مقاطع | < 64 MB بلا نمو | بعد القياس على جهاز 2 GB |
| الإقلاع البارد | حتى التفاعل | < 600 ms متوسط؛ < 1.2 s ضعيف | بعد القياس؛ لا أسوأ من ADM على نفس الجهاز |
| صحة الاستئناف | تطابق بايتي بعد قتل عشوائي | 100% في 10,000 دورة | هدف مطلق لا يُفاوَض عليه |
| فقد الـ checkpoint | بيانات تُعاد بعد قتل قاسٍ | ≤ ثانيتين لكل مقطع | بعد S2 |
| حجم القائمة | تمرير 10,000 عنصر سجل و 500 في الطابور | 60 fps بلا تقطيع | macrobenchmark |
| البطارية | تنزيل نشط على Wi-Fi | ضمن 10% من Chrome لنفس الملف | بعد القياس |
| الاستقرار | crash-free sessions و ANR | ≥ 99.8% و < 0.1% عند 1.0 | من تقارير opt-in |
| حجم APK | الأساسي لكل ABI بلا محركات اختيارية | < 25 MB | بعد أول بناء كامل |
| التعافي بعد تبديل الشبكة | زمن استئناف كل المقاطع | < 3 ثوانٍ | بعد القياس |

### 7.4 فحوص قبول إمكانية الوصول و RTL / Accessibility and RTL Acceptance

**إمكانية الوصول:**

1. كل عنصر تحكم له label ووصف حالة في TalkBack. لا أزرار أيقونات بلا تسمية.
2. التقدم يُعرض كـ range info مع إعلانات live-region مخنوقة. لا استخدام لـ `announceForAccessibility` (مهمل في Android 16).
3. كل فعل له تأكيد منطوق.
4. أهداف اللمس ≥ 48 dp. التباين ≥ 4.5:1. اللون ليس الإشارة الوحيدة للحالة.
5. مقياس الخط حتى 200% بلا قص. احترام reduce-motion.
6. تشغيل كامل بلوحة المفاتيح و D-pad و switch access مع focus ظاهر.
7. Accessibility Scanner واختبارات Compose semantics في CI. مرور TalkBack يدوي لكل إصدار بالعربية والإنجليزية.

**RTL والعربية:**

1. `supportsRtl=true`، و start/end في كل مكان. أيقونات الاتجاه معكوسة؛ قرار مكتوب لشريط التقدم وأزرار التشغيل.
2. عزل bidi حول URLs وأسماء الملفات والمسارات والسرعات والأحجام داخل الجمل العربية. URLs والمسارات تبقى LTR.
3. الأرقام: افتراضي اللغة مع خيار للمستخدم (غربية أو مشرقية). الافتراضي المفضَّل للجمهور سؤال للعميل.
4. صيغ الجمع العربية الست في الموارد. لا تركيب نصوص بالوصل.
5. خط بتغطية عربية جيدة وارتفاع سطر مختبَر عند target 36 (S9). اختبار الاقتطاع والـ ellipsis.
6. لغة لكل تطبيق (`localeConfig`) **[غ.م]**. pseudo-locale و RTL قسري في CI. مراجعة متحدث أصلي.
7. أسماء الملفات العربية تُحفظ كما هي بلا نقل حرفي (خطأ موثَّق في AB DM).
8. المطهِّر يحيّد محارف RTL-override التي تُخفي الامتداد.
9. قرار: هل محتوى المساعدة العربي داخل APK أم يُنزَّل (حجم)؟

## 8. الخطة القانونية والامتثال / Legal and Compliance Plan

لا شيء في هذا القسم مشورة قانونية. كل بند موسوم **[محامٍ]** يُعرض على محامٍ قبل الإطلاق.

### 8.1 وضعية حقوق النشر والإزالة / Copyright and Takedown Posture

حقائق مؤكَّدة:

- أكتوبر 2020: GitHub أزال youtube-dl بإشعار RIAA مبني على DMCA §1201 ثم أعاده في نوفمبر 2020.
- ألمانيا: محكمة هامبورغ الإقليمية (2023) ثم المحكمة الإقليمية العليا (نوفمبر 2024) حمّلتا المستضيف Uberspace المسؤولية عن استضافة موقع youtube-dl. الاستئناف التالي لم يُحسم.
- الولايات المتحدة: Yout v. RIAA رُفضت ابتدائياً نهاية 2022، والاستئناف أمام الدائرة الثانية كان معلقاً في أبريل 2026. الحالة بعد ذلك **[غ.م]**.
- Tachiyomi أوقف التطوير في يناير 2024 بعد تهديدات قانونية بسبب إضافات تصل لمحتوى مقرصن.
- Real-Debrid قيّد واجهته تحت ضغط قانوني فرنسي.

الوضعية:

1. التطبيق مدير تنزيلات عام. لا أسماء خدمات ولا شعاراتها في الاسم أو الوصف أو اللقطات أو الإعلانات أو ردود الدعم.
2. النواة تلتقط ما تطلبه الصفحة نفسها بشكل عام. الاستخراج الخاص بالمواقع في Extractor Pack منفصل واختياري.
3. لا استضافة ولا فهرسة ولا بحث عن محتوى. بحث torrent لا يأتي مُعَدّاً مسبقاً؛ يثبّته المستخدم كـ plugin.
4. عنوان بريد لحقوق النشر وإجراء معالجة شكاوى سريع وموثَّق. تنبيه: ملاذات DMCA تحمي مستضيفي محتوى المستخدمين لا صانع الأداة من دعاوى §1201 **[غ.م]** **[محامٍ]**.
5. لا لغة تحريض في أي مكان (معيار النية في Cox).
6. صمود البنية: مسجِّل نطاق واستضافة خارج الولايات الأكثر ملاءمة للمدّعين، مرايا للإصدارات، لا اعتماد على حساب توزيع واحد.
7. قرار مفتوح للعميل والمحامي: هل يُشحن الاستخراج الخاص بالمواقع أصلاً، وهل تُضبط افتراضياته جغرافياً (ألمانيا)؟ **[محامٍ]**

### 8.2 الشروط وسياسة DRM والخصوصية / Terms, DRM Policy, Privacy Policy

| الوثيقة | المحتوى الأساسي |
|---|---|
| شروط الاستخدام (عربي وإنجليزي) | المستخدم مسؤول عن امتلاك حق تنزيل ما ينزّله. لا ضمان. لا بند يمنع الهندسة العكسية للمكوّنات LGPL (شرط FFmpeg) |
| سياسة DRM | التطبيق لا يتجاوز أي حماية. يكشف Widevine و PlayReady و FairPlay ويرفض برسالة واضحة. لا مفاتيح CDM، لا استخراج مفاتيح، لا انتحال خادم تراخيص، لا مُدخل «الصق مفاتيحك» |
| سياسة الخصوصية (عربي وإنجليزي) | قصيرة وبلغة بسيطة: لا حساب، لا إعلانات، لا analytics. السجل والـ cookies والأسرار على الجهاز. تقارير الأعطال opt-in بلا معرّفات وبلا تخزين IP مع تنقيح URLs والأسماء والمسارات. مدد الاحتفاظ لبيانات الأعطال وسجلات التراخيص. عنوان تواصل |
| وضعية GDPR | بيان تقليل البيانات؛ اتفاقية معالجة مع أي مزوّد دفع؛ ممثل في الاتحاد الأوروبي إن استُهدف مستخدموه بحجم **[محامٍ]** |
| إفصاح torrent | عنوان IP مرئي للأقران. الرفع جزء من البروتوكول ويُحسب من الباقة |
| شروط واجهات الطرف الثالث | VirusTotal المجاني: 4 طلبات/دقيقة و 500/يوم وممنوع في المنتجات التجارية، فلا يُستخدم. OpenSubtitles: 5/يوم مجهولاً و 20/يوم بحساب مجاني. ترخيص بيانات SponsorBlock **[غ.م]** |

### 8.3 الامتثال للتراخيص / Licence Compliance

1. **الإسناد.** شاشة «تراخيص المصادر المفتوحة» تولَّد آلياً من SBOM وتشمل كل مكتبة ونص ترخيصها (Apache-2.0، MIT، BSD، BSL-1.0، MPL-2.0، ترخيص curl).
2. **LGPL (FFmpeg، وإن استُخدمت: jcifs-ng، 7-Zip-JBinding).** ربط ديناميكي. إمكانية إعادة الربط. توزيع مصدر FFmpeg المطابق تماماً وسطر configure. ذكر في شاشة «حول» وفي الشروط. لا `--enable-nonfree` ولا `--enable-gpl` ولا libx264. لا حظر للهندسة العكسية في الـ EULA.
3. **MPL-2.0 (adblock-rust، وGeckoView إن اعتُمد).** نشر أي ملف MPL معدَّل.
4. **GPL-3.0 (Extractor Pack).** مصدر الـ pack كاملاً منشور مع كل إصدار، مع عرض مكتوب للمصدر داخل الـ pack. لا كود GPL في النواة.
5. **عناصر تحتاج حسماً:** ترخيص jed2k الغامض **[محامٍ]**؛ شروط unRAR **[غ.م]**؛ تراخيص uGet و jaudiotagger وبيانات SponsorBlock **[غ.م]**؛ smbj يُؤكَّد من الـ POM.
6. **براءات codecs.** صفحة FFmpeg القانونية تحذّر من مطالبات على المنتجات التجارية (H.264، HEVC، AAC). التخفيف: codecs العتاد عبر Media3 أولاً، و remux بلا إعادة ترميز **[محامٍ]**.
7. **الأسماء المحجوزة.** Seal و YTDLnis يحجزان اسميهما. لا نستخدمهما ولا ننسخ كودهما في النواة.
8. **بوابة CI.** أي اعتماد GPL/AGPL في موديول مغلق يُفشل البناء. نسخ كود من مشاريع GPL ممنوع، ويُذكَّر به وكلاء AI في تعليمات المشروع.

### 8.4 العقوبات وضوابط التصدير / Sanctions and Export Considerations

كل هذا القسم **[محامٍ]**. ما تحققت منه التقارير فقط:

| البند | ما تأكّد | ما لم يتأكّد |
|---|---|---|
| البرنامج الأمريكي لليمن | قائمة أسماء (Executive Order 13611، 31 CFR Part 552)، ليس حظراً شاملاً | أثره على شخص العميل بعينه |
| السياق المصرفي | عقوبات يناير 2025 على بنك يمني، وإعادة تصنيف الحوثيين في مارس 2025؛ بنوك أجنبية ترفض مدفوعات مرتبطة باليمن (de-risking)؛ الحوالة والصرافون يحملون جزءاً كبيراً من التدفق | الفرق العملي بين صنعاء وعدن للعميل |
| Google developer verification | المطوّرون في دول خاضعة لعقوبات شاملة لا يتحققون؛ لا قائمة دول | هل اليمن مقبول في Android Developer Console |
| Google Play | اليمن مدعوم لتسجيل المطوّر والتاجر | — |
| GitHub | ضوابطه تسمّي القرم ودونيتسك ولوغانسك وكوريا الشمالية، لا اليمن. الأفراد المدرجون مقيَّدون أينما كانوا | — |
| تصدير برمجيات التشفير عبر خدمات أمريكية | — | تذكُّر عضو المجلس غير المتحقَّق: استثناء بالإخطار للمصدر المفتوح العلني، ومعاملة مختلفة للثنائيات المغلقة **[غ.م]** |
| توقيع الكود | APK موقَّع ذاتياً بلا سلطة شهادات، فلا شراء شهادة يمكن حجبه **[غ.م]** | — |
| حسابات الاستضافة (crash backend، موقع) | — | قد تُغلق بـ de-risking كحساب الدفع؛ الولاية القضائية للمستضيف قرار مفتوح |

الأسئلة للمحامي بالترتيب: (1) كفاية فصل الـ plugin عن GPL. (2) أي ولاية تنشر التطبيق. (3) الكيان الأجنبي: النوع والبلد والضريبة. (4) التشفير والتصدير. (5) شحن الاستخراج الخاص بالمواقع. (6) تكامل debrid. (7) قبول العملات المستقرة.

---

## 9. التوزيع والعمليات / Distribution and Operations

### 9.1 إدارة مفاتيح التوقيع ونسخها الاحتياطي / Signing-Key Management

فقدان المفتاح يعني استحالة تسجيل الحزمة. هذا خطر استمرارية أعمال.

| البند | القرار |
|---|---|
| التوليد | offline على جهاز نظيف غير متصل |
| الحفظ | hardware token أو HSM. لا يوجد «upload key» منفصل للـ APK الخام، فالتوقيع يجري على جهاز مقفل مخصص |
| النسخ الاحتياطي | نسختان مشفَّرتان في موقعين جغرافيين منفصلين. عبارة المرور مقسَّمة بين شخصين |
| اختبار الاسترداد | مرة كل 6 أشهر: استرداد وتوقيع بناء تجريبي |
| التدوير | APK Signature Scheme v3/v3.1 مع lineage **[غ.م]**. developer verification يسمح بعدة مفاتيح لكل حزمة |
| الخلافة | إجراء مكتوب: من يستلم المفاتيح عند غياب صاحبها |
| مفاتيح أخرى | مفتاح manifest التحديث (offline، مع خطة تدوير: مفتاحان عامان في التطبيق)، مفتاح تراخيص Ed25519، مفتاح مستودع الـ plugins. كل مفتاح منفصل |
| الحزم | مفتاح للنواة ومفتاح للـ Extractor Pack. بناءات debug و beta بأسماء حزم مسجَّلة منفصلاً أو بالتوزيع المحدود |

### 9.2 قنوات الإصدار / Release Channels

| القناة | الجمهور | الإيقاع **[تقدير]** | ملاحظات |
|---|---|---|---|
| Nightly/internal | الفريق | يومي | توزيع محدود (20 جهازاً) |
| Beta | مختبرون متطوعون | كل أسبوعين | rollout مرحلي بنسب |
| Stable | الجميع | كل 4–6 أسابيع | بعد كل بوابات 7.1 |
| Hotfix | الجميع | عند الحاجة | مسار سريع بنفس البوابات الأمنية |

ترتيب منافذ التوزيع: الموقع الخاص + GitHub Releases (متوافق مع Obtainium) ← مستودع بصيغة F-Droid مستضاف ذاتياً ← Galaxy Store و Xiaomi GetApps و Huawei AppGallery حيث تسمح السياسة ببناء «store-safe» (سياساتها تجاه منزِّلات الفيديو والـ torrent **[غ.م]**) ← مراقبة الكتالوجات الخارجية ضد النسخ المعدَّلة. مستودع F-Droid الرئيسي يشترط مصدراً مفتوحاً كاملاً فلا يصلح للنواة المغلقة.

### 9.4 الموقع والمرايا والدعم / Website, Mirrors, Support

- **الموقع:** صفحة تنزيل مع SHA-256 وتوقيع منفصل لكل APK، صفحة مساعدة التثبيت (مصادر غير معروفة، رسائل Play Protect، الـ advanced flow)، توثيق intent API وواجهة T3، سياسة الخصوصية والشروط، `security.txt`.
- **المرايا:** مرآتان على الأقل عند مزوّدين مختلفين وولايات مختلفة. GitHub Releases مرآة أولى. التطبيق يعرف قائمة مرايا موقَّعة.
- **الدعم:** مساعدة عربية داخل التطبيق تعمل offline. بريد دعم. قناة مجتمع عربية. حزمة تشخيص يراها المستخدم قبل إرسالها. قاعدة: لا لغة تحريض في أي رد.
- **مكافحة النسخ المزيفة:** نشر بصمة شهادة التوقيع، وشاشة «تحقق من أصالة هذه النسخة» داخل التطبيق.

### 9.5 تقارير الأعطال بلا تتبع / Crash Reporting Without Tracking

- مغلقة افتراضياً، أو يُسأل المستخدم عند أول عطل.
- ACRA (أو Sentry مستضاف ذاتياً) إلى نقطة نملكها. المقترح في Team 7 استضافة في الاتحاد الأوروبي؛ من يستضيف وتحت أي ولاية قرار مفتوح بسبب خطر إغلاق الحساب (M22).
- لا معرّفات جهاز. IP لا يُخزَّن. URLs والأسماء والمسارات تُنقَّح. المستخدم يرى التقرير قبل الإرسال.
- بديل offline: تصدير التقرير كملف يرسله المستخدم يدوياً.
- المقاييس المجمَّعة (crash-free) تُحسب من المشتركين فقط ويُذكر ذلك عند نشرها.

### 9.6 إيقاع تحديث الـ extractors والمحرك / Update Cadence

| المكوّن | الإيقاع **[تقدير]** | القناة |
|---|---|---|
| yt-dlp داخل الـ pack | خلال 72 ساعة من إصدار upstream مستقر، بعد اختبار آلي؛ مع rollback | تحديث داخل الـ pack بقاعدة R4 |
| Extractor Pack APK (Python، JS runtime، FFmpeg) | شهري أو عند ثغرة | APK موقَّع |
| قواعد T1 (sniffing، site profiles، فلاتر) | أسبوعي أو عند الحاجة | manifest موقَّع صغير |
| Plugins T2 | بحسب مؤلفها | مستودع موقَّع |
| libtorrent و FFmpeg و Cronet | ربع سنوي أو فوراً عند CVE | مع إصدار التطبيق |
| OkHttp و Media3 و Compose | مع كل إصدار stable بعد اختبار الانحدار | مع إصدار التطبيق |
| targetSdk | سنوي (تحذير Play Protect عند فارق أكثر من مستويين) | إصدار رئيسي |

---

## 10. سجل المخاطر / Risk Register

| # | الخطر | الاحتمال | الأثر | التخفيف | الدور المالك |
|---|---|---|---|---|---|
| 1 | رفض أو سحب تسجيل developer verification (هوية، فحص عقوبات، شكاوى) | متوسط | حرج | تسجيل مبكر؛ مساران (فرد، منظمة أجنبية)؛ نواة «نظيفة» بلا استخراج مواقع؛ قنوات لا تمر بالتحقق | مدير الإصدارات |
| 3 | فقدان أو تسريب مفتاح التوقيع | منخفض | حرج | 9.1: HSM، نسختان، اختبار استرداد نصف سنوي، خلافة مكتوبة | مدير الإصدارات |
| 4 | إنذار قانوني أو دعوى بسبب الاستخراج أو الـ torrent | متوسط | حرج | فصل الـ pack؛ لا DRM؛ لا أسماء خدمات؛ إجراء شكاوى؛ مرايا؛ محامٍ | مدير المنتج + محامٍ |
| 5 | المحامي يرفض فصل GPL عبر IPC | متوسط | مرتفع | المسار المتساهل (yt-dlp + Chaquopy)؛ الواجهة نفسها | المعماري |
| 6 | قتلة الخلفية عند Xiaomi و Huawei و Samsung يوقفون التنزيلات | مرتفع | مرتفع | فحص الجاهزية؛ كشف القتل وشرحه؛ soak لكل مصنِّع؛ استئناف بضغطة | مهندس المنصة |
| 7 | Google تشدّد UIDT أو `specialUse` أو all-files access في Android 18 | متوسط | مرتفع | طبقة المضيف قابلة للتبديل؛ ثلاثة back-ends للتخزين؛ متابعة المعاينات | المعماري |
| 8 | تلف صامت للملف بعد الاستئناف | منخفض | حرج | ترتيب الـ journal؛ `If-Range`؛ إعادة جلب التداخل؛ 10,000 دورة في CI | مهندس المحرك |
| 9 | أداء سيئ على SD/exFAT عبر SAF | مرتفع | متوسط | S1؛ استراتيجية كتابة لكل وجهة؛ فحص مسبق؛ شرح للمستخدم | مهندس المحرك |
| 10 | انكسار الـ extractors أسبوعياً وسباق YouTube (JS، PO token) | مرتفع | متوسط | تحديث yt-dlp مستقل مع rollback؛ اختبار يومي؛ رسالة «حدِّث المحرك وأعد المحاولة» | مهندس الوسائط |
| 11 | تضخم النطاق («كل ميزة في أي مدير تنزيلات») | مرتفع | مرتفع | قوائم تكافؤ لكل مرحلة؛ سجل استثناءات؛ معايير خروج بنسب | مدير المنتج |
| 12 | خط أساس ADM ناقص (مرفوض من المجلس A) | مؤكَّد حالياً | متوسط | جرد على جهاز واستخراج strings في Phase 0 | قائد الجودة |
| 13 | تلوث GPL عبر اعتماد عابر أو كود منسوخ (بما فيه من وكلاء AI) | متوسط | مرتفع | بوابة CI؛ SBOM؛ تعليمات صريحة للوكلاء؛ مراجعة بشرية | مهندس الأمن |
| 14 | Play Protect يصنّف التطبيق (ينزّل ويفتح APK) | متوسط | مرتفع | لا صلاحيات محجوبة؛ targetSdk حديث؛ لا تثبيت تلقائي؛ صفحة مساعدة؛ استئناف لدى Google | مهندس الأمن |
| 15 | ثغرة في المتصفح المدمج | متوسط | مرتفع | عملية منفصلة؛ قائمة تشديد؛ اختبار اختراق؛ WebView النظام يتحدث تلقائياً | مهندس الأمن |
| 16 | فواتير بيانات غير متوقعة (تعدد الشبكات، بذر torrent، تحديثات) | متوسط | مرتفع (سمعة) | احترام metered افتراضياً؛ سؤال قبل الخلوي؛ الرفع داخل الميزانية؛ لا تحديث تلقائي على metered | مدير المنتج |
| 17 | محدِّد الذاكرة في Android 17 يقتل العملية | متوسط | متوسط | فصل العمليات؛ buffers محدودة؛ ملف low-RAM؛ S17 | مهندس المنصة |
| 18 | مكتبة أصلية غير متوافقة مع 16 KB أو متوقفة الصيانة (libtorrent4j، FFmpeg forks) | متوسط | متوسط | S3 و S11؛ امتلاك سكربتات البناء؛ فحص محاذاة في CI | مهندس المحرك |
| 19 | عيوب RTL وعربية (خط target 36، اقتطاع، bidi) | مرتفع | متوسط | S9؛ RTL قسري في CI؛ مراجع أصلي؛ فحوص 7.4 | قائد الجودة |
| 20 | أدلة الطلب ضعيفة فتُبنى ابتكارات لا يريدها أحد | متوسط | متوسط | مقابلات مع مستخدمين يمنيين؛ بيانات من العميل؛ مقياس نجاح لكل ابتكار | مدير المنتج |
| 21 | إغلاق حساب استضافة أو نطاق أو GitHub بـ de-risking | منخفض إلى متوسط | مرتفع | مرايا عند مزوّدين مختلفين؛ نسخ احتياطية للمستودع؛ لا حساب وحيد | مدير الإصدارات |
| 22 | مطوّر منفرد: نقطة فشل واحدة | مرتفع (في السيناريو i) | حرج | توثيق؛ خلافة المفاتيح؛ مستودع منسوخ؛ مراجع ثانٍ بدوام جزئي | العميل |
| 23 | قرصنة بناء Pro | مرتفع | منخفض إلى متوسط | مفاتيح offline؛ تنافس بالتحديثات والثقة؛ القيمة الخادمية لاحقاً | مدير المنتج |
| 24 | مطالبات براءات codecs | منخفض | متوسط | codecs العتاد أولاً؛ remux بلا ترميز؛ محامٍ | محامٍ |

---

## 11. الأدوار المطلوبة وما يستطيعه وكلاء AI / Team Roles and AI Agents

### 11.1 الأدوار / Roles

| الدور | المسؤولية | منفرد (i) | فريق من 4 (ii) |
|---|---|---|---|
| معماري Android رئيسي | الحدود، المراجعة، القرارات التقنية | المطوّر نفسه | أحد مهندسي Android |
| مهندس محرك وشبكات | `engine-core`، `protocol-*`، `net`، torrent | المطوّر نفسه | عضو متفرغ |
| مهندس Android للمنصة | `scheduler`، `storage`، `updater`، سلوك المصنِّعين | المطوّر نفسه | عضو متفرغ |
| مهندس Android للواجهة | `app`، `browser`، RTL، accessibility | المطوّر نفسه | عضو متفرغ (يشارك دور المعماري) |
| قائد جودة وإصدارات | خادم الأعطال، مصفوفة الأجهزة، soak، البوابات، التوقيع | المطوّر + مختبِر جزئي | عضو متفرغ |
| مهندس أمن | نموذج التهديد، المراجعات، اختبار الاختراق | خارجي بعقد | خارجي بعقد |
| مدير منتج | قوائم التكافؤ، الأولويات، التواصل مع العميل | العميل أو جزئي | جزئي |
| مصمم UX عربي | الوضع البسيط، RTL، نصوص الواجهة | جزئي | جزئي |
| مراجع لغوي عربي ومختبِر TalkBack | كل إصدار | جزئي | جزئي |
| محامٍ | D1، D3، الشروط، العقوبات | عند الطلب | عند الطلب |
| مشغّل دعم ومبيعات محلي | المفاتيح، الموزّعون، الدعم العربي | من Phase 2 | من Phase 2 |

### 11.2 ما يستطيعه وكلاء AI وما لا يستطيعونه / What AI Agents Can and Cannot Do

كل ما يلي حكم هذا الفريق **[تقدير]**.

| يستطيعون (بمراجعة بشرية) | لا يستطيعون أو لا يُسمح لهم |
|---|---|
| كتابة موديولات Kotlin النقية واختباراتها (المحرك، القواعد، المطهِّر) من مواصفات واضحة | اختبار على أجهزة حقيقية: Doze، قتلة المصنِّعين، SD، قطع الكهرباء. يحتاج إنساناً وأجهزة |
| بناء خادم حقن الأعطال وحالات الاختبار و property tests | الحكم على جودة العربية وتجربة TalkBack الفعلية |
| شاشات Compose، ViewModels، هجرات DB، كود متكرر | قرارات قانونية أو تفسير تراخيص. يجمعون النصوص؛ المحامي يقرر |
| محوّلات البروتوكولات فوق مكتبات موثَّقة | حمل مفاتيح التوقيع أو التوقيع أو النشر. ممنوع إعطاؤهم الأسرار |
| إعادة هيكلة، توثيق، ترجمة أولية، notices | التسجيل لدى Google، الدفع، التعامل مع الموزّعين |
| تحليل سجلات الأعطال واقتراح إصلاحات | ضمان عدم نسخ كود GPL من ذاكرتهم. يلزم فحص تشابه ومراجعة بشرية وبوابة CI |
| صيانة قواعد T1 ومتابعة تغيّرات yt-dlp | تأكيد سلوك منصة غير موثَّق. ما وُسم **[غ.م]** يُحسم بـ spike لا بثقة الوكيل |

قواعد العمل مع الوكلاء:

1. كل تغيير في `engine-core` و `security` و `updater` يراجعه إنسان سطراً سطراً.
2. لا دمج بلا اختبارات تمر. حزمة الاستئناف تعمل في كل PR.
3. تعليمات المشروع للوكلاء تتضمن: حدود الموديولات، قائمة التراخيص الممنوعة، القواعد R1–R4، قائمة الصلاحيات الممنوعة.
4. الوكلاء يعملون في بيئة بلا أسرار وبلا صلاحية نشر.
5. الوكيل يذكر عدم يقينه؛ أي ادعاء عن سلوك Android يُسنَد لمصدر أو لاختبار.

---

## 12. تعريف «جاهز لبدء البرمجة» / Definition of "Ready to Start Coding"

تبدأ برمجة Phase 1 عند تحقق كل البنود. بنود `engine-core` النقية يمكن أن تبدأ بعد المجموعتين أ و ب.

**أ. قرارات العميل**

- [ ] D1 موقَّع، ومعه رأي مكتوب من المحامي في فصل الـ plugin.
- [ ] D3: اسم الحزمة النهائي مجمَّد للنواة وللـ pack؛ التسجيل مكتمل أو نتيجته موثَّقة مع المسار البديل.
- [ ] D4 و D5 و D6 موقَّعة. بيانات إصدارات Android والموديلات لدى مستخدمي العميل مستلَمة أو مسجَّل غيابها.
- [ ] العميل سلّم: هياكل الباقات، العروض الليلية، شبكات كروت Wi-Fi، تفضيل الأرقام.

**ب. النطاق**

- [ ] جرد ADM على جهاز مكتمل، وقائمة تكافؤ ADM موقَّعة (أمر المجلس A).
- [ ] قوائم تكافؤ Phase 2 و Phase 3 مستخرَجة من التقارير بعد تطبيق تصحيحات المجالس A و B و C.
- [ ] سجل الاستثناءات الأولي موقَّع (DRM، SMS، accessibility، إعلانات، فهرسة محتوى).
- [ ] معايير خروج Phase 1 مقبولة من العميل.

**ج. الـ spikes**

- [ ] S1 و S2 و S3 و S5 و S6 و S7 و S8 و S9 و S16 و S18 و S19 لها حكم مكتوب.
- [ ] S12 و S13 لهما حكم أو خطة بديلة مفعَّلة.
- [ ] S4 و S10 و S11 و S14 و S15 و S17 و S20 لها حكم أو موعد محدد قبل المرحلة التي تحتاجها.
- [ ] كل بند **[غ.م]** يمس Phase 1 أُغلق باختبار أو مصدر، أو قُبل كخطر في السجل.

**د. المعمارية**

- [ ] مخطط الطبقات مرسوم ومراجَع.
- [ ] واجهات `Transport` و `StorageBackend` و `Journal` و `ExecutionHost` و `BrowserEngine` وواجهة T3 مكتوبة كمواصفات.
- [ ] مخطط قاعدة البيانات v1 واستراتيجية الهجرة مراجَعان.
- [ ] مصفوفة المضيف (3.7) محدَّثة بنتائج S6–S8.
- [ ] القواعد R1–R4 وقائمة الصلاحيات معتمدة من مهندس الأمن.
- [ ] نموذج التهديد مراجَع.

**هـ. البنية الهندسية**

- [ ] مستودع بهيكل الموديولات وفحص module graph.
- [ ] CI: بناء، اختبارات، Lint، detekt، فحص تراخيص، SBOM، فحص 16 KB.
- [ ] خادم حقن الأعطال يعمل محلياً وفي CI.
- [ ] مفاتيح التوقيع مولَّدة، منسوخة في موقعين، واسترداد مختبَر مرة.
- [ ] الأجهزة المرجعية متوفرة: Pixel (16 KB)، Samsung، Xiaomi، Huawei، جهاز 2 GB، بطاقات SD بـ FAT32 و exFAT، USB-OTG.
- [ ] تعليمات وكلاء AI مكتوبة، وبيئتهم بلا أسرار.

**و. القانون والعمليات**

- [ ] مسودات شروط الاستخدام وسياسة الخصوصية وسياسة DRM بالعربية والإنجليزية.
- [ ] عنوان شكاوى حقوق النشر و `security.txt` جاهزان.
- [ ] نطاق الموقع ومرآتان محجوزة.
- [ ] مالك مسمّى لكل خطر في السجل.

---

## ملحق: أهم البنود غير المتحقَّق منها / Appendix: Key Unverified Items

| البند | يُحسم بـ |
|---|---|
| قبول اليمن في Android Developer Console ودفع الرسم | S13 |
| UIDT بعد إعادة التشغيل؛ UIDT وحصة Android 16؛ سلوكه عند المصنِّعين | S6 |
| FGS والشبكة في Doze العميق؛ طبيعة نافذة 6 ساعات | S7 |
| إنفاذ `specialUse` على التطبيقات الجانبية | S7 |
| تكلفة SAF و FUSE؛ sparse على exFAT؛ `allocateBytes` على الـ volumes العامة؛ MediaStore على SD | S1، S19 |
| حالة 16 KB في libtorrent4j؛ أدنى API في jlibtorrent (24 أم 26) | S3 |
| جهد تكامل yt-dlp عبر Chaquopy؛ زمن EJS؛ قواعد target 37 لملفات Python | S4 |
| حدود `shouldInterceptRequest`؛ عزل WebView؛ إشارات DRM | S5 |
| ترخيص GeckoView وحجمه وقدرته على الاعتراض | تقييم Phase 4 |
| SOCKS5 بمصادقة في OkHttp؛ ربط Cronet بالشبكة | S16، S20 |
| شروط التحديث الصامت | S15 |
| خطوات المصنِّعين التفصيلية في 2026 | جمع يدوي في Phase 0 |
| إصدارات Android والموديلات في اليمن؛ الباقات والعروض | العميل |
| كفاية فصل GPL؛ التشفير والتصدير؛ براءات codecs؛ ترخيص jed2k | المحامي |
| إعدادات ADM التفصيلية (torrent، retry، proxy، Editor) | S18 |
| حالة Yout v. RIAA بعد أبريل 2026 | متابعة قانونية |
