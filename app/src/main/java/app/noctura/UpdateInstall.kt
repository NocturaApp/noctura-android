// Descarcă APK-ul nou în cache și îl dă instalatorului Android. Instalatorul
// arată el întrebarea „Actualizezi aplicația?” și, prima dată, cere voie să
// instaleze aplicații din Noctura; APK-ul e semnat cu aceeași cheie, deci
// setările și profilurile rămân. Când omul dă voie, Android repornește Noctura,
// deci APK-ul descărcat rămâne pentru încercarea următoare.
package app.noctura

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.net.URL
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

/// Folderul APK-urilor descărcate; res/xml/updates.xml îl arată instalatorului.
private fun updatesFolder(context: Context): File = File(context.cacheDir, "updates")

/// APK-ul unei versiuni. Există doar întreg: se descarcă întâi în `.part`.
fun updateFile(context: Context, version: String): File =
    File(updatesFolder(context), "noctura-$version.apk")

/// Șterge APK-urile vechi (de exemplu cel deja instalat): ~90 MB fiecare.
/// `keep` e versiunea găsită acum, sau `null` când nu e nimic de instalat.
fun clearOldUpdates(context: Context, keep: String?) {
    val files = updatesFolder(context).listFiles() ?: return
    for (file in files) {
        // Și bucata `.part` a versiunii găsite rămâne: poate se descarcă acum.
        if (keep == null || !file.name.startsWith(updateFile(context, keep).name)) file.delete()
    }
}

/// `onProgress(descărcat, total)` în octeți; totalul e 0 când GitHub nu-l spune.
suspend fun download(url: String, file: File, onProgress: (Long, Long) -> Unit) {
    file.parentFile?.mkdirs()
    val part = File(file.path + ".part")
    val connection = URL(url).openConnection()
    val total = connection.contentLengthLong.coerceAtLeast(0)
    connection.getInputStream().use { input ->
        part.outputStream().use { output ->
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
    check(part.renameTo(file)) { "APK-ul descărcat nu s-a putut muta" }
}

fun install(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, "application/vnd.android.package-archive")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}
