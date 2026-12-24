# معماری فنی

## پلتفرم
- Android native
- Kotlin
- Jetpack Compose برای UI (تصمیم اولیه؛ قابل بازبینی در مرحلهٔ پیاده‌سازی)
- حداقل نسخهٔ Android پس از ارزیابی runtime و دستگاه‌های هدف نهایی می‌شود.

## لایه‌ها
1. Presentation: Compose screens, view models, navigation.
2. Domain: use cases، مدل‌های دامنه و قراردادهای TTS/OCR.
3. Data: مدل manifest، دانلودر، پایگاه داده و تنظیمات.
4. Platform adapters: MediaProjection، foreground service، overlay و AudioTrack.

## قرارداد موتور TTS
موتور باید ورودی متن نرمال‌شده و شناسهٔ صدای انتخابی را دریافت کند و خروجی PCM با نرخ نمونه‌برداری مشخص بدهد. API باید cancellation، خطاهای مدل، آماده‌سازی اولیه و streaming/chunking را پوشش دهد. پیاده‌سازی واقعی تا انتخاب مدل و runtime به‌عنوان تصمیم باز باقی می‌ماند.

## چرخهٔ زیرنویس
- External: انتخاب فایل با SAF، parse، زمان‌بندی و صف گفتار.
- Burned-in: MediaProjection با رضایت صریح، crop ناحیهٔ زیرنویس، OCR آفلاین، تشخیص تغییر و حذف تکرار.
- برخی پلیرها، پنجره‌های امن و محتوای DRM ممکن است capture را مسدود کنند؛ پشتیبانی همگانی تضمین نمی‌شود.

## مدل و manifest
هیچ URL یا hash ساختگی نباید وارد manifest انتشار شود. هر artifact باید نسخه، شناسهٔ صدا، locale، فرمت، اندازه، SHA-256، مجوز، منبع و محدودیت استفاده داشته باشد.
