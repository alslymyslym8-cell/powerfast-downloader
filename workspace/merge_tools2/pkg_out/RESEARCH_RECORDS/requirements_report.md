# تقرير تتبع المتطلبات — وثيقة العميل «Beyond ADM»

تاريخ الوصول إلى كل المصادر: 2026-11-18. الملفات المرافقة: `requirements_trace.csv` (529 بنداً) و `requirements_additions.csv` (124 صفاً جديداً).

## 0. ما يجب معرفته أولاً

- قبل الإضافات: **405 COVERED، 108 PARTIAL، 16 GAP** من 529 بنداً. بعد الإضافات: **471 COVERED، 54 PARTIAL، 4 GAP**.
- أكبر ثغرة كانت القسم 11 (كشف نوع الملف من المحتوى): 24 بنداً من 29 لم تكن مغطاة فعلياً. بعدها مصادر البحث العلمي والبيانات (القسم 3)، ثم أنماط النقل والرفع القابل للاستئناف (القسمان 4 و 12)، ثم DeX والشاشات الخارجية (القسم 16).
- القسم 21 (جودة الأدلة) لا تغلقه صفوف جديدة: سجلاتنا تنقصها حقول يطلبها العميل (تاريخ الوصول، الإصدار لكل صف، نوع الدليل). بقي كما هو: 6 COVERED، 12 PARTIAL، 3 GAP.
- **تغيير نطاق من العميل:** «skip the security and payment». لذلك القسم 15 متتبَّع فقط (12 COVERED، 5 PARTIAL، 1 GAP) وثغراته مكتوب أمامها «Skipped at client's request»، ولم يُضف أي صف لـ SHA-512 أو التواقيع الرقمية أو reputation، ولا شيء عن الدفع في جدول التوزيع ولا في مقترحات الخطة.
- 102 صفاً حالته confirmed (قُرئ مصدره اليوم والرابط في notes)، 10 likely، 12 unverified (فرضيات بلا مصدر). بند المتطلبات لا يُحسب COVERED بعد الإضافة إذا كانت كل صفوفه unverified.
- لم يُستخدم أي WebSearch؛ كل الأدلة من WebFetch على مصادر أولية. صفحات لم تُقرأ: Unpaywall و Kaggle (تحتاج JavaScript)، IBM Aspera، وصفحات Tier 1/Tier 2 لجودة الشاشات الكبيرة، وأقسام Retry-After و Range في RFC 9110.
- ظهر أثناء العمل ملف `baseline_additions.csv` (صفوف X-) من فريق آخر؛ لم يدخل في التتبع لأنه خارج الملفات المحددة لنا.

## 1. طريقة العمل

1. تحليل الوثيقة إلى 529 بنداً: 478 bullet و 51 التزاماً نثرياً، بمعرّف `REQ-<section>.<n>` حسب ترتيب الظهور داخل القسم.
2. لكل بند: shortlist بـ regex في Python على 2,474 صفاً (baseline A/B/C و ADM و innovations) وعلى عناوين أقسام `build_plan.md`، ثم حكم بالمعنى.
3. COVERED فقط إذا وُجد صف أو قسم في الخطة يعالج البند فعلاً. وجود الكلمة في صف آخر لا يكفي.
4. عمود `what_is_missing` يذكر ما ينقص، ثم معرّفات الصفوف المضافة، ثم الحالة بعد الإضافة.

## 2. التغطية لكل قسم

