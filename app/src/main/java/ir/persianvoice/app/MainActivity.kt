package ir.persianvoice.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var ttsReady by mutableStateOf(false)
    private var speechStatus by mutableStateOf("در حال آماده‌سازی موتور گفتار…")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { result ->
            if (result != TextToSpeech.SUCCESS) {
                ttsReady = false
                speechStatus = "موتور تبدیل متن به گفتار راه‌اندازی نشد. موتور TTS گوشی را بررسی کنید."
                return@TextToSpeech
            }

            val engine = tts ?: return@TextToSpeech
            val iranianPersian = Locale.forLanguageTag("fa-IR")
            val persian = Locale("fa")
            val regionalAvailability = engine.isLanguageAvailable(iranianPersian)
            val language = if (regionalAvailability >= TextToSpeech.LANG_AVAILABLE) {
                iranianPersian
            } else {
                persian
            }
            val availability = engine.isLanguageAvailable(language)

            if (availability < TextToSpeech.LANG_AVAILABLE) {
                ttsReady = false
                speechStatus = "موتور گفتار نصب‌شده از زبان فارسی پشتیبانی نمی‌کند یا دادهٔ فارسی آن نصب نیست. از تنظیمات موتور TTS، صدای فارسی را نصب کنید."
                return@TextToSpeech
            }

            val languageResult = engine.setLanguage(language)
            if (languageResult < TextToSpeech.LANG_AVAILABLE) {
                ttsReady = false
                speechStatus = "بارگذاری صدای فارسی ناموفق بود. دادهٔ زبان فارسی موتور TTS را نصب یا به‌روزرسانی کنید."
            } else {
                ttsReady = true
                speechStatus = "زبان فارسی در موتور گفتار گوشی آماده است."
            }
        }

        setContent {
            PersianVoiceScreen(
                ready = ttsReady,
                status = speechStatus,
                onSpeak = { spokenText ->
                    val result = tts?.speak(
                        spokenText,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "persianvoice-preview"
                    ) ?: TextToSpeech.ERROR

                    if (result == TextToSpeech.SUCCESS) {
                        speechStatus = "درخواست خواندن به موتور گفتار ارسال شد."
                    } else {
                        speechStatus = "موتور گفتار نتوانست پخش را شروع کند. موتور TTS و صدای انتخاب‌شده را بررسی کنید."
                    }
                },
                onStop = {
                    tts?.stop()
                    speechStatus = "خواندن متوقف شد."
                },
                onOpenTtsSettings = {
                    try {
                        startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA))
                    } catch (_: Exception) {
                        startActivity(Intent(Settings.ACTION_SETTINGS))
                    }
                }
            )
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}

@Composable
private fun PersianVoiceScreen(
    ready: Boolean,
    status: String,
    onSpeak: (String) -> Unit,
    onStop: () -> Unit,
    onOpenTtsSettings: () -> Unit
) {
    var text by remember { mutableStateOf("سلام! به پرشین‌وُیس خوش آمدید.") }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("PersianVoice", style = MaterialTheme.typography.headlineMedium)
            Text("تبدیل متن فارسی به گفتار", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp),
                label = { Text("متن فارسی") },
                minLines = 5
            )

            Text(status)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { if (text.isNotBlank()) onSpeak(text.trim()) },
                    enabled = ready && text.isNotBlank()
                ) {
                    Text("خواندن")
                }
                OutlinedButton(onClick = onStop) {
                    Text("توقف")
                }
            }

            OutlinedButton(
                onClick = onOpenTtsSettings,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("تنظیمات صدای گفتار گوشی")
            }

            Text(
                "توجه: این نسخه هنوز از موتور گفتار خود گوشی استفاده می‌کند. " +
                    "موتور عصبی آفلاین مستقل، صداهای اختصاصی زن و مرد و OCR زیرنویس هنوز اضافه نشده‌اند."
            )
        }
    }
}
