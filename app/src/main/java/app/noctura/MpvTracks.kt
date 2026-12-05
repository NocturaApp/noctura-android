// Pistele filmului (sunet și subtitrări), citite din mpv când omul deschide
// „Audio și subtitrări”. mpv le numerotează separat pe tipuri: `aid` alege
// sunetul, `sid` subtitrarea, iar „no” le oprește.
package app.noctura

import dev.jdtech.mpv.MPVLib
import java.util.Locale

data class Track(val id: Int, val type: String, val name: String, val selected: Boolean)

fun mpvTracks(): List<Track> {
    val count = MPVLib.getPropertyInt("track-list/count") ?: 0
    val tracks = mutableListOf<Track>()
    for (i in 0 until count) {
        val at = "track-list/$i"
        val type = MPVLib.getPropertyString("$at/type") ?: continue
        val id = MPVLib.getPropertyInt("$at/id") ?: continue
        val name = trackName(id, MPVLib.getPropertyString("$at/lang"), MPVLib.getPropertyString("$at/title"))
        tracks.add(Track(id, type, name, MPVLib.getPropertyBoolean("$at/selected") ?: false))
    }
    return tracks
}

/// `id` null oprește pista (subtitrările, de obicei).
fun selectTrack(type: String, id: Int?) {
    val property = if (type == "audio") "aid" else "sid"
    MPVLib.setPropertyString(property, id?.toString() ?: "no")
}

/// „Română · OpenSubtitles”, „English · Commentary”; fără nimic, „Pista 2”.
fun trackName(id: Int, lang: String?, title: String?): String {
    val parts = mutableListOf<String>()
    if (!lang.isNullOrBlank()) parts.add(languageName(lang))
    if (!title.isNullOrBlank()) parts.add(title)
    if (parts.isEmpty()) return text(R.string.track, id.toString())
    return parts.joinToString(" · ")
}

/// „ro”, „ron” sau „rum” devin „Română”, în limba aplicației.
fun languageName(code: String): String {
    val name = Locale.forLanguageTag(code).getDisplayLanguage(Locale.getDefault())
    if (name.isBlank() || name == code) return code
    return name.replaceFirstChar { it.titlecase(Locale.getDefault()) }
}