| القسم | COVERED قبل | PARTIAL قبل | GAP قبل | COVERED بعد | PARTIAL بعد | GAP بعد |
|---|---|---|---|---|---|---|
| 1. CORE VISION | 6 | 5 | 1 | 6 | 6 | 0 |
| 2. UNIVERSAL DOWNLOAD SOURCE DISCOVERY | 19 | 7 | 1 | 25 | 2 | 0 |
| 3. UNIVERSAL WEBSITE & PLATFORM ACQUISITION | 12 | 9 | 1 | 20 | 2 | 0 |
| 4. PROTOCOLS & TRANSFER TECHNOLOGIES | 31 | 3 | 0 | 34 | 0 | 0 |
| 5. ADVANCED DOWNLOAD ENGINE | 25 | 3 | 0 | 27 | 1 | 0 |
| 6. AUTHENTICATION & SESSION MANAGEMENT | 15 | 4 | 0 | 19 | 0 | 0 |
| 7. UNIVERSAL MEDIA DOWNLOADING | 21 | 0 | 0 | 21 | 0 | 0 |
| 8. BROWSER INTEGRATION & DOWNLOAD INTERCEPTION | 19 | 1 | 0 | 19 | 1 | 0 |
| 9. DOWNLOAD QUEUE & TASK MANAGEMENT | 19 | 0 | 1 | 20 | 0 | 0 |
| 10. SMART DOWNLOAD MANAGEMENT | 17 | 3 | 0 | 20 | 0 | 0 |
| 11. FILE FORMAT & CONTENT DETECTION | 5 | 21 | 3 | 27 | 2 | 0 |
| 12. CLOUD & REMOTE DOWNLOAD MANAGEMENT | 17 | 1 | 1 | 19 | 0 | 0 |
| 13. TORRENT & P2P MANAGEMENT | 19 | 0 | 0 | 19 | 0 | 0 |
| 14. ADVANCED DOWNLOAD CONTROLS | 22 | 0 | 0 | 22 | 0 | 0 |
| 15. DOWNLOAD SECURITY & VERIFICATION | 12 | 5 | 1 | 12 | 5 | 1 |
| 16. ANDROID-SPECIFIC OPTIMIZATION | 24 | 2 | 2 | 28 | 0 | 0 |
| 17. DOWNLOAD USER EXPERIENCE | 27 | 1 | 0 | 27 | 1 | 0 |
| 18. PERFORMANCE & RELIABILITY | 16 | 0 | 0 | 16 | 0 | 0 |
| 19. EXTENSIBILITY & INTEGRATION | 14 | 2 | 0 | 14 | 2 | 0 |
| 20. COMPETITOR & TECHNOLOGY RESEARCH | 30 | 7 | 0 | 32 | 5 | 0 |
| 21. RESEARCH QUALITY | 6 | 12 | 3 | 6 | 12 | 3 |
| 22. OPEN-ENDED DISCOVERY — MANDATORY | 5 | 10 | 2 | 9 | 8 | 0 |
| 23. DISTRIBUTION, LICENSING & TECHNICAL COMPATIBILITY | 7 | 9 | 0 | 10 | 6 | 0 |
| 24. FINAL OBJECTIVE | 17 | 3 | 0 | 19 | 1 | 0 |
| **المجموع (529)** | **405** | **108** | **16** | **471** | **54** | **4** |

ما بقي PARTIAL أو GAP بعد الإضافات (58 بنداً) ينقسم إلى: القسم 21 (15 بنداً، يحتاج تغيير مخطط السجلات)، القسم 15 (6 بنود، متروكة بطلب العميل)، بنود تحتاج تعديل الخطة لا صفوفاً (شرائح المستخدمين في القسم 1، مسار الاكتشاف المستمر في القسم 22، إبقاء قرارات التوزيع مفتوحة في القسم 23)، وبنود صفوفها فرضيات فقط (المنصات التعليمية، المنتديات، كشف أزرار التنزيل، adaptive concurrency).

## 3. الصفوف المضافة

| الفئة | العدد | فئة جديدة؟ |
|---|---|---|
| NEW: Content detection and file identification | 22 | نعم |
| NEW: Research, education and open-data sources | 17 | نعم |
| C8 Platform integration and accessibility | 15 | لا |
| A1 Download engine | 14 | لا |
| A3 Network | 14 | لا |
| NEW: Transfer modes and resumable upload | 9 | نعم |
| B4 Site and content capture | 7 | لا |
| B1 Link capture and adding downloads | 7 | لا |
| A6 Queues and concurrency | 7 | لا |
| NEW: Enterprise and managed-device transfer | 6 | نعم |
| A2 Protocols and sources | 4 | لا |
| B6 Scheduling and automation | 1 | لا |
| C7 Statistics, logs and diagnostics | 1 | لا |

الطبقات: T2 لما وُجد في wget و curl و lftp، T3 للمصادر و cloud، T1 لما يخص خدمة النظام التي يستخدمها 1DM، و T4 لما لم يوجد في أي download manager ووُجد في معايير أو أدوات أخرى.

