package ir.persianvoice.app.tts

import com.k2fsa.sherpa.onnx.GenerationConfig
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import java.io.File

/**
 * Low-level adapter for Sherpa-ONNX VITS/Piper models.
 *
 * The caller must pass text in the exact input representation expected by the
 * selected model (for Piper models, usually phonemes produced by the matching
 * Piper/eSpeak frontend). This class deliberately does not guess phoneme rules.
 * Keep model files outside the APK and install them only after checksum/license
 * validation by the model catalogue.
 */
class SherpaVitsEngine(
    private val modelFile: File,
    private val tokensFile: File,
    private val modelDataDir: File? = null,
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
        modelDataDir?.let {
            check(it.isDirectory) { "پوشه داده‌های مدل موجود نیست." }
        }
        close()
        val vits = OfflineTtsVitsModelConfig.builder()
            .setModel(modelFile.absolutePath)
            .setTokens(tokensFile.absolutePath)
            .setDataDir(modelDataDir?.absolutePath ?: "")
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
     * @param phonemizedInput Input already converted using this model's verified
     * frontend/token inventory. Raw Persian text must not be passed blindly.
     * @param speakerId Speaker index validated against numSpeakers().
     */
    @Synchronized
    fun synthesize(
        phonemizedInput: String,
        speakerId: Int = 0,
        speed: Float = 1.0f,
    ): SpeechAudio {
        require(phonemizedInput.isNotBlank()) { "متن ورودی خالی است." }
        val engine = checkNotNull(tts) { "موتور VITS هنوز بارگذاری نشده است." }
        require(speakerId in 0 until engine.numSpeakers) {
            "شناسه گوینده خارج از محدوده مدل است."
        }
        val generation = GenerationConfig().apply {
            setSid(speakerId)
            setSpeed(speed.coerceIn(0.5f, 2.0f))
            setSilenceScale(0.2f)
        }
        val audio = engine.generateWithConfig(phonemizedInput, generation)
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
