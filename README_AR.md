# ZOOM Web Monitor Android — v1.0.0

مشروع Android Studio لتطبيق مراقبة صفحات ويب من الهاتف.

## الوظائف
- إضافة وتعديل وحذف الروابط من الواجهة.
- فحص الروابط دورياً، بحد أدنى 15 ثانية.
- مقارنة النص المستخرج من HTML وإظهار إشعار عند تغيره بعد أول فحص تأسيسي.
- مراقبة بالخلفية عبر Foreground Service مع إشعار ثابت.
- إرسال بريد اختياري عبر EmailJS مع المتغيرات `page_url`, `change_time`, `message`, `to_email`.

## البناء إلى APK
1. فك ضغط المشروع على الكمبيوتر.
2. افتح مجلد `ZOOM_WebMonitor_Android` في Android Studio حديث.
3. انتظر Gradle Sync، ثم Build > Build APK(s).
4. APK التجريبي يظهر عادةً في `app/build/outputs/apk/debug/app-debug.apk`.
5. انقل APK إلى الهاتف وثبته، واسمح بالإشعارات.
6. من إعدادات أندرويد، استثنِ التطبيق من تحسين البطارية إذا أردت أفضل استمرارية بالخلفية.

## حدود النسخة الأولية
- هذا مشروع مصدر Android Studio وليس APK مبنياً؛ لم يتم بناء أو اختباره على جهاز فعلي في هذه البيئة.
- الفحص يعتمد على HTML الذي يعيده الموقع مباشرة. صفحات JavaScript الديناميكية قد تتطلب WebView/محرك عرض في إصدار لاحق.
- بعض المواقع قد تمنع الطلبات الآلية أو تتطلب headers إضافية.
- لا يوجد تسجيل دخول أو تخزين كلمات مرور.
- EmailJS اختياري؛ اضبط Service ID وTemplate ID وPublic Key وقالب EmailJS بما يطابق المتغيرات المذكورة.
- أندرويد/الشركة المصنعة قد توقف الخلفية بسبب البطارية؛ الخدمة الأمامية تقلل هذا الاحتمال لكنها لا تضمن التشغيل الدائم على كل جهاز.

## بناء APK من الهاتف عبر GitHub Actions (بدون Android Studio)
1. نزّل ZIP المشروع وافتحه/فك ضغطه في تطبيق إدارة الملفات إن أمكن.
2. من المتصفح افتح https://github.com وسجّل الدخول.
3. اضغط + ثم **New repository**، سمّه `ZOOM-WebMonitor-Android` واجعله Private ثم Create repository.
4. داخل المستودع اضغط **Add file > Upload files**. ارفع محتويات مجلد `ZOOM_WebMonitor_Android` المفكوكة، وليس ملف ZIP نفسه. تأكد أن `app` و`build.gradle` و`settings.gradle` و`.github/workflows/android-apk.yml` في جذر المستودع.
5. اضغط **Commit changes** وانتظر حتى تظهر تبويبة **Actions**.
6. افتح workflow باسم **Build ZOOM Web Monitor APK**، ثم افتح آخر تشغيل. انتظر حتى يصبح أخضر (Success).
7. في صفحة التشغيل، انزل إلى **Artifacts** واضغط `ZOOM-WebMonitor-debug-APK` لتنزيل ZIP صغير يحتوي على `app-debug.apk`.
8. فك ضغط ملف Artifact، ثم افتح `app-debug.apk` على الهاتف. إذا طلب أندرويد السماح بالتثبيت من هذا المصدر، فعّل السماح للمتصفح أو مدير الملفات ثم أكمل التثبيت.

إذا لم يظهر Actions أو فشل البناء، افتح صفحة تشغيل Workflow وصوّر رسالة الخطأ؛ لا تعتبر APK جاهزاً إلا بعد نجاح البناء وظهور Artifact.