## 4. أهم 20 ثغرة وكيف أُغلقت

| # | الثغرة (البند) | الوضع قبل | الإغلاق | الصفوف |
|---|---|---|---|---|
| 1 | كشف النوع بالـ magic bytes والتواقيع (REQ-11.4، 11.5، 10.8) | فكرتان في innovations بلا طريقة | محرك قواعد على نموذج libmagic، ترتيب Tika (magic ثم الاسم ثم النوع المعلن)، وخوارزمية WHATWG على أول 1445 بايت | R-0082، R-0083، R-0086 |
| 2 | الخطوط، الأرشيفات، حاويات الوسائط (REQ-11.24، 11.18، 11.11) | لا شيء أو بالامتداد فقط | جداول تواقيع WHATWG وخوارزميات MP4 و WebM و MP3 | R-0088، R-0089، R-0090 |
| 3 | البيانات العلمية (REQ-11.26) | لا شيء | توقيع HDF5 ومواضعه، Parquet مع قراءة footer عن بعد؛ NetCDF بحالة likely | R-0091، R-0092، R-0093 |
| 4 | الحاويات (Office، EPUB، APK) وبنية الملف (REQ-11.8، 11.14) | لا شيء | كشف container-aware من Tika؛ فحص البنية بعد التنزيل فرضية | R-0084، R-0097، R-0096، R-0101 |
| 5 | تنزيلات POST والنماذج (REQ-2.13) | GAP | خيارات wget و curl للـ POST و method و body | R-0013 |
| 6 | سلاسل redirect (REQ-2.4) | متابعة فقط | حد أقصى (20 في wget، 50 في curl)، تسجيل القفزات، وعدم إرسال credentials إلى host آخر | R-0016، R-0015 |
| 7 | الروابط الموقَّعة S3 و GCS و Azure (REQ-2.7، 6.11، 6.10) | S3 بالاسم فقط | تمييز الباراميترات وقواعد الانتهاء: التنزيل الجاري يستمر بعد الانتهاء وإعادة الاتصال تفشل؛ الرابط لا يعيش أطول من credentials المؤقتة | R-0053، R-0054، R-0055، R-0056، R-0052 |
| 8 | exponential backoff (REQ-5.10) | دوال sleep من yt-dlp | خوارزمية curl (ثانية ثم مضاعفة حتى 10 دقائق، Retry-After، مجموعة الأخطاء المؤقتة)، jitter، و backoff في lftp و wget | R-0023، R-0041، R-0039، R-0009 |
| 9 | adaptive concurrency (REQ-5.21) | aria2 حسب bandwidth فقط | صف فرضية (متحكم يستجيب لـ 429 و 503) + حدود curl المتوازية. **بقي PARTIAL** حتى يُختبر | R-0042، R-0026 |
| 10 | اعتماد المهام على بعضها (REQ-9.10) | GAP | task graph وسياسة فشل؛ السابقة في WorkManager بحالة likely | R-0044، R-0045 |
| 11 | أنماط النقل الأربعة (REQ-12.19) | GAP | نمط النقل خاصية لكل مهمة، مبني على دلالات copy و sync و move و server-side في rclone | R-0057، R-0060 |
| 12 | cloud-to-cloud و server-side (REQ-12.12) | PARTIAL | server-side copy في rclone (نفس الـ remote فقط)، relay عبر الجهاز، و FXP في lftp | R-0058، R-0059، R-0038 |
| 13 | الرفع القابل للاستئناف (REQ-4.32) | التنزيل فقط | tus 1.0.0 وامتداداته، S3 multipart، جلسات Google resumable | R-0061، R-0062، R-0063، R-0064 |
| 14 | مستودعات البحث العلمي (REQ-3.4) | ابتكار واحد | arXiv API، Zenodo (حدود 60/دقيقة للضيف)، OAI-PMH، DOI content negotiation؛ Unpaywall بحالة likely | R-0065، R-0066، R-0067، R-0068، R-0069، R-0070 |
| 15 | datasets والأرشيفات ومستودعات البرامج (REQ-3.12، 3.5، 3.6) | PARTIAL / GAP | Hugging Face Hub، GitHub Releases API مع digest، PyPI JSON، Internet Archive metadata، OPDS؛ Kaggle unverified | R-0071، R-0074، R-0075، R-0076، R-0078، R-0073 |
| 16 | DownloadManager API (REQ-16.5) | التسليم فقط | ما تستطيعه الخدمة وما لا تستطيعه: HTTP/HTTPS فقط، لا pause ولا segments، قيود الوجهة في Android 10+، وأكواد الحالة | R-0104، R-0105، R-0106، R-0107، R-0109 |
| 17 | Samsung DeX والشاشات الخارجية (REQ-16.23، 16.26) | GAP | متطلبات Samsung (resizeable، عدم اشتراط touchscreen، مفاتيح keep-alive) وإرشادات connected displays | R-0111، R-0112، R-0113، R-0114 |
| 18 | لوحة المفاتيح والفأرة (REQ-16.27) | سطر واحد | اختصارات و focus navigation، right-click و hover والعجلة، drag and drop بين التطبيقات، ومستويات الجودة Tier 3 إلى 1 | R-0115، R-0116، R-0117، R-0118 |
| 19 | wget و curl و عملاء FTP (REQ-20.10، 20.11، 20.17) | ذكر عابر | فهرسة الدليلين: recursion و mirror و timestamping و HSTS و quota و parallel و auth و proxies و Alt-Svc؛ lftp كعميل FTP/SFTP (بقي PARTIAL: لم يُدرس FileZilla ولا WinSCP) | R-0001، R-0002، R-0008، R-0021، R-0030، R-0037 |
| 20 | تقنيات المؤسسات (REQ-22.11) | GAP | BITS كنموذج، managed configurations و keyed app states على Android؛ Aspera و Signiant و UDT unverified | R-0119، R-0120، R-0121، R-0124، R-0122، R-0123 |

