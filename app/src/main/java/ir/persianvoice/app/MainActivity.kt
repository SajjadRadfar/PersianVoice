package ir.persianvoice.app

import android.os.Bundle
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) tts?.language = Locale("fa", "IR")
        }
        setContent { PersianVoiceScreen(
            ready = ttsReady,
            onSpeak = { text -> tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pv-preview") },
            onStop = { tts?.stop() }
        ) }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun PersianVoiceScreen(ready: Boolean, onSpeak: (String) -> Unit, onStop: () -> Unit) {
    var text by remember { mutableStateOf("سلام! به پرشین‌وُیس خوش آمدید.") }
    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("PersianVoice", style = MaterialTheme.typography.headlineMedium)
            Text("تبدیل متن فارسی به گفتار", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp),
                label = { Text("متن فارسی") }, minLines = 5
            )
            Text(if (ready) "موتور گفتار سیستم آماده است؛ پشتیبانی فارسی به موتور نصب‌شده بستگی دارد." else "در حال آماده‌سازی موتور گفتار سیستم…")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { if (text.isNotBlank()) onSpeak(text) }, enabled = ready && text.isNotBlank()) { Text("خواندن") }
                OutlinedButton(onClick = onStop) { Text("توقف") }
            }
            Text("نسخهٔ پایه: موتور عصبی آفلاین، صدای مستقل زن/مرد و OCR زیرنویس هنوز اضافه نشده‌اند.")
        }
    }
}
