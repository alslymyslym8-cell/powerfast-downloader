# PowerFast Downloader — R0 Foundations

Package `com.powerfast.downloader` (permanent, D-094). Phase 11 is approved for **R0 only** (D-095): this repository holds engineering foundations and measurement tools, **no product features**.

[العربية](#العربية) · [English](#english)

---

## العربية

### ما هي مرحلة R0؟
R0 هي مرحلة «الأساس» قبل أي ميزة للمستخدم. تحتوي هذه المستودع على:

| الوحدة | المحتوى |
|---|---|
| `:core` | نواة Kotlin/JVM نقية (ADR-001): هيكل محرك التنزيل المقسّم فوق OkHttp 5 (ADR-002/003)، وسجل التقدّم بترتيب «كتابة ← fdatasync ← سجل» (ADR-004)، ومسار SOCKS5 خاص بنا يرفض بدلاً من الاتصال المباشر (ADR-019)، واختبارات JUnit ومنها اختبارات OkHttp من OT-1 إلى OT-6، وخادم محلي لحقن الأعطال. |
| `:app` | هيكل تطبيق PowerFast Downloader فقط (Compose، العربية أولاً مع اتجاه من اليمين إلى اليسار، minSdk 26، targetSdk 36). لا ميزات. |
| `:spikes` | تطبيق قياس منفصل `com.powerfast.downloader.spikes`، فيه شاشة لكل اختبار جهاز: S1، S2 (جزء الجهاز)، S6، S7، S8، S15، S16 (جزء الجهاز)، S19. كل شاشة تعرض معيار النجاح وتكتب ملف نتائج JSON و CSV يمكنك مشاركته. |

الأجهزة المعتمدة: Galaxy Tab S7+ و Galaxy S23 Ultra و Galaxy S24 Ultra (D-096). أجهزة شاومي وأوبو وهواوي وغيرها خارج النطاق بقرارك D-097، وتُسجَّل «لم تُفحص».

### كيف يُبنى المشروع؟
لا يمكن البناء في بيئة العمل هذه (لا وصول إلى Maven و Google Maven). البناء يتم في GitHub Actions على مستودع خاص تنشئه أنت:
1. أنشئ مستودعاً **خاصاً** على GitHub وارفع إليه محتوى هذا المجلد.
2. كل `push` يشغّل `CI`: فحص بنية الوحدات، ثم `./gradlew :core:test :app:assembleDebug :spikes:assembleDebug`، ثم يرفع الملفات:
   - `debug-apks`: ‏`powerfast-app-debug.apk` و `powerfast-spikes-debug.apk` و `powerfast-spikes-update-debug.apk` (لاختبار S15).
   - `core-test-reports`: تقارير الاختبارات (ومنها OT-1…OT-6).
   - `dependency-lists` و `licence-reports`: قائمة المكتبات وفحص التراخيص (NFR-COMP-08).
3. للتحميل: صفحة المستودع ← Actions ← آخر تشغيل ناجح ← قسم Artifacts.

### تثبيت تطبيق القياس على أجهزة سامسونج وإرجاع النتائج
1. من الهاتف أو الحاسوب نزّل `debug-apks` من آخر تشغيل ناجح، وفك الضغط، وانقل `powerfast-spikes-debug.apk` إلى الهاتف.
2. في سامسونج (One UI 6 وما بعده): إذا ظهر حظر «Auto Blocker» فأوقفه مؤقتاً: الإعدادات ← الأمان والخصوصية ← Auto Blocker. أعد تشغيله بعد التثبيت.
3. افتح الملف من «ملفاتي» واسمح لـ«ملفاتي» بتثبيت التطبيقات المجهولة. إذا حذّر Play Protect فاختر «مزيد من التفاصيل ← التثبيت على أي حال». هذا البناء خرج من مستودعك ومن CI الخاص بك.
4. افتح «PowerFast Spikes»، واسمح بالإشعارات. في الشاشة الأولى ضع **رابط اختبار https** لملف كبير يدعم Range (يفضّل خادماً يتحكم فيه الفريق) — مطلوب لـ S6 و S7 و S16.
5. نفّذ كل اختبار من شاشته باتباع «الخطوات» المكتوبة فيه. كل شاشة تعرض «معيار النجاح».
6. لإرجاع النتائج: زر «مشاركة» في أسفل الشاشة (بريد أو واتساب أو Drive)، أو «نسخ إلى التنزيلات» فتجدها في `Download/PowerFastSpikes`. أرسل الملفات مع اسم الجهاز.
7. لا تثبّت `powerfast-spikes-update-debug.apk` مباشرة؛ يُستخدم فقط من داخل شاشة S15. يجب أن يكون من **نفس تشغيل CI** الذي جاء منه تطبيق القياس المثبَّت.

### حفظ مفاتيح التوقيع (شرط خروج R0 رقم 4 / S13)
لا يحتوي المستودع أي مفتاح ولا ينشئ أي مفتاح. تُنشأ المفاتيح **مرة واحدة** عندك:
1. على حاسوب موثوق مثبّت عليه JDK 17:
   `keytool -genkeypair -v -keystore powerfast-release.jks -alias powerfast -keyalg RSA -keysize 4096 -validity 36500`
   ثم مفتاح ثانٍ مستقل لحزمة Extractor Pack لاحقاً بنفس الطريقة (`powerfast-extractor.jks`).
2. اكتب كلمات المرور في مدير كلمات مرور، **منفصلة** عن ملف المفتاح.
3. احفظ نسختين في مكانين مختلفين: (أ) ذاكرة USB مشفّرة تُحفظ دون اتصال، (ب) تخزين سحابي مشفّر أو خزنة كلمات المرور. سجّل التاريخ والمكانين وبصمة SHA-256 للشهادة (`keytool -list -v -keystore powerfast-release.jks`) في سجل الحفظ.
4. حوّل الملف إلى base64 (لينكس: `base64 -w0 powerfast-release.jks`؛ ويندوز PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("powerfast-release.jks"))`) وضعه مع كلمات المرور في: إعدادات المستودع ← Secrets and variables ← Actions بالأسماء `KEYSTORE_BASE64` و `KEYSTORE_PASSWORD` و `KEY_ALIAS` و `KEY_PASSWORD`.
5. **اختبار الاسترجاع مرة واحدة:** على جهاز نظيف استرجع المفتاح من النسخة (ب) فقط، وشغّل `keytool -list -v` وقارن البصمة، ثم شغّل سير العمل `Release (signed APK)` يدوياً وتأكد أن البصمة التي يطبعها تطابق السجل. سجّل النتيجة.
6. لا تسجيل مطوّر ولا محاولة تسجيل (D-077).

---

## English

### What R0 is
R0 is the foundations release that precedes any user-facing feature (Development_Roadmap §4.1). This repository contains:

| Module | Contents |
|---|---|
| `:core` | Pure Kotlin/JVM (ADR-001). Segmented HTTP engine skeleton on OkHttp 5 (ADR-002/003): streaming probe, block-aligned planner, dynamic split, If-Range on every ranged request, minimum-speed watchdog, cancellation by closing calls (never by interrupt). Progress journal (ADR-004) with the write → fdatasync → journal order and a torn-write-safe two-slot file journal. Own SOCKS5 socket factory with remote name resolution, fail closed (ADR-019). JUnit 5 tests incl. OkHttp OT-1…OT-6, a kill -9 resume test and a fault-injection server fixture. |
| `:app` | PowerFast Downloader shell only: Compose, Arabic-first resources (`values/` = Arabic, `values-en/` = English), RTL, per-app language config, minSdk 26, targetSdk 36. |
| `:spikes` | Separate measurement app `com.powerfast.downloader.spikes` with one screen per R0 device spike (S1, S2 device part, S6, S7, S8, S15, S16 device part, S19). Each screen shows its pass criterion from `SPIKES/DEVICE_SPIKE_REQUESTS.md` and writes JSON + CSV results that can be shared. Measurement only; nothing circumvention-related. |

Device set: the spikes app runs on any Android 8+ phone from any manufacturer (D-099). The sponsor's own devices are Galaxy Tab S7+, Galaxy S23 Ultra and Galaxy S24 Ultra (D-096); results from any other phone are welcome and are recorded per model and Android/skin version.

### How CI builds
Nothing can be built in the authoring workspace (Maven Central, Google Maven and the Gradle distribution server are blocked there). Builds run in GitHub Actions on the sponsor's private repository:

- `.github/workflows/ci.yml` (every push / PR / manual): JDK 17 (Temurin), Android SDK, Gradle wrapper 8.14.3 with wrapper validation, then
  1. `./gradlew checkModuleGraph` — `:core` stays pure JVM (ADR-001);
  2. `./gradlew :core:test :app:assembleDebug :spikes:assembleDebug`;
  3. a second `:spikes:assembleDebug -PspikesVersionCode=2` → the S15 update APK, signed by the same debug key in the same job;
  4. dependency lists of `:core`, `:app`, `:spikes`;
  5. uploads `debug-apks`, `core-test-reports`, `dependency-lists`;
  6. 16 KB page-alignment check of every APK (`zipalign -c -P 16`).
  A separate `licence` job runs the jk1 licence report and `checkLicense` against `config/licence/allowed-licenses.json` (NFR-COMP-08) and uploads `licence-reports`.
- `.github/workflows/release.yml` (manual): decodes the keystore from secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`, builds `:app:assembleRelease`, verifies it with `apksigner` (prints the certificate digest), uploads the signed APK and deletes the keystore from the runner.

Local build (on a machine with internet and the Android SDK): `./gradlew :core:test :app:assembleDebug :spikes:assembleDebug`. Manual fault server: `./gradlew :core:runFaultServer --args="port=18080 drop=0.01"`.

Library versions in `gradle/libs.versions.toml` are the newest the engineer knew and are **to be verified by the first CI run**.

### Installing the spikes APK on any Android phone and returning results
1. Download the `debug-apks` artifact of the latest green run (repository → Actions → run → Artifacts), unzip, copy `powerfast-spikes-debug.apk` to the device.
2. One UI 6+: if **Auto Blocker** blocks the install, turn it off temporarily (Settings → Security and privacy → Auto Blocker) and back on afterwards.
3. Open the APK from *My Files*, allow *My Files* to install unknown apps; if Play Protect warns, choose *More details → Install anyway* (the build came from your own repository's CI).
4. Open *PowerFast Spikes*, allow notifications, and set an **https test URL** on the first screen (a large file on a Range-capable server, ideally one the team controls). S6, S7 and S16 need it.
5. Run each spike by following the steps on its screen; each screen shows its pass criterion.
6. Return results with **Share** (e-mail, WhatsApp, Drive) or **Copy to Downloads** (`Download/PowerFastSpikes`), naming the device.
7. `powerfast-spikes-update-debug.apk` is only for the S15 screen and must come from the **same CI run** as the installed spikes APK (same debug key).

### Key custody (R0 exit 4 / S13)
The repository contains no key and creates none. Keys are generated **once** by the sponsor:
1. On a trusted computer with JDK 17: `keytool -genkeypair -v -keystore powerfast-release.jks -alias powerfast -keyalg RSA -keysize 4096 -validity 36500`; a second, separate key for the Extractor Pack the same way (`powerfast-extractor.jks`).
2. Store the passwords in a password manager, **separately** from the keystore file.
3. Back up in **two places**: (a) an encrypted USB drive kept offline, (b) encrypted cloud storage or the password manager's vault. Record date, both locations and the certificate SHA-256 fingerprint (`keytool -list -v -keystore powerfast-release.jks`) in the custody log.
4. Base64-encode the keystore (Linux `base64 -w0 powerfast-release.jks`; Windows PowerShell `[Convert]::ToBase64String([IO.File]::ReadAllBytes("powerfast-release.jks"))`) and add the four repository secrets (Settings → Secrets and variables → Actions).
5. **Recovery test, once:** on a clean machine restore the keystore from backup (b) only, check the fingerprint with `keytool -list -v`, run *Release (signed APK)* and confirm the digest printed by `apksigner` matches the log. Record the result.
6. No developer registration and no registration attempt (D-077).

See `docs/R0_PLAN.md` for the mapping of every R0 exit condition to files, workflows and spikes.

---

## Device tests on emulators (emulator evidence, class D) / اختبارات الأجهزة على المحاكيات

**ملخص عربي:** بقرار D-103 لن يجري الراعي اختبارات على أجهزته؛ تُشغَّل اختبارات الأجهزة آلياً على محاكيات Android في GitHub Actions. كل نتيجة موسومة: «emulator, class D — ليست جهازاً حقيقياً؛ انقطاع الطاقة = قتل عملية المحاكي على الخادم، وقد تحتفظ ذاكرة الخادم المؤقتة بكتابات لم يثبّتها النظام الضيف». تُحفظ النتائج في الفرع `device-results` تحت `results/<run-id>/<api>/`.

> **Every result is labelled:** `emulator, class D — not a real device; power cut = host kill of the emulator process, host page cache may retain writes the guest did not flush`.

**Start:** Actions → *Device tests (emulator)* → *Run workflow*, or
`gh workflow run device-tests.yml --ref powercut-emulator -f api_levels=30,34,35 -f cycles=50 -f kills=300 -f spikes=S1,S19,S2A,S2B,S8,S6,S7,S9,S16,S15,S17`.
**Read the results:** `git fetch origin device-results && git checkout origin/device-results -- results/<run-id>` (each run has `RUN.md`; each API level has `SUMMARY.md`, `verdicts.json`, per-cycle CSVs, `driver.log`, `events.jsonl` and the app's own JSON/CSV under `device/automation/results/`).

**How it works.** `device-tests.yml` (manual) builds the spikes debug APK and the S15 update APK once, then runs one job per API level in parallel on `ubuntu-latest` with KVM (udev rule), a `google_apis` x86_64 system image from `sdkmanager`, and a cold-booted headless emulator (`-no-snapshot -no-window -no-audio -no-boot-anim -gpu swiftshader_indirect`, 12 GB data partition, 5 GB SD image from `mksdcard`). `tools/device-tests/run_device_tests.py` drives the debug-only `AutomationActivity` (`spikes/src/debug/`, never in release builds) with `adb shell am start … --es spike S2 --es mode B …`; the app writes a status file and its results under `files/automation/`, which the driver reads with `run-as`. A final job commits the small text files (and S9 screenshots) to `device-results` with `GITHUB_TOKEN`. The driver keeps each job under 5 h (budget 258 min; later spikes are skipped and recorded as such if time runs out).

**Real app smoke suite (`APP`, D-108 C3).** The same workflow builds `:app` debug and runs `tools/device-tests/app_smoke.py` on every API level: launch (no crash), notification permission, add a download from the host server through the Add sheet (`ACTION_VIEW`), completion with SHA-256 of the file in `Download/PowerFast`, pause/resume, `kill -9` mid-download then relaunch, reboot mid-download without opening the app, language ar/en, Settings, Browser activity, a magnet link, and an HLS playlist (ffmpeg-made fixtures) through the quality sheet. Per step: PASS/FAIL/N/A, a screenshot and, on failure, a logcat excerpt (`app/APP_SMOKE.md`, `app_smoke_steps.csv`). The debug-only `SmokeHook` receiver (`app/src/debug/`) is used to read the download list; if a UI tap cannot be delivered the step is recorded as FAIL and the hook only keeps the later steps running. Debug builds also allow cleartext HTTP to `10.0.2.2` (the CI host) — release builds are unchanged.

**S16 on the host.** Public speed-test hosts rate-limit CI addresses (HTTP 429), so the connection-count proof runs against nginx on the CI host (`https://10.0.2.2:18443`, TLS + HTTP/2, ranges). The build job creates a throw-away CA per run and puts its certificate into the spikes debug APK (trusted for `10.0.2.2` only; the committed `pf_test_ca.pem` is a placeholder whose key was discarded). Proof = TCP SYNs in the emulator's packet capture + nginx's access log (connection ids); the public URLs are tried once more as information only.

| Spike | Automated as | Cannot be answered on an emulator |
|---|---|---|
| S1 | direct, FUSE, MediaStore, 2 GiB × 8/16/32 writers; SAF folder granted through the system picker driven by `adb input` (if that fails: "needs a person") | real UFS/eMMC and OEM storage stacks; SD/OTG exFAT |
| S19 | emulator SD image made a public volume (`sm partition … public`), allocate/fallocate/sparse/far write/> 4 GiB | real SD/OTG media; exFAT |
| S2 A | ≥ 300 SIGKILLs of `:s2worker` **per checkpoint trigger** (time-only 2 s, and 2 s-or-16 MiB), SHA-256 of every file | flash fsync latency on real devices |
| S2 B | ≥ 50 cycles: start → random wait 3–40 s → `kill -9` of the emulator's qemu process → cold boot → relaunch → auto-resume; final uncut completion; SHA-256 | **real power loss**: the host page cache keeps qemu's writes, so data the guest never flushed may survive; no torn flash pages/FTL effects |
| S6 | UIDT job (API 34+) to a throttled host server via `10.0.2.2`, screen off (`input keyevent 26`), `dumpsys deviceidle force-idle`, network off/on, reboot without opening the app | OEM job throttling |
| S7 | dataSync FGS in forced Doze; API 35: limit shortened with `device_config put activity_manager data_sync_fgs_timeout_duration`, 20 timeouts | OEM Doze/battery savers; sliding vs fixed 6 h window |
| S8 | swipe from Recents (`input` gesture, fallback `am stack remove`), `am force-stop`, `am kill`; rebuild time on reopen | OEM "swipe = force stop" behaviour (AOSP Recents only) |
| S9 | screenshots of the Arabic list screen at font scale 1.0/1.5/2.0 for visual review | OEM fonts; the 30-screen sample set and candidate font are not in R0 |
| S15 | update APK pushed into the app, PackageInstaller session; installer dialog accepted with `adb input` if it appears (recorded) | Play/OEM installer policy, developer-verification flow |
| S16 | Part 1 against `fsn1-speed.hetzner.com/1GB.bin` (fallbacks OVH, Cloudflare) with the emulator's `-tcpdump`; TLS flows counted from the capture (SNI); Part 2 in-app SOCKS5 | real Wi-Fi/cellular paths |
| S17 | not run (N/A): needs an API 37 image and browser/torrent/FFmpeg, absent in R0 | — |