ملاحظتان على الثغرات المعروفة التي طُلب فحصها:

- **OAuth 2.0 كان مغطى أصلاً:** الصف A-0423 يذكر Authorization Code + PKCE و device code و refresh tokens مع AppAuth-Android. أُضيفت ثلاثة صفوف تفصيلية من RFC 8252 و RFC 8628 (R-0048، R-0049، R-0050). الثغرة الفعلية كانت في Bearer tokens و API keys (R-0029، R-0051).
- **netrc و robots.txt و WARC و happy eyeballs** موجودة في الـ baseline (A-0288، B-0464، B-0477، A-0259) فلم تُكرَّر.

## 5. جدول القيود الخاصة بكل قناة توزيع

هذا الجدول منفصل عن الميزات كما طلب العميل (REQ-23.16). لا يستبعد أي ميزة؛ يحدد أين تُعطَّل في بناء كل قناة. الدفع خارج الجدول بطلب العميل.

| القناة | ما تمنعه أو تشترطه | الأثر علينا | المصدر |
|---|---|---|---|
| Direct APK (الموقع، GitHub Releases) | لا مراجعة متجر. تسجيل المطوّر في Google Developer Verification مذكور في الخطة (القسم 2.3) | كل الميزات ممكنة تقنياً؛ التحديث الذاتي مسؤوليتنا (الخطة 9.3) | **unverified اليوم** (من الخطة، لم يُقرأ مصدر) |
| Google Play | التطبيق لا يحدّث نفسه بغير آلية Play. لا يُنزَّل executable code (dex، JAR، .so) من خارج Play؛ يُستثنى الكود المفسَّر داخل VM مثل JavaScript في WebView بشرط ألا يؤدي إلى مخالفة | لا updater ذاتي ولا plugins ثنائية في بناء Play؛ الوصفات التصريحية و JavaScript المعزول فقط | https://support.google.com/googleplay/android-developer/answer/9888379 |
| Google Play | ممنوع استخدام خدمة أو API بطريقة تخالف شروطها | extractors لمواقع تمنع شروطُها التنزيل تُعطَّل في بناء Play. مثال YouTube غير موجود في النص المقروء | نفس الصفحة |
| Google Play | `MANAGE_EXTERNAL_STORAGE`: مديرو التنزيل ليسوا ضمن الاستخدامات المسموحة؛ استثناء مؤقت بنموذج تصريح فقط | الاعتماد على SAF و MediaStore (وهو اتجاه الخطة 3.8) | https://support.google.com/googleplay/android-developer/answer/10467955 |
| Google Play | التصريح عن كل foreground service type مع فيديو؛ dataSync للعمل الذي يبدؤه المستخدم فقط؛ Google توصي بـ user-initiated data transfer job لنقل الشبكة | UIDT هو المضيف الأول على Android 14+؛ التنزيلات المجدولة آلياً لا تُبرَّر بـ dataSync | https://support.google.com/googleplay/android-developer/answer/13392821 |
| F-Droid (المستودع الرئيسي) | FLOSS فقط. ممنوع مكتبات tracking أو إعلانات مملوكة، ومنها Google Play Services و Firebase و Crashlytics. البناء من المصدر بأدوات FLOSS، والثنائيات من مصادر موثوقة فقط | يتعارض مع نواة مغلقة إن اختار العميل ذلك في القرار D1؛ يحتاج flavor بلا Play Services | https://f-droid.org/docs/Inclusion_Policy/ |
| F-Droid | لا تنزيل executable binaries إضافية (add-ons أو تحديث ذاتي) إلا بموافقة opt-in صريحة تذكر تجاوز فحوص F-Droid | تحديث الـ extractors الثنائية و self-update يصبحان opt-in | نفس الصفحة |
| F-Droid | F-Droid لا يسجّل للحصول على API keys؛ مفاتيح الطرف الثالث تُضمَّن في المصدر والثنائي | OAuth client IDs لـ Drive و OneDrive و Dropbox تصبح علنية أو يدخلها المستخدم | نفس الصفحة |
| F-Droid | Anti-features تُعلَن ولا تمنع الإدراج: NonFreeNet، NonFreeAdd، NonFreeDep، Tracking، Ads، TetheredNet، KnownVuln، NonFreeAssets، NoSourceSince، DisabledAlgorithm. إخفاؤها سبب للرفض | موصلات خدمات مملوكة قد تحمل NonFreeNet | https://f-droid.org/docs/Anti-Features/ |
| F-Droid | application ID فريد؛ تطوير نشط 3 أشهر على الأقل | تخطيط زمني | https://f-droid.org/docs/Inclusion_Policy/ |
| Samsung Galaxy Store | 1.1.8 لا تحديث آلي؛ 3.2.2 و 1.2.8 لا تنزيل تطبيق آخر من داخل التطبيق (APK)؛ 3.2.7 تطبيق يتيح مشاركة أو تنزيل مادة لا يملكها صاحب التطبيق يحتاج إذن المالك مع دليل | البند 3.2.7 قد يمنع مدير تنزيلات عاماً أصلاً؛ يلزم سؤال Samsung قبل الاستثمار. تثبيت APK بعد التنزيل يُعطَّل | https://developer.samsung.com/galaxy-store/distribution-guide.html |
| Amazon Appstore | يذكر «illegal torrents, emulators, and downloaders» ضمن المحتوى المحظور، ويمنع تجاوز DRM؛ الـ metadata تُراجَع أيضاً | torrent و media extractors خطر رفض؛ صياغة الوصف مهمة | https://developer.amazon.com/docs/policy-center/understanding-content-policy.html |
| Huawei AppGallery، Xiaomi GetApps | — | — | **unverified** (لم يُقرأ مصدر) |
| Obtainium، مستودع F-Droid مستضاف ذاتياً، مرايا | — | مذكورة في الخطة 9.2 | **unverified** (من الخطة) |

