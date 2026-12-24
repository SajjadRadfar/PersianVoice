# بررسی مدل‌های آمادهٔ فارسی Piper برای مسیر جایگزین

تاریخ بررسی: 2026-12-24

## کشف مهم

علاوه بر مدل چندگویندهٔ alifthi Persian VITS، مخزن رسمی sherpa-onnx چند مدل فارسی Piper را به‌صورت بستهٔ آمادهٔ ONNX ارائه می‌کند. این مدل‌ها از قبل با tokens.txt و espeak-ng-data بسته‌بندی شده‌اند و صفحهٔ رسمی هر مدل نمونهٔ Kotlin، Python و Android APK متناظر با sherpa-onnx v2.0.4 را نشان می‌دهد.

مدل‌های مشاهده‌شده:
- fa_IR-gyro-medium — 1 speaker، 22050 Hz، ONNX حدود 63.1 MB
- fa_IR-ganji-medium — 1 speaker، 22050 Hz، ONNX حدود 63.5 MB
- fa_IR-ganji_adabi-medium — در فهرست Piper voices موجود
- fa_IR-amir-medium — در فهرست Piper voices موجود
- fa_IR-reza_ibrahim-medium — در فهرست Piper voices موجود

منابع:
- https://k2-fsa.github.io/sherpa/onnx/tts/all/Persian/vits-piper-fa_IR-gyro-medium.html
- https://k2-fsa.github.io/sherpa/onnx/tts/all/Persian/vits-piper-fa_IR-ganji-medium.html
- https://github.com/rhasspy/piper/blob/master/VOICES.md
- https://huggingface.co/rhasspy/piper-voices

## مزیت اجرایی

برای gyro و ganji، sherpa-onnx بستهٔ آماده‌ای با این اجزا ارائه می‌کند:
- فایل ONNX
- tokens.txt
- espeak-ng-data
- metadata لازم

در نتیجه ریسک ساخت اشتباه tokens.txt و عدم تطابق شناسهٔ واج‌ها کمتر از مسیر استخراج دستی symbols.json است. صفحهٔ رسمی همچنین کد Kotlin را برای پیکربندی OfflineTtsVitsModelConfig و تولید فایل WAV ارائه می‌کند.

## مجوز

صفحهٔ مخزن rhasspy/piper-voices مجوز MIT را نشان می‌دهد. با این حال برای انتشار محصول تجاری باید مجوز هر مدل، منبع دیتاست و وابستگی espeak-ng/espeak-ng-data جداگانه بررسی و انتساب‌های لازم درج شود. مجوز MIT مخزن به‌تنهایی نباید به‌عنوان مجوز همهٔ اجزای زنجیره فرض شود.

## محدودیت صداها

هر یک از gyro و ganji فقط یک speaker دارد. فهرست رسمی Piper نام مدل‌ها را مشخص می‌کند، اما نام مدل به‌تنهایی اثبات جنسیت گوینده نیست. بنابراین تا زمان شنیدن نمونهٔ رسمی و ثبت ارزیابی، جنسیت هیچ‌کدام در UI قطعی نمی‌شود.

## راهبرد انتخاب

- گزینهٔ اصلی برای بررسی دو جنسیت: alifthi Persian VITS با 7 speaker؛ به شرط حل مجوز frontend و ساخت دقیق token inventory.
- گزینهٔ سریع برای اثبات سالم بودن مسیر Android: یکی از مدل‌های آمادهٔ sherpa-onnx Persian Piper مثل gyro یا ganji؛ چون تمام اجزای لازم را دارد و نمونهٔ رسمی Kotlin دارد.
- مدل‌های تک‌گویندهٔ Piper جایگزین نیاز دو صدای واقعی نیستند؛ تنها برای smoke test موتور و benchmark دستگاه مناسب‌اند، مگر اینکه با شنیدن نمونه و بررسی مجوز، یک صدای مناسب انتخاب شود.

## اقدام بعدی

1. ساخت یک شاخهٔ آزمایشی Android با sherpa-onnx v2.0.4 و یک مدل آمادهٔ فارسی برای smoke test.
2. دریافت archive رسمی و استخراج checksum از بایت‌های واقعی، نه استفاده از hash حدسی.
3. بررسی فایل‌های داخل archive و مجوزها.
4. تولید WAV در Android و مقایسه با نمونهٔ رسمی.
5. سپس بازگشت به مدل چندگویندهٔ alifthi برای تحقق هم‌زمان صدای مرد و زن.

این سند به معنی ادغام مدل یا تأیید کیفیت صدا نیست. هیچ مدل جدیدی در APK اصلی فعال نشده است.
