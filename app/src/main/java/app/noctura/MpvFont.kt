// libass, care desenează subtitrările în mpv, nu găsește singur fonturile
// telefonului: pe Android nu are fontconfig, iar fără font textul nu apare
// deloc. mpv caută atunci `subfont.ttf` în folderul lui (`config-dir`), deci
// copiem acolo, o singură dată, fontul obișnuit al sistemului.
package app.noctura

import android.content.Context
import java.io.File

/// Primul care există; Roboto e pe aproape orice telefon.
private val SYSTEM_FONTS = listOf(
    "/system/fonts/Roboto-Regular.ttf",
    "/system/fonts/NotoSans-Regular.ttf",
    "/system/fonts/DroidSans.ttf",
)

fun mpvConfigDir(context: Context): String {
    val folder = File(context.filesDir, "mpv")
    folder.mkdirs()
    val font = File(folder, "subfont.ttf")
    if (!font.exists()) {
        val system = SYSTEM_FONTS.map { File(it) }.firstOrNull { it.exists() }
        system?.copyTo(font)
    }
    copySubFonts(folder)
    return folder.path
}