## 6. اكتشافات القسم 22: ما لم نفكر فيه

### 6.1 بدليل قُرئ اليوم

| الاكتشاف | الدليل | الصفوف |
|---|---|---|
| ملفات تُقرأ جزئياً عن بعد قبل تنزيلها: Parquet يضع الـ metadata في آخر الملف، فطلبا Range صغيران يكشفان الأعمدة والحجم (الاستنتاج لنا) | Apache Parquet file-format | R-0092 |
| نقل chunk-deduplicated: `hf_xet` حلّ محل `hf_transfer` وينزّل النطاقات اللازمة فقط | Hugging Face Hub docs | R-0072 |
| اكتشاف صفحة HTML (خطأ أو login) محفوظة باسم ملف ثنائي من أول البايتات | WHATWG MIME Sniffing (التطبيق استنتاج لنا) | R-0087 |
| ميزانية طلبات لكل مصدر API: Zenodo يعلن `X-RateLimit-*` و 429، و arXiv يطلب 3 ثوانٍ بين الطلبات، و curl فيه `--rate` | Zenodo، arXiv، curl | R-0024، R-0066، R-0065 |
| إعدادات يفرضها مسؤول المؤسسة؛ مثال التوثيق نفسه مفتاح `downloadOnCellular` | Android managed configurations | R-0120، R-0121 |
| زر Stop في Task Manager يقتل العملية دون `onStopJob` ويمنع إعادة جدولة المهام الظاهرة للمستخدم | Android UIDT guide | R-0110 |
| التبديل بين الهاتف و DeX قد يقتل العملية ما لم توضع مفاتيح keep-alive | Samsung DeX | R-0112 |
| التنزيل الجاري على رابط S3 presigned يستمر بعد انتهاء الرابط، لذا قرب الانتهاء اتصال واحد طويل أفضل من إعادة اتصال | Amazon S3 user guide | R-0053 |
| أولويات مع pre-emption وتقاسم زمن داخل الفئة، ووضع idle-bandwidth | Windows BITS | R-0046، R-0043 |
| F-Droid لا يسجّل API keys: يؤثر على كل موصل cloud يعمل بـ OAuth | F-Droid Inclusion Policy | جدول القسم 5 |
| FXP: نقل بين خادمَي FTP دون مرور البيانات بالهاتف | lftp man page | R-0038 |

