package ir.persianvoice.app.tts

import com.k2fsa.sherpa.onnx.GenerationConfig
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import java.io.File

/**
 * Low-level adapter for Sherpa-ONNX Piper/VITS models.
 *
 * Piper-compatible models receive NORMALIZED RAW TEXT here. Sherpa-ONNX uses
 * the matching eSpeak-NG data directory and tokens.txt internally to perform
 * phonemization. Do not pass hand-written IPA/phonemes unless a model's
 * published contract explicitly requires that representation.
 *
 * The model, tokens.txt, and espeak-ng-data are installed outside the APK.
 */
class SherpaVitsEngine(
    private val modelFile: File,
    private val tokensFile: File,
    /** Directory containing the model-compatible espeak-ng-data. */
    private val espeakDataDir: File,
    private val threads: Int = 2,
) : AutoCloseable {

    private var tts: OfflineTts? = null

    data class SpeechAudio(
        val samples: FloatArray,
        val sampleRate: Int,
    )

    @Synchronized
    fun load() {
        check(modelFile.isFile && modelFile.length() > 0L) {
            "فایل مدل VITS موجود یا معتبر نیست."
        }
        check(tokensFile.isFile && tokensFile.length() > 0L) {
            "فایل tokens.txt موجود یا معتبر نیست."
        }
        check(espeakDataDir.isDirectory) {
            "پوشه espeak-ng-data مدل موجود نیست."
        }
        close()

        val vits = OfflineTtsVitsModelConfig.builder()
            .setModel(modelFile.absolutePath)
            .setTokens(tokensFile.absolutePath)
            .setDataDir(espeakDataDir.absolutePath)
            .build()
        val model = OfflineTtsModelConfig.builder()
            .setVits(vits)
            .setNumThreads(threads.coerceIn(1, 4))
            .setDebug(false)
            .setProvider("cpu")
            .build()
        val config = OfflineTtsConfig.builder()
            .setModel(model)
            .setMaxNumSentences(1)
            .setSilenceScale(0.2f)
            .build()
        tts = OfflineTts(config)
    }

    /**
     * @param rawText Persian text, not manually phonemized text. The model's
     * bundled eSpeak-NG frontend performs text-to-phoneme conversion.
     */
    @Synchronized
    fun synthesizeText(
        rawText: String,
        speakerId: Int = 0,
        speed: Float = 1.0f,
    ): SpeechAudio {
        require(rawText.isNotBlank()) { "متن ورودی خالی است." }
        val engine = checkNotNull(tts) { "موتور VITS هنوز بارگذاری نشده است." }
        require(speakerId in 0 until engine.numSpeakers) {
            "شناسه گوینده خارج از محدوده مدل است."
        }
        val generation = GenerationConfig().apply {
            setSid(speakerId)
            setSpeed(speed.coerceIn(0.5f, 2.0f))
            setSilenceScale(0.2f)
        }
        val audio = engine.generateWithConfig(rawText, generation)
        check(audio.samples.isNotEmpty() && audio.sampleRate > 0) {
            "مدل خروجی صوتی معتبری تولید نکرد."
        }
        return SpeechAudio(audio.samples, audio.sampleRate)
    }

    @Synchronized
    fun speakerCount(): Int = checkNotNull(tts) {
        "موتور VITS هنوز بارگذاری نشده است."
    }.numSpeakers

    @Synchronized
    override fun close() {
        tts?.release()
        tts = null
    }
}
