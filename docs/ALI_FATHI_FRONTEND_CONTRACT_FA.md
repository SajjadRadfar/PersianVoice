# قرارداد دقیق Frontend مدل Ali Fathi Persian VITS

تاریخ بررسی: 2026-12-25
مدل: https://huggingface.co/alifthi/persian-TTS
کد مرجع: https://github.com/alifthi/persian-tts

## یافتهٔ قطعی از revision منتشرشده

فایل منتشرشدهٔ `config.json` در revision فعلی مقدار زیر را دارد:

- `data.text_frontend = "phonemes"`
- `data.add_blank = true`
- نرخ نمونه‌برداری: 22050 Hz
- `use_sdp = false`
- `gin_channels = 512`

بنابراین فایل وزن منتشرشده را نمی‌توان با frontend کاراکتری `chars` یا mapper دست‌نویس فعلی Tiny-Ava تغذیه کرد. نامزد قابل آزمایش باید دقیقاً مسیر phoneme را بازتولید کند.

## کد مرجع

در repository سازنده:

- `persian_tts/text/phonemes.py`: متن نرمال‌شده را با eSpeak NG voice `fa` به IPA تبدیل می‌کند.
- `persian_tts/text/piper_phonemes.json`: جدول نمادهای Piper و شناسه‌ها.
- `phonemes_to_ids`: شناسه‌ها را با قالب `^ _ p1 _ p2 _ ... _ $` می‌سازد.
- `persian_tts/text/__init__.py`: تابع `get_frontend("phonemes")` را ارائه می‌دهد.

جزئیات مهم برای parity:

1. نمادهای جدول باید از فایل مدل/نسخهٔ مرجع خوانده شوند؛ جدول دستی یا ترتیب متفاوت باعث شناسه‌های اشتباه می‌شود.
2. کد مرجع روی رشته با iteration کاراکتری حرکت می‌کند و نماد ناشناخته را حذف می‌کند. در پیاده‌سازی Android باید همین رفتار برای parity حفظ شود، اما حذف نمادها باید در log/diagnostics گزارش شود.
3. کد مرجع ابتدا BOS و PAD را درج می‌کند، بین هر نماد معتبر PAD می‌گذارد و EOS را در پایان قرار می‌دهد.
4. frontend شامل normalization و punctuation handling نیز هست؛ فقط تبدیل IPA به ID کافی نیست.
5. مدل‌کارت استفاده از eSpeak NG با زبان `fa` را در زمان inference لازم می‌داند. تغییر phonemizer به یک G2P دیگر بدون آموزش مجدد یا اثبات تطابق واج‌ها و شناسه‌ها مجاز نیست.

## شناسه‌های گوینده

فایل منتشرشدهٔ `speakers.json` ترتیب زیر را نشان می‌دهد:

| sid | نام شناسه |
|---:|---|
| 0 | fleurs |
| 1 | gptinformal |
| 2 | mana |
| 3 | psd_M04 |
| 4 | psd_M12 |
| 5 | psd_M27 |
| 6 | psd_M40 |

این نام‌ها جنسیت صدا را ثابت نمی‌کنند. هیچ گزینه‌ای با برچسب «زن» یا «مرد» در UI قرار نگیرد تا زمانی که هر خروجی جداگانه شنیده و با ارزیابی انسانی ثبت شود.

## پیاده‌سازی اولیهٔ Android

فایل آزمایشی `PiperPhonemeTokenizer.kt` در این شاخه اضافه شده است. این کلاس فقط بخش IPA-to-token را انجام می‌دهد و:

- جدول نمادها را از `symbols.json` خود مدل می‌خواند.
- PAD/BOS/EOS را اعتبارسنجی می‌کند.
- ترتیب token IDs را بر اساس جدول واقعی حفظ می‌کند.
- نمادهای ناشناخته را در diagnostics گزارش می‌کند.
- عمداً G2P را انجام نمی‌دهد و به‌تنهایی موتور TTS محسوب نمی‌شود.

## دروازه‌های بعدی

- [ ] دریافت revision ثابت مدل و ذخیره SHA-256 واقعی تمام فایل‌های لازم
- [ ] build یا استفاده از eSpeak NG برای Android و بررسی مجوز/NOTICE و تعهدات GPL-3.0
- [ ] ساخت مجموعهٔ golden vectors از Python مرجع: متن، IPA، token IDs، sid، شکل tensor و طول
- [ ] اجرای همان vectors در Kotlin و مقایسهٔ دقیق token-by-token
- [ ] اجرای ONNX با ورودی golden و مقایسهٔ شکل/دامنهٔ waveform با Python
- [ ] بررسی هر هفت speaker با نمونه‌های انسانی و برچسب‌گذاری صدای قابل‌شنیدن
- [ ] تست زمان، RAM، گرما و باتری روی Galaxy A36

## نکتهٔ حقوقی

وزن مدل با CC-BY-4.0 منتشر شده و انتساب سازنده و منابع مشخص‌شده الزامی است. eSpeak NG تحت GPL-3.0 است و در مدل‌کارت به‌عنوان وابستگی inference ذکر شده. قبل از توزیع تجاری APK باید معماری توزیع native library/data و تعهدات مجوزی توسط بررسی حقوقی تعیین شود؛ صرفاً قرار دادن attribution کافی فرض نشود.

## منابع اولیه

- Model card و ONNX input contract: https://huggingface.co/alifthi/persian-TTS
- Config منتشرشده: https://huggingface.co/alifthi/persian-TTS/blob/main/config.json
- Speaker IDs: https://huggingface.co/alifthi/persian-TTS/blob/main/speakers.json
- Frontend source: https://github.com/alifthi/persian-tts/tree/main/persian_tts/text
- eSpeak NG: https://github.com/espeak-ng/espeak-ng

## وضعیت

این شاخه اکنون یک tokenizer آزمایشی Kotlin دارد، نه موتور VITS کامل. هنوز G2P/eSpeak، ONNX inference و تست روی دستگاه ادغام نشده‌اند.