### 6.2 فرضيات بلا دليل (لم يُقرأ لها مصدر؛ للبحث لاحقاً)

- **Delta downloads:** تحديث ملف كبير بتنزيل الفروق فقط (على طريقة zsync أو rsync فوق HTTP). الـ baseline فيه rsync كبروتوكول فقط.
- **خرائط وبيانات جغرافية offline:** صيغ مثل PMTiles و MBTiles، وبعضها مصمم للقراءة بـ Range.
- **Academic torrents و web seeds للـ datasets:** ربط مصادر القسم 3 بمحرك torrent.
- **سجلات نماذج AI المحلية:** بعضها مبني على OCI registry (الصف A-0215 قد يكفي).
- **Credential Manager و passkeys** لتسجيل الدخول إلى المواقع داخل المتصفح المدمج (آلية وصول لا تخزين).
- **متطلب 16 KB page size** للمكتبات native (libtorrent، FFmpeg، Cronet) على إصدارات Android الحديثة.
- **Multipath (MPTCP أو QUIC multipath)** لاستخدام Wi-Fi وبيانات الهاتف معاً؛ الـ baseline فيه «تقسيم الطلبات على عدة interfaces» (A-0236) فقط.
- **WebTransport و MASQUE** كبروتوكولات ناشئة للنقل والـ proxy.
- **Work profile و Private Space:** أين تُحفظ الملفات وكيف تُفصل تنزيلات العمل عن الشخصية.
- **Photo Picker و per-app language و predictive back:** توافق منصة لم يُفحص.
- **Store-and-forward و sneakernet:** نقل الطابور والملفات عبر USB أو جهاز وسيط حيث الإنترنت متقطع (امتداد للصف A-0497).
- **صيغ متخصصة:** DICOM الطبية، CAD، GIS، حزم ألعاب و OBB.
- **Podcasting 2.0 namespace** (فصول، transcripts) فوق RSS.
- **عملاء FTP/SFTP لم يُدرسوا:** FileZilla، WinSCP، Cyberduck؛ ومديرو ملفات Android الذين ينقلون عبر الشبكة.
- **المنصات التعليمية والمنتديات وبوابات open data** (R-0079، R-0081، R-0080): صفوف unverified.

## 7. تقييم القسم 21: هل سجلات الأدلة تلبّي حقول العميل؟

الجواب المختصر: لا، ليس بعد. خمسة حقول من 13 موجودة فعلاً، سبعة ناقصة جزئياً، وواحد غائب تماماً.

