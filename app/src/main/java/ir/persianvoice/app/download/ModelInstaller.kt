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
        // Expected hashes must be independently verified against the exact upstream bytes.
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
                "c5ee6f6070edf5a653257f2bd321910321a0b3600a7b52b93348512e57683351"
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
            downloadOne(asset, partial, onProgress)
            val actualSize = partial.length()
            if (actualSize != asset.sizeBytes) {
                partial.delete()
                error("حجم فایل ${asset.fileName} نادرست است: دریافت‌شده=$actualSize، موردانتظار=${asset.sizeBytes}")
            }
            val actualHash = sha256(partial)
            if (!actualHash.equals(asset.sha256, ignoreCase = true)) {
                partial.delete()
                error(
                    "SHA-256 فایل ${asset.fileName} تطبیق ندارد. " +
                        "مقدار واقعی=$actualHash ؛ مقدار مرجع=${asset.sha256}؛ فایل ناقص حذف شد."
                )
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
        if (offset >= asset.sizeBytes) {
            partial.delete()
            offset = 0L
        }

        val connection = (URL(asset.url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 45_000
            instanceFollowRedirects = true
            requestMethod = "GET"
            setRequestProperty("User-Agent", "PersianVoice-Android")
            // Prevent transparent content compression from changing the bytes being hashed.
            setRequestProperty("Accept-Encoding", "identity")
            setRequestProperty("Cache-Control", "no-cache")
            if (offset > 0L) setRequestProperty("Range", "bytes=${offset}-")
        }

        try {
            connection.connect()
            check(connection.url.protocol.equals("https", ignoreCase = true)) {
                "دانلود فقط از HTTPS مجاز است."
            }
            val code = connection.responseCode
            val contentRange = connection.getHeaderField("Content-Range") ?: ""
            val append = offset > 0L && code == HttpURLConnection.HTTP_PARTIAL &&
                contentRange.startsWith("bytes ${offset}-")
            if (code != HttpURLConnection.HTTP_OK && !append) {
                partial.delete()
                error("سرور دانلود پاسخ معتبر نداد (HTTP $code).")
            }
            if (offset > 0L && !append) offset = 0L

            var downloaded = offset
            connection.inputStream.use { input ->
                FileOutputStream(partial, append).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        downloaded += count
                        onProgress(DownloadProgress(asset.fileName, downloaded, asset.sizeBytes))
                        check(downloaded <= asset.sizeBytes) {
                            partial.delete()
                            "حجم دانلود بیش از مقدار اعلام‌شده است."
                        }
                    }
                    output.fd.sync()
                }
            }
        } catch (e: Exception) {
            if (e !is kotlinx.coroutines.CancellationException) partial.delete()
            throw e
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
