# منصة النصر لحفظ الحديث الشريف — Android

مشروع Android Studio كامل بـ Kotlin + Jetpack Compose.

## التشغيل
1. افتح Android Studio.
2. اختر **Open** وحدد مجلد `AlNasr_Hadith_Android`.
3. انتظر Gradle Sync.
4. شغّل على Emulator أو هاتف Android.

## حسابات العرض
- الإدارة: `admin@alnasr.app` / `Admin123!`
- المحفظة: `teacher@alnasr.app` / `Teacher123!`
- الأسرة: `family@alnasr.app` / `Family123!`

## الوظائف
- إدارة / محفظة / أسرة بصلاحيات منفصلة.
- الطلاب والحلقات والكتب.
- حضور وغياب ومتأخر.
- الحفظ والمراجعة والتقييم والملاحظات.
- تقارير ومشاركة CSV.
- مشاركة تقرير يومي عبر تطبيقات الهاتف.
- شهادات إنجاز.
- إنشاء حسابات جديدة من الإدارة.
- حفظ البيانات محليًا على الجهاز (Offline First عبر SharedPreferences + JSON).
- Dark / Light.
- RTL عربي كامل.

> النسخة الحالية Frontend/Local-first ومناسبة للعرض في البورتفوليو. يمكن لاحقًا ربطها بـ Backend وFirebase/Supabase أو API خاص.

## ملاحظة Gradle
المشروع يحتوي Gradle Wrapper صغير يقوم بتنزيل Gradle 8.10.2 تلقائيًا عند أول تشغيل. يحتاج أول Gradle Sync فقط إلى اتصال إنترنت لتنزيل Gradle ومكتبات AndroidX، وبعدها يعمل من الكاش المحلي.