| الحقل المطلوب | وضعنا | ما ينقص |
|---|---|---|
| Feature name | موجود (`feature_en`) | — |
| Description | موجود (`description_en` و `description_ar`) | — |
| Source URL | جزئي | الروابط في تقارير الفرق لا في الصفوف. لا ربط بين الصف ومصدره |
| Application or library name | موجود (`found_in`) | — |
| Version | جزئي | صفوف ADM تحمل 14.0.38. صفوف الـ baseline (1,801) بلا عمود إصدار؛ الإصدار يظهر أحياناً داخل الوصف |
| Platform | جزئي | يُستنتج من اسم الأداة. لا حقل |
| Access date | **غائب** | لا تاريخ وصول في أي صف قديم |
| Evidence type | جزئي | صفوف ADM فقط تذكر نوع الدليل (شاشة، manifest، code) |
| Verification status | موجود (`status`) | — |
| Confidence | جزئي | `status` يقوم مقامه. لا قيمة مستقلة |
| Limitations | جزئي | داخل `notes` لقلة من الصفوف |
| Technical notes | موجود (`notes` و `android_feasibility`) | — |
| Licensing implications | جزئي | في الخطة لكل dependency، لا لكل ميزة |

الفئات الست التي يطلب العميل التمييز بينها:

| الفئة | وضعنا |
|---|---|
| Verified functionality | غير مفصولة. `confirmed` عندنا تعني «مؤكد من وثيقة أو من قراءة APK». **لم نختبر أي تطبيق بأنفسنا** |
| Documented but untested | هذا هو معنى أغلب صفوف `confirmed` فعلياً، لكنه غير مسمّى |
| Theoretical capability | لا فئة. الابتكارات تحمل نص feasibility فقط |
| Experimental functionality | لا فئة |
| Unsupported functionality | جزئي: `android_feasibility=blocked` فقط |
| Unknown functionality | جزئي: `unverified` لا تميّز المجهول عن غير المتحقق منه |

ما يلزم للتلبية الكاملة (مقترح):

1. جدول أدلة مستقل `evidence.csv` بمفتاح `feature_id`: `source_url, tool, version, platform, access_date, evidence_type, verification_class, confidence, limitations, licence_note`. صف الميزة قد يملك أكثر من دليل.
2. `verification_class` بست قيم العميل حرفياً، و `evidence_type` بقيم محددة: official-doc، source-code، apk-static، release-notes، issue-tracker، store-listing، hands-on-test.
3. ترحيل رجعي: استخراج الروابط من تقارير الفرق الثمانية وربطها بالصفوف. تاريخ الوصول للصفوف القديمة يُكتب كتاريخ التقرير مع وسم «تاريخ تقريبي» ولا يُخترع.
4. إعادة تصنيف `confirmed` الحالية إلى documented-untested ما لم يوجد اختبار فعلي.
5. الصفوف الـ 124 الجديدة تحمل الرابط وتاريخ 2026-11-18 والإصدار حيث ذكرته الصفحة (curl 8.23.1، lftp 4.8.1، file 5.46، Tika 3.2.3، tus 1.0.0)، لكنها أيضاً documented-untested، وبعض أوصافها ملخَّص بنموذج صغير عن الصفحة ويحتاج مراجعة بشرية قبل اعتماده مرجعاً.

## 8. مقترحات تعديل خطة البناء

كلها مقترحات للعميل والفريق. لا شيء منها عن الأمن أو الدفع.

### 8.1 موديولات جديدة أو موسَّعة

