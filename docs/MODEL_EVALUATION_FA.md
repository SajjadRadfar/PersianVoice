# ارزیابی موتورهای گفتار فارسی — 2026-12-24

## تصمیم اجرایی

معماری موتور گفتار مستقل باید مبتنی بر ONNX Runtime / Sherpa-ONNX باشد و هیچ وابستگی الزامی به موتور TTS سیستم Android نداشته باشد. بسته‌های مدل در APK قرار نمی‌گیرند؛ پس از انتخاب کاربر و دریافت رضایت، از منبع HTTPS دانلود، SHA-256 آن‌ها بررسی و در فضای خصوصی برنامه نگهداری می‌شوند.

## گزینهٔ صدای زنانه: tiny-ava v2

- مدل: `mehdi-hf/tiny-ava`، نسخهٔ v2، فایل ONNX حدود 34.4 MB.
- صداهای فارسی: Parisa (شناسهٔ 0) و Mana (شناسهٔ 2، صدای استودیویی انسانی).
- نرخ نمونه‌برداری خروجی: 24 kHz.
- مجوز اعلام‌شدهٔ وزن‌ها: CC BY 4.0؛ استفادهٔ تجاری با رعایت انتساب مجاز اعلام شده است.
- کد پروژهٔ Android: Apache-2.0.
- G2P پیشنهادی: `persian-g2p-tiny` با مجوز MIT.
- منبع مدل: https://huggingface.co/mehdi-hf/tiny-ava
- کد Android: https://github.com/mallahyari/tiny-ava

**وضعیت:** موتور ONNX و کد پیش‌پردازش فارسی از پیاده‌سازی مرجع Android اقتباس و به سورس PersianVoice منتقل شده‌اند. دانلود سه فایل مدل با HTTPS، ادامه دانلود و اعتبارسنجی SHA-256 اضافه شده است. صداهای پریسا و مانا در رابط نمونه قابل انتخاب‌اند؛ اجرای واقعی روی Galaxy A36 هنوز تأیید نشده است. معیارهای CER/WER منتشرشده، نتیجهٔ ارزیابی سازنده‌اند و تضمین کیفیت برای همهٔ متن‌ها نیستند.

## گزینهٔ صدای مردانه: Piper Gyro / Sherpa-ONNX

- مدل: `vits-piper-fa_IR-gyro-medium`، یک گوینده، 22.05 kHz.
- مسیر Sherpa-ONNX برای Android و نمونهٔ Kotlin/Java مستند شده است.
- مدل اصلی ONNX حدود 63 MB است.
- صفحهٔ مدل Piper: https://huggingface.co/rhasspy/piper-voices/tree/main/fa/fa_IR/gyro/medium
- راهنمای Sherpa-ONNX: https://k2-fsa.github.io/sherpa/onnx/tts/all/Persian/vits-piper-fa_IR-gyro-medium.html

**وضعیت مجوز پس از بررسی تکمیلی:** کارت مدل Gyro به دیتاست `persian-tts-dataset-male` در Kaggle ارجاع می‌دهد. در گفت‌وگوی عمومی صاحب مدل در Hugging Face، سازنده تأیید کرده مدل از ابتدا و فقط با همان دیتاست آموزش داده شده و دیتاست CC0 است. صفحهٔ مدل نیز مجوز MIT را اعلام می‌کند. این شواهد، مانع قبلی را تا حد زیادی رفع می‌کند؛ بااین‌حال پیش از انتشار باید مجوز نسخهٔ دقیق فایل ONNX و فایل‌های همراه در زنجیرهٔ توزیع نگهداری و در NOTICE درج شود. منابع: https://huggingface.co/gyroing/Persian-Piper-Model-gyro/discussions/2 و https://huggingface.co/gyroing/Persian-Piper-Model-gyro و https://huggingface.co/datasets/magnoliasis/persian-tts-dataset-male.

## قاعدهٔ انتخاب و انتشار

1. ابتدا اجرای کاملاً آفلاین، صحت تلفظ، سرعت و مصرف حافظه روی Galaxy A36 آزمایش شود.
2. مدل‌ها از APK جدا بمانند و با manifest نسخه‌دار دریافت شوند.
3. هر manifest انتشار باید URL واقعی، اندازه، SHA-256 واقعی، نسخه، مجوز، انتساب و حداقل نسخهٔ برنامه را داشته باشد.
4. هیچ checksum، مجوز یا URL حدسی ثبت نشود.
5. مدل فاقد مجوز روشن فقط در شاخهٔ آزمایشی و با برچسب صریح غیرقابل‌عرضهٔ تجاری باقی بماند.

## وضعیت فعلی پیاده‌سازی

این سند ارزیابی و تصمیم معماری است، نه ادعای ادغام مدل. در حال حاضر هیچ مدل صوتی در مخزن `PersianVoice-Models` منتشر نشده و موتور عصبی در APK فعال نیست.
