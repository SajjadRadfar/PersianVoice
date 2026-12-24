package ir.persianvoice.app.download

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class ModelAsset(
    val fileName: String,
    val url: String,
    val sizeBytes: Long,
    val sha256: String
)

data class DownloadProgress(val fileName: String, val downloaded: Long, val total: Long)

class ModelInstaller(context: Context) {
    private val modelDir = File(context.applicationContext.filesDir, "persianvoice/models")

    companion object {
        // Model checksums are taken from the upstream model metadata or calculated from
        // the exact upstream GitHub binary blobs. Do not edit these without re-verification.
        val ASSETS = listOf(
            ModelAsset(
                "tiny-ava-v2.onnx",
                "https://huggingface.co/mehdi-hf/tiny-ava/resolve/main/onnx/tiny-ava-v2.onnx",
                36_034_045L,
                "ee49d4f51882cd7acbcd28ce7ace570e47897018d03db410b6b883bcc818bed2"
            ),
            ModelAsset(
                "g2p_encoder.onnx",
                "https://raw.githubusercontent.com/mallahyari/tiny-ava/main/android-app/app/src/main/assets/models/g2p_encoder.onnx",
                3_459_754L,
                "aa22db88525e657f1c1d44ba55ebb1e7e08d8693dcc6a5a22a5c053b518a600f"
            ),
            ModelAsset(
                "g2p_decoder.onnx",
                "https://raw.githubusercontent.com/mallahyari/tiny-ava/main/android-app/app/src/main/assets/models/g2p_decoder.onnx",
                5_305_604L,
                "8d6635098a78d9c3c6af4fb0d01f7b6a5f3d4396fc10b0e61959b384c237a4bc"
            )
        )
    }

    fun isInstalled(): Boolean = ASSETS.all { asset ->
        val file = File(modelDir, asset.fileName)
        file.isFile && file.length() == asset.sizeBytes
    }

    suspend fun verifyInstalled(): Boolean = withContext(Dispatchers.IO) {
        ASSETS.all { asset ->
            val file = File(modelDir, asset.fileName)
            file.isFile && file.length() == asset.sizeBytes && sha256(file) == asset.sha256
        }
    }

    suspend fun install(onProgress: (DownloadProgress) -> Unit) = withContext(Dispatchers.IO) {
        check(modelDir.exists() || modelDir.mkdirs()) { "امکان ساخت پوشه مدل‌ها وجود ندارد." }
        for (asset in ASSETS) {
            currentCoroutineContext().ensureActive()
            val destination = File(modelDir, asset.fileName)
            if (destination.isFile && destination.length() == asset.sizeBytes &&
                sha256(destination) == asset.sha256
            ) continue

            val partial = File(modelDir, "${asset.fileName}.part")
            // A previous failed full download must not be resumed from EOF.
            // Verify a complete .part file first; discard it if its checksum is wrong.
            if (partial.isFile && partial.length() == asset.sizeBytes) {
                if (sha256(partial) == asset.sha256) {
                    if (destination.exists()) destination.delete()
                    check(partial.renameTo(destination)) {
                        "ذخیره نهایی ${asset.fileName} ناموفق بود."
                    }
                    continue
                } else {
                    check(partial.delete()) {
                        "پاک‌سازی فایل ناقص ${asset.fileName} ناموفق بود."
                    }
                }
            }
            downloadOne(asset, partial, onProgress)
            check(partial.length() == asset.sizeBytes) {
                "حجم فایل ${asset.fileName} با مقدار مورد انتظار برابر نیست."
            }
            check(sha256(partial) == asset.sha256) {
                "اعتبارسنجی SHA-256 فایل ${asset.fileName} ناموفق بود."
            }
            if (destination.exists()) destination.delete()
            check(partial.renameTo(destination)) { "ذخیره نهایی ${asset.fileName} ناموفق بود." }
        }
    }

    private suspend fun downloadOne(
        asset: ModelAsset,
        partial: File,
        onProgress: (DownloadProgress) -> Unit
    ) {
        var offset = if (partial.exists()) partial.length() else 0L
        if (offset > asset.sizeBytes) {
            partial.delete()
            offset = 0L
        }
        val connection = (URL(asset.url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 45_000
            instanceFollowRedirects = true
            requestMethod = "GET"
            setRequestProperty("User-Agent", "PersianVoice-Android")
            if (offset > 0L) setRequestProperty("Range", "bytes=${offset}-")
        }

        try {
            connection.connect()
            check(connection.url.protocol.equals("https", ignoreCase = true)) {
                "دانلود فقط از HTTPS مجاز است."
            }
            val code = connection.responseCode
            val append = offset > 0L && code == HttpURLConnection.HTTP_PARTIAL &&
                (connection.getHeaderField("Content-Range") ?: "").startsWith("bytes ${offset}-")
            if (code != HttpURLConnection.HTTP_OK && !append) {
                partial.delete()
                error("سرور دانلود پاسخ معتبر نداد (HTTP $code).")
            }
            if (offset > 0L && !append) offset = 0L

            val mode = if (append) true else false
            var downloaded = offset
            connection.inputStream.use { input ->
                FileOutputStream(partial, mode).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        downloaded += count
                        onProgress(DownloadProgress(asset.fileName, downloaded, asset.sizeBytes))
                        check(downloaded <= asset.sizeBytes) { "حجم دانلود بیش از مقدار اعلام‌شده است." }
                    }
                    output.fd.sync()
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(128 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
