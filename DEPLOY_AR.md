# رفع English Comeback على GitHub
1. استخرج الأرشيف على الكمبيوتر. افتح مجلد English-Comeback في VS Code.
2. أنشئ مستودعاً عاماً وفارغاً باسم english-comeback (لا تضف README من GitHub).
3. في Terminal:
```bash
git init -b main
git add .
git commit -m "English Comeback v14.0 - PWA and Android"
git remote add origin https://github.com/Gak22lon/english-comeback.git
git push -u origin main
```
4. من Settings → Pages → Source اختر GitHub Actions. شغّل Deploy PWA من Actions عند الحاجة. GitHub يعرض رابط الموقع الفعلي بعد نجاح النشر.
5. من Actions → Build Android APK، افتح التشغيل الناجح وحمّل English-Comeback-APK من Artifacts. لتوفير APK في Releases:
```bash
git tag v14.0.0
git push origin v14.0.0
```
6. ملف الاختبار يُوقّع بمفتاح مؤقت. لتثبيت تحديثات مستقرة احتفظ بمفتاح توقيع خاص وضعه فقط في أسرار المستودع (انظر README). لا ترفع مفتاحك أو ملف النسخة الاحتياطية.
7. صدّر نسخة JSON من موقعك الحالي واستوردها في موقع GitHub أو APK. البيانات غير متزامنة تلقائياً.
