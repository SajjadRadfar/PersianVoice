package ir.persianvoice.app.tts

import android.content.Context

/**
 * English voice is intentionally disabled in the first PersianVoice model pack.
 * This adapter exists so the shared engine can initialize; Persian synthesis does not use it.
 */
class EnglishPhonemizer {
    fun phonemize(text: String): PersianPhonemeMapper.TokenizedSentence? = null
    companion object {
        fun loadFromAssets(context: Context): EnglishPhonemizer = EnglishPhonemizer()
    }
}
