# مدرسة الصلاح — المرحلة الأولى (Android/Kotlin)

## البناء في Android Studio أو KlencodIDE
1. فك ضغط المشروع وافتح مجلد `alsalah_android` كمشروع Gradle.
2. اختر JDK 17، اسمح بمزامنة Gradle، وثبّت Android SDK Platform 35 وBuild Tools المناسبة.
3. أنشئ مشروع Firebase من console.firebase.google.com وأضف تطبيق Android بالمعرّف `com.alsalah.school`.
4. نزّل `google-services.json` وضعه في `app/google-services.json` (مجاور لـ `app/build.gradle.kts`، وليس داخل `src`). لا تضف هذا الملف إلى مستودع عام.
5. فعّل Email/Password في Firebase Authentication وأنشئ أول مدير يدويًا من Firebase Console، ثم عيّن له custom claim `{ "role": "admin" }` من أداة خادم موثوقة/سكريبت Admin SDK آمن. لا يمكن تعيين دور مدير من التطبيق.
6. أنشئ Firestore database، ثم انشر القواعد: `firebase deploy --only firestore:rules` من مجلد المشروع بعد تثبيت Firebase CLI وتسجيل الدخول.
7. من `functions/`: `npm install`، ثم انشر الوظيفة بحساب مشروع موثوق: `firebase deploy --only functions:createSchoolAccount`.
8. البناء: `./gradlew assembleDebug`. ملف APK: `app/build/outputs/apk/debug/app-debug.apk`. انقله للهاتف وثبته بعد السماح بالتثبيت من المصدر المناسب.

## ملاحظات مهمة
- المشروع لا يتضمن `google-services.json` لأنه خاص بمشروعك، ولا يتضمن مفاتيح أو بيانات دخول. لا يمكن بناء اتصال Firebase فعلي من دون وضع ملفك الصحيح.
- ملفات Gradle Wrapper النصية موجودة؛ إذا لم يوفر IDE ملفات wrapper التنفيذية، أنشئها عبر `gradle wrapper --gradle-version 8.9` أو افتح المشروع في Android Studio لتوليدها. بعض بيئات IDE على الهاتف لا تدعم Gradle/AGP بالكامل؛ البناء الموثوق يتطلب Android SDK وJDK 17 واتصال تنزيل الاعتماديات.
- التطبيق يستخدم بريدًا وكلمة مرور كبداية. تحويل رقم الطالب إلى Firebase Auth يجب أن يتم بربط خادمي موثوق، وليس بكلمة مرور ثابتة داخل Firestore.
- إنشاء الطالب في الشاشة الإدارية يكتب وثيقة فقط. إنشاء حساب Auth وربط ولي الأمر يجب أن يتم عبر Cloud Function بعد استكمال تدفق الإنشاء. لا تدخل معلومات حقيقية قبل ضبط ذلك.
- قفل البصمة المعروض في هذه النسخة تجريبي ولا يفتح جلسة Firebase بمفرده. فعّل تخزين تفضيل آمن وتحققًا بيومتريًا بعد تسجيل الدخول الأول قبل استخدامه إنتاجيًا؛ البصمة لا تستبدل المصادقة.
- PIN المحلي غير مفعّل بالكامل في واجهة هذه المرحلة، ولا تحفظ PIN كنص صريح. يجب استكماله بمخزن Keystore مشفر، ومحدد محاولات، وإتاحة الرجوع لمصادقة Firebase.
- قواعد Firestore تحتاج مراجعة واختبارات Emulator قبل النشر، خصوصًا استعلامات المعلمين والرسائل. البيانات المنشورة لا تُعتبر محمية بمجرد إخفاء عناصر الواجهة.
- Cairo: أضف ملف خط مرخصًا `Cairo-Regular.ttf` داخل `app/src/main/res/font/` مع تعريف `FontFamily` في Compose إن رغبت بخط Cairo مضمّن. يعتمد المشروع الآن على خط النظام لتفادي تضمين خط غير مرفق.
- FCM: فعّل Cloud Messaging في Firebase، وثبّت `google-services.json`. إعداد APNs مطلوب لاحقًا لـ iOS (خارج نطاق تطبيق Android هذا).
