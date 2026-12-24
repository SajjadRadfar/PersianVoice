package ir.persianvoice.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ir.persianvoice.app.download.DownloadProgress
import ir.persianvoice.app.download.ModelInstaller
import ir.persianvoice.app.tts.AvaPersianVoice
import ir.persianvoice.app.tts.PersianTextNormalizer
import ir.persianvoice.app.tts.SettingsState
import ir.persianvoice.app.tts.TinyAvaEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PersianVoiceScreen() }
    }
}

@Composable
private fun PersianVoiceScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val installer = remember { ModelInstaller(context) }
    val engine = remember { TinyAvaEngine.getInstance(context) }
    val cancelled = remember { AtomicBoolean(false) }

    var text by remember { mutableStateOf("سلام! به پرشین‌وُیس خوش آمدید. این صدا به‌صورت کاملاً آفلاین تولید می‌شود.") }
    var selectedVoice by remember { mutableStateOf(AvaPersianVoice.PARISA) }
    // Slightly relaxed neural duration is a safe natural-speech starting point.
    var speechRate by remember { mutableStateOf(0.95f) }
    var ready by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("در حال بررسی فایل‌های مدل…") }
    var progressText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            val valid = withContext(Dispatchers.IO) { installer.verifyInstalled() }
            if (valid) {
                withContext(Dispatchers.IO) { engine.ensureLoaded() }
                ready = true
                status = "موتور عصبی فارسی آماده است؛ برای خواندن نیازی به اینترنت نیست."
            } else {
                status = "برای فعال‌کردن صدای فارسی مستقل، ابتدا مدل‌ها را دانلود کنید."
            }
        } catch (e: Exception) {
            status = "آماده‌سازی موتور ناموفق بود: ${e.message ?: "خطای ناشناخته"}"
        }
    }

    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("PersianVoice", style = MaterialTheme.typography.headlineMedium)
            Text("موتور عصبی فارسی — پردازش روی دستگاه", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 170.dp),
                label = { Text("متن فارسی") },
                minLines = 5
            )

            Text("انتخاب صدای زنانه")
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                RadioButton(selected = selectedVoice == AvaPersianVoice.PARISA, onClick = { selectedVoice = AvaPersianVoice.PARISA })
                Text("پریسا")
                Spacer(Modifier.width(18.dp))
                RadioButton(selected = selectedVoice == AvaPersianVoice.MANA, onClick = { selectedVoice = AvaPersianVoice.MANA })
                Text("مانا")
            }

            Text("سرعت و آهنگ گفتار")
            Text("${"%.2f".format(java.util.Locale.US, speechRate)}×  ·  سرعت کمتر، مکث و وضوح بیشتر", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = speechRate,
                onValueChange = { speechRate = it },
                valueRange = 0.85f..1.10f,
                steps = 4,
                enabled = !speaking && !busy
            )

            Text(status, style = MaterialTheme.typography.bodyMedium)
            if (progressText.isNotBlank()) Text(progressText, style = MaterialTheme.typography.bodySmall)

            if (!ready) {
                Button(
                    onClick = {
                        if (busy) return@Button
                        busy = true
                        status = "دانلود مدل‌های گفتار آغاز شد…"
                        progressText = ""
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    installer.install { p: DownloadProgress ->
                                        scope.launch(Dispatchers.Main) {
                                            val pct = if (p.total > 0) (p.downloaded * 100 / p.total).toInt() else 0
                                            progressText = "${p.fileName}: $pct٪"
                                        }
                                    }
                                    check(installer.verifyInstalled()) { "بررسی صحت مدل‌های دانلودشده ناموفق بود." }
                                    engine.ensureLoaded()
                                }
                                ready = true
                                status = "موتور عصبی فارسی نصب و آماده شد. اکنون می‌توانید آفلاین بخوانید."
                            } catch (e: Exception) {
                                status = "دانلود یا راه‌اندازی ناموفق بود: ${e.message ?: "خطای ناشناخته"}"
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (busy) "در حال دریافت و آماده‌سازی…" else "دانلود موتور فارسی (حدود 43 مگابایت)")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        if (!ready || busy || text.isBlank()) return@Button
                        cancelled.set(false)
                        speaking = true
                        status = "در حال تولید و پخش گفتار…"
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    val settings = SettingsState(
                                        persianVoice = selectedVoice,
                                        speed = speechRate,
                                        enableEnglishVoice = false
                                    )
                                    val sentences = PersianTextNormalizer.splitSentences(text)
                                    for ((index, sentence) in sentences.withIndex()) {
                                        if (cancelled.get()) break
                                        val samples = engine.synthesizeSentence(
                                            sentence,
                                            settings,
                                            isCancelled = { cancelled.get() }
                                        )
                                        if (samples.isNotEmpty() && !cancelled.get()) {
                                            playSamples(samples, cancelled)
                                            // A short inter-sentence pause restores more natural phrasing.
                                            if (index < sentences.lastIndex && !cancelled.get()) {
                                                Thread.sleep(130)
                                            }
                                        }
                                    }
                                }
                                status = if (cancelled.get()) "خواندن متوقف شد." else "خواندن متن پایان یافت."
                            } catch (e: Exception) {
                                status = "خطا در تولید صدا: ${e.message ?: "خطای ناشناخته"}"
                            } finally {
                                speaking = false
                            }
                        }
                    },
                    enabled = ready && !busy && !speaking && text.isNotBlank()
                ) { Text("خواندن") }

                OutlinedButton(
                    onClick = { cancelled.set(true) },
                    enabled = speaking
                ) { Text("توقف") }
            }

            Text(
                "این مرحله صدای زنانهٔ پریسا و مانا را با مدل ONNX اجرا می‌کند. " +
                    "صدای مردانه، خواندن زیرنویس و پنجره شناور هنوز در مراحل بعدی ادغام هستند."
            )
        }
    }
}

private fun playSamples(samples: FloatArray, cancelled: AtomicBoolean) {
    if (samples.isEmpty() || cancelled.get()) return
    val pcm = ByteArray(samples.size * 2)
    var offset = 0
    for (sample in samples) {
        val value = (sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort().toInt()
        pcm[offset++] = (value and 0xff).toByte()
        pcm[offset++] = ((value shr 8) and 0xff).toByte()
    }

    val minBuffer = AudioTrack.getMinBufferSize(
        TinyAvaEngine.SAMPLE_RATE,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    ).coerceAtLeast(4096)

    val track = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        .setAudioFormat(
            AudioFormat.Builder()
                .setSampleRate(TinyAvaEngine.SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .build()
        )
        .setBufferSizeInBytes(maxOf(minBuffer, pcm.size))
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

    try {
        val written = track.write(pcm, 0, pcm.size, AudioTrack.WRITE_BLOCKING)
        check(written == pcm.size) { "نوشتن داده صوتی در خروجی صدا کامل نشد." }
        if (!cancelled.get()) {
            track.play()
            while (!cancelled.get() && track.playbackHeadPosition < samples.size) {
                Thread.sleep(15)
            }
        }
    } finally {
        runCatching { track.pause() }
        runCatching { track.flush() }
        runCatching { track.stop() }
        track.release()
    }
}
