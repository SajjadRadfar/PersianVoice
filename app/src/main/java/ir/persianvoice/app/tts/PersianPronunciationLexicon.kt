package ir.persianvoice.app.tts

/**
 * Deterministic Persian pronunciation layer placed before neural G2P.
 *
 * The model remains responsible for general words. This lexicon handles frequent
 * product/UI terms, loanwords and compounds whose spelling is ambiguous for G2P.
 * Replacements use Persian short-vowel marks where they materially disambiguate
 * pronunciation. Keep entries conservative: never rewrite ordinary words merely
 * because they contain a matching substring.
 */
object PersianPronunciationLexicon {
    private val phraseEntries = listOf(
        "پرشین‌ویس" to "پِرشیَن ویس",
        "پرشین ویس" to "پِرشیَن ویس",
        "PersianVoice" to "پِرشیَن ویس",
        "persian voice" to "پِرشیَن ویس",
        "تبدیل متن به گفتار" to "تَبدیلِ مَتن بِه گُفتار",
        "تبدیل گفتار به متن" to "تَبدیلِ گُفتار بِه مَتن",
        "هوش مصنوعی" to "هوشِ مَصنوعی",
        "یادگیری ماشین" to "یادگیریِ ماشین",
        "شبکه عصبی" to "شَبَکِهٔ عَصَبی",
        "پردازش زبان طبیعی" to "پَردازِشِ زَبانِ طَبیعی",
        "متن فارسی" to "مَتنِ فارسی",
        "صدای فارسی" to "صِدایِ فارسی",
        "به‌صورت" to "بِه صُورَت",
        "به صورت" to "بِه صُورَت",
        "می‌شود" to "می‌شَوَد",
        "می‌شود." to "می‌شَوَد.",
        "می‌توان" to "می‌تَوان",
        "می‌توانید" to "می‌تَوانید",
        "نمی‌شود" to "نَمی‌شَوَد",
        "آنلاین" to "آن‌لاین",
        "آفلاین" to "آف‌لاین",
        "اندروید" to "اَندروید",
        "گیت‌هاب" to "گیت‌هاب",
        "گیت هاب" to "گیت‌هاب",
        "هوش‌مصنوعی" to "هوشِ مَصنوعی",
        "نرم‌افزار" to "نَرم‌اَفزار",
        "سخت‌افزار" to "سَخت‌اَفزار",
        "واژه‌نامه" to "واژه‌نامه",
        "زیرنویس" to "زیرنَویس",
        "نیم‌فاصله" to "نیم‌فاصِله",
        "گفت‌وگو" to "گُفت‌وگو",
        "خوش‌آمدید" to "خوش‌آمدید",
        "خوش آمدید" to "خوش‌آمدید",
        "می‌خواهم" to "می‌خواهَم",
        "می‌خواند" to "می‌خوانَد",
        "می‌خوانیم" to "می‌خوانیم",
        "می‌خوانید" to "می‌خوانید"
    )

    private val wordEntries = mapOf(
        "هوش" to "هوش",
        "مصنوعی" to "مَصنوعی",
        "عصبی" to "عَصَبی",
        "طبیعی" to "طَبیعی",
        "تولید" to "تولید",
        "تولیدی" to "تولیدی",
        "کیفیت" to "کِیفیت",
        "موتور" to "موتور",
        "مدل" to "مُدِل",
        "مدل‌ها" to "مُدِل‌ها",
        "فایل" to "فایل",
        "فایل‌ها" to "فایل‌ها",
        "صدا" to "صِدا",
        "صداها" to "صِداها",
        "خواندن" to "خواندَن",
        "خواندنش" to "خواندَنَش",
        "گفتار" to "گُفتار",
        "گفتاری" to "گُفتاری",
        "پردازش" to "پَردازِش",
        "دستگاه" to "دَستگاه",
        "کاملاً" to "کامِلاً",
        "کاملا" to "کامِلاً",
        "متن" to "مَتن",
        "متنی" to "مَتنی",
        "فارسی" to "فارسی",
        "انگلیسی" to "اِنگلیسی",
        "زبان" to "زَبان",
        "زبان‌ها" to "زَبان‌ها",
        "جمله" to "جُمله",
        "جمله‌ها" to "جُمله‌ها",
        "کلمه" to "کَلمه",
        "کلمات" to "کَلِمات",
        "واژه" to "واژه",
        "واژه‌ها" to "واژه‌ها",
        "اعداد" to "اَعداد",
        "عدد" to "عَدَد",
        "درست" to "دُرُست",
        "اشتباه" to "اِشتِباه",
        "برنامه" to "بَرنامه",
        "برنامه‌ها" to "بَرنامه‌ها",
        "کاربر" to "کاربَر",
        "کاربران" to "کاربَران",
        "دانلود" to "دانلود",
        "نصب" to "نَصب",
        "اجرا" to "اِجرا",
        "اینترنت" to "اینترنِت",
        "مستقل" to "مُستَقِل",
        "موجود" to "مَوجود",
        "مختلف" to "مُختَلِف",
        "مناسب" to "مُناسِب",
        "استفاده" to "اِستِفاده",
        "قابلیت" to "قابِلیَت",
        "قابلیت‌ها" to "قابِلیَت‌ها",
        "تلفظ" to "تَلَفُظ",
        "طراحی" to "طَراحی",
        "آزمایش" to "آزمایش",
        "آزمایشی" to "آزمایِشی",
        "پروژه" to "پُروژه",
        "نسخه" to "نُسخه",
        "نسخه‌ها" to "نُسخه‌ها",
        "پیشرفته" to "پیشْرَفته",
        "مخصوص" to "مَخصوص",
        "هم‌زمان" to "هَم‌زَمان",
        "همزمان" to "هَم‌زَمان",
        "تجاری" to "تِجاری",
        "رایگان" to "رایِگان",
        "پخش" to "پَخش",
        "مکث" to "مَکث",
        "سرعت" to "سُرعَت",
        "طولانی" to "طولانی",
        "کوتاه" to "کوتاه",
        "بزرگ" to "بُزُرگ",
        "کوچک" to "کوچَک",
        "مردانه" to "مَردانه",
        "زنانه" to "زَنانه",
        "پریسا" to "پَریسا",
        "مانا" to "مانا",
        "گوگل" to "گوگِل",
        "تلگرام" to "تِلِگرام",
        "واتساپ" to "واتساپ",
        "اینستاگرام" to "اینستاگرام",
        "یوتیوب" to "یوتیوب",
        "بلوتوث" to "بِلوتوث",
        "وای‌فای" to "وای‌فای",
        "هوش‌یار" to "هوش‌یار"
    )

    private val phraseRegexes = phraseEntries
        .sortedByDescending { it.first.length }
        .map { (source, spoken) ->
            Regex("(?<![\\p{L}\\p{N}])" + Regex.escape(source) + "(?![\\p{L}\\p{N}])", RegexOption.IGNORE_CASE) to spoken
        }

    private val wordRegexes = wordEntries.entries
        .sortedByDescending { it.key.length }
        .map { (source, spoken) ->
            Regex("(?<![\\p{L}\\p{N}])" + Regex.escape(source) + "(?![\\p{L}\\p{N}])") to spoken
        }

    fun apply(input: String): String {
        var result = input
        for ((regex, spoken) in phraseRegexes) result = regex.replace(result, spoken)
        for ((regex, spoken) in wordRegexes) result = regex.replace(result, spoken)
        return result
    }
}
