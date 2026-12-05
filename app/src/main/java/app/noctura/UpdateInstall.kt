// Descarcă APK-ul nou în cache și îl dă instalatorului Android. Instalatorul
// arată el întrebarea „Actualizezi aplicația?” și, prima dată, cere voie să
// instaleze aplicații din Noctura; APK-ul e semnat cu aceeași cheie, deci
// setările și profilurile rămân.
package app.noctura

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.net.URL
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

/// Locul APK-ului descărcat; res/xml/updates.xml îl arată instalatorului.
fun updateFile(context: Context): File = File(context.cacheDir, "updates/noctura-android.apk")

/// `onProgress(descărcat, total)` în octeți; totalul e 0 când GitHub nu-l spune.
suspend fun download(url: String, file: File, onProgress: (Long, Long) -> Unit) {
    file.parentFile?.mkdirs()
    val connection = URL(url).openConnection()
    val total = connection.contentLengthLong.coerceAtLeast(0)
    connection.getInputStream().use { input ->
        file.outputStream().use { output ->
            val buffer = ByteArray(64 * 1024)
            var done = 0L
            while (true) {
                // „Închide” oprește descărcarea între două bucăți.
                coroutineContext.ensureActive()
                val read = input.read(buffer)
                if (read < 0) break
                output.write(buffer, 0, read)
                done += read
                onProgress(done, total)
            }
        }
    }
}

fun install(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, "application/vnd.android.package-archive")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}
