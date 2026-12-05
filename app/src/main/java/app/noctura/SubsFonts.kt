// Fonturile din modul Pro. libass nu vede fonturile telefonului (`MpvFont.kt`),
// dar încarcă tot ce găsește în folderul `fonts` al mpv; copiem acolo câteva
// fonturi ale sistemului, o singură dată, și mpv le alege apoi după nume. Proba
// din Setări folosește fontul Android cel mai apropiat (`alias`).
package app.noctura

import java.io.File

class SubFont(val family: String, val alias: String, val files: List<String>)

private val ALL = listOf(
    SubFont("Noto Serif", "serif", listOf("NotoSerif-Regular.ttf", "NotoSerif-Bold.ttf", "NotoSerif-Italic.ttf", "NotoSerif-BoldItalic.ttf")),
    SubFont("Source Sans Pro", "sans-serif", listOf("SourceSansPro-Regular.ttf", "SourceSansPro-Bold.ttf", "SourceSansPro-Italic.ttf", "SourceSansPro-BoldItalic.ttf")),
    SubFont("Droid Sans Mono", "monospace", listOf("DroidSansMono.ttf")),
    SubFont("Coming Soon", "casual", listOf("ComingSoon.ttf")),
    SubFont("Dancing Script", "cursive", listOf("DancingScript-Regular.ttf")),
)

private const val SYSTEM = "/system/fonts"

/// Doar fonturile pe care le are telefonul acesta.
fun subFonts(): List<SubFont> = ALL.filter { File(SYSTEM, it.files.first()).exists() }

fun copySubFonts(mpvFolder: File) {
    val folder = File(mpvFolder, "fonts")
    folder.mkdirs()
    for (font in subFonts()) {
        for (name in font.files) {
            val from = File(SYSTEM, name)
            val to = File(folder, name)
            if (from.exists() && !to.exists()) from.copyTo(to)
        }
    }
}