| الموديول | المحتوى | الصفوف |
|---|---|---|
| `content-detect` (جديد) | كشف النوع على أول البايتات لكل تنزيل: جداول WHATWG ثم قواعد على نموذج libmagic ثم فحص الحاويات. يغذي التسمية والتصنيف والقواعد. قاعدة هندسية: الامتداد وحده لا يحسم النوع | R-0082 إلى R-0102 |
| `sources-open` (جديد، ضمن طبقة الوصفات التصريحية في 3.12) | موصلات API: arXiv، Zenodo، OAI-PMH، DOI، Hugging Face، GitHub Releases، PyPI، Internet Archive، OPDS، مع ميزانية طلبات لكل مصدر | R-0065 إلى R-0078 |
| `transfer-modes` (توسيع نموذج البيانات 3.5) | حقل `mode` لكل مهمة (direct، remote، sync، server-side) ومحرك رفع قابل للاستئناف | R-0057 إلى R-0064 |
| `queue` (توسيع) | task graph للاعتمادات، فئات أولوية مع pre-emption، حد لمعدل بدء الطلبات | R-0044، R-0045، R-0046، R-0024 |
| `engine` (توسيع 3.9) | جدول سياسة retry (الأخطاء المؤقتة، backoff مع jitter، Retry-After)، مسجّل سلسلة redirect، وعي بالروابط الموقَّعة، إعادة تنزيل شرطية بـ ETag، POST | R-0023، R-0041، R-0016، R-0053، R-0028، R-0013 |
| `auth-adapters` (واجهة داخل plugin-host) | محوّلات مصادقة منفصلة عن plugins المواقع: OAuth عبر المتصفح الخارجي، device grant، Bearer، API key (آليات التنزيل فقط) | R-0048، R-0050، R-0029، R-0051 |
| `ui-large-screen` (مسار واجهة) | DeX، connected displays، لوحة مفاتيح وفأرة، drag and drop، مع Tier 3 شرط قبول و Tier 2 هدفاً | R-0111 إلى R-0118 |
| `managed-config` (صغير) | مفاتيح managed configurations لسياسات التنزيل | R-0120، R-0121 |

### 8.2 المراحل

- **Phase 1:** كشف النوع على أول البايتات واكتشاف صفحة HTML بدل الملف، جدول سياسة retry، حد وسجل redirect، تمييز الروابط الموقَّعة، وحدود تسليم DownloadManager. Tier 3 للشاشات الكبيرة شرط قبول.
- **Phase 2:** لوحة المفاتيح والفأرة و DeX (Tier 2)، تنزيلات POST من المتصفح المدمج، اعتمادات المهام.
- **Phase 3:** تكافؤ wget و curl و lftp: mirror و timestamping و quota و FTP mirror، وفحص الحاويات.
- **Phase 4:** `sources-open`، أنماط النقل، الرفع القابل للاستئناف، cloud-to-cloud.
- **Phase 5:** القراءة الجزئية عن بعد (Parquet)، adaptive concurrency إن نجح الـ spike، managed configurations.
- **مسار مستمر جديد في 5.8:** جولة اكتشاف دورية بسؤال القسم 22، مخرجها صفوف بفئات جديدة عند الحاجة.

### 8.3 Spikes جديدة

1. `content-detect`: libmagic عبر NDK مقابل جداول Kotlin (الحجم، الترخيص، الدقة على عينة ملفات).
2. UIDT: أسباب الإيقاف وزر Stop على أجهزة OEM مختلفة.
3. DeX والشاشة الخارجية: بقاء التنزيل عند التبديل وفصل الشاشة.
4. adaptive concurrency أمام خادم يحقن 429 و 503.
5. الاستئناف قرب انتهاء رابط presigned، مع قيد If-Range الموقَّع.
6. OAuth عبر Custom Tabs لكل مزوّد، وأثر قاعدة F-Droid في API keys.
7. شكل دمج rclone (binary أم إعادة تنفيذ) وحجمه.

### 8.4 تعديلات على أقسام قائمة

- **1.2:** إضافة شرائح العميل الناقصة: طلاب وباحثون، مطورون، صانعو محتوى، محترفو الملفات الكبيرة، ومستخدم Android بلا حاسوب.
- **2 و 9.2:** إبقاء قرارات الترخيص والقنوات مفتوحة كما يطلب العميل، واعتماد جدول القسم 5 مرجعاً لـ build flavors بدل ترتيب ثابت للقنوات.
- **4:** إضافة حقول لكل dependency: commercial use، modification، حالة الصيانة عند المصدر.
- **12 (جاهزية البرمجة):** اشتراط مخطط الأدلة في القسم 7 قبل اعتماد أي صف جديد.
- **7.2:** إضافة جهاز Samsung يدعم DeX وشاشة خارجية ولوحة مفاتيح وفأرة إلى مصفوفة الأجهزة.
