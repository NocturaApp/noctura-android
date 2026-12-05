// Subtitrările: preferințele din Setări (limbă, mărime, fundal) date lui mpv,
// și fișierele de la add-on-uri (OpenSubtitles și altele). Un fișier se
// descarcă abia când e ales: un film popular are sute, iar mpv le-ar descărca
// pe toate înainte să meargă mai departe.
package app.noctura

import dev.jdtech.mpv.MPVLib
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Prefs
import uniffi.noctura_mobile.SubtitleFile
import uniffi.noctura_mobile.findSubtitles

/// Mărimea literelor: mică, normală, mare.
private val SCALES = listOf(0.8, 1.0, 1.3)

fun applySubtitlePrefs(prefs: Prefs) {
    // mpv alege singur o subtitrare din film în limba aceasta, în orice cod ar fi scrisă.
    if (prefs.subLang.isNotEmpty()) {
        MPVLib.setPropertyString("slang", "${prefs.subLang},${Locale(prefs.subLang).isO3Language}")
    }
    MPVLib.setPropertyDouble("sub-scale", SCALES.getOrElse(prefs.subSize.toInt()) { 1.0 })
    MPVLib.setPropertyString("sub-border-style", if (prefs.subBox) "background-box" else "outline-and-shadow")
    MPVLib.setPropertyString("sub-back-color", "#99000000")
    // Ca pe desktop: jos pe imagine, cu stilul nostru, oricum ar fi scris fișierul.
    // Fișierele .ass (și .vtt, pe care mpv le face .ass) își aduc locul lor, des
    // sus pe ecran, iar fără `force` mărimea și fundalul din Setări nu le schimbă.
    MPVLib.setPropertyString("sub-pos", "100")
    MPVLib.setPropertyString("sub-ass-override", "force")
}

/// Caută subtitrările; dacă filmul nu are una în limba aleasă, o pornește pe prima găsită.
suspend fun findFilmSubtitles(request: PlayRequest, mpv: Mpv, state: PlayerState, prefs: Prefs) {
    val files = withContext(Dispatchers.IO) { findSubtitles(request.kind, request.id) }
    state.subtitles = files
    // mpv primește subtitrări doar după ce a deschis filmul.
    while (!mpv.loaded) delay(500)
    // O subtitrare din film pornită singură (des engleza) nu oprește limba aleasă.
    if (prefs.subLang.isEmpty() || subtitleOn(prefs.subLang)) return
    val wanted = files.firstOrNull { it.lang == prefs.subLang } ?: return
    withContext(Dispatchers.IO) { addSubtitle(wanted) }
    state.added.add(wanted.url)
}

/// Merge deja o subtitrare în limba aleasă? mpv o poate scrie „ro”, „ron” sau „rum”.
private fun subtitleOn(lang: String): Boolean {
    val current = MPVLib.getPropertyString("current-tracks/sub/lang") ?: return false
    return current == lang || current == Locale(lang).isO3Language || current == "rum" && lang == "ro"
}

/// Descarcă fișierul și îl pornește; în listă apare apoi ca pistă a filmului.
fun addSubtitle(file: SubtitleFile) {
    MPVLib.command(arrayOf("sub-add", file.url, "select", file.addon, file.lang))
}
