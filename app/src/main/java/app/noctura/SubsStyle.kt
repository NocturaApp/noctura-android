// Aspectul subtitrărilor (`SubsLook.kt`) dat lui mpv, opțiune cu opțiune, ca pe
// desktop (`player_mpv_subs.rs` și `player_mpv_subs_pro.rs`).
package app.noctura

import dev.jdtech.mpv.MPVLib

fun styleSubtitles(look: SubLook) {
    // Fără nume, libass ia `subfont.ttf`, fontul telefonului (`MpvFont.kt`).
    set("sub-font", look.font.ifEmpty { "sans-serif" })
    set("sub-scale", "%.2f".format(java.util.Locale.ROOT, look.scale))
    set("sub-bold", yes(look.bold))
    set("sub-italic", yes(look.italic))
    set("sub-color", mpvColor(look.text))
    set("sub-border-size", "%.1f".format(java.util.Locale.ROOT, look.outlineSize))
    set("sub-border-color", mpvColor(look.outline))
    set("sub-shadow-offset", "%.1f".format(java.util.Locale.ROOT, look.shadowSize))
    // În mpv umbra și caseta au aceeași culoare (`sub-back-color`): o primește
    // cea care se vede, după felul ales.
    set("sub-border-style", if (look.boxed) "background-box" else "outline-and-shadow")
    set("sub-back-color", mpvColor(if (look.boxed) look.back else look.shadow))
    // 100 e marginea de jos a imaginii; mai puțin urcă textul.
    set("sub-pos", "%.0f".format(java.util.Locale.ROOT, 100f - look.lift))
    // Fișierele .ass (și .vtt, pe care mpv le face .ass) își aduc locul și stilul
    // lor, des sus pe ecran; fără `force` alegerea din Setări nu le schimbă.
    set("sub-ass-override", "force")
}

private fun set(name: String, value: String) = MPVLib.setPropertyString(name, value)

private fun yes(on: Boolean) = if (on) "yes" else "no"

private fun mpvColor(argb: Int) = "#%08X".format(argb)
