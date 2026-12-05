// Cum arată subtitrările, într-un singur loc: din alegerile simple sau din modul
// Pro iese același „aspect”, pe care îl folosesc și playerul (`SubsStyle.kt`) și
// proba din Setări (`SubsPreview.kt`). Așa proba nu poate minți despre film.
package app.noctura

import uniffi.noctura_mobile.Prefs
import uniffi.noctura_mobile.SubPro

/// Culorile sunt ARGB, ca în Android; mpv le vrea la fel, scrise „#AARRGGBB”.
class SubLook(
    val font: String,
    val bold: Boolean,
    val italic: Boolean,
    val text: Int,
    val outline: Int,
    val outlineSize: Float,
    val shadow: Int,
    val shadowSize: Float,
    val boxed: Boolean,
    val back: Int,
    /// 1 e mărimea obișnuită a mpv.
    val scale: Float,
    /// Cât urcă textul, în procente din înălțimea imaginii.
    val lift: Float,
)

/// Mărimile simple: mică, normală, mare, foarte mare (ca pe desktop).
private val SCALES = listOf(0.75f, 1f, 1.3f, 1.7f)
private val COLORS = listOf(0xFFFFFFu, 0xFFE14Du)
/// „Mai sus” lasă loc comenzilor de jos ale playerului.
private val LIFTS = listOf(0f, 12f)

fun subLook(prefs: Prefs): SubLook {
    val pro = prefs.subPro
    if (pro.on) return proLook(pro)
    return SubLook(
        font = "", bold = false, italic = false,
        text = argb(COLORS.getOrElse(prefs.subColor.toInt()) { 0xFFFFFFu }, 100f),
        outline = argb(0u, 100f), outlineSize = 3f,
        shadow = argb(0u, 100f), shadowSize = 0f,
        boxed = prefs.subBox, back = argb(0u, 60f),
        scale = SCALES.getOrElse(prefs.subSize.toInt()) { 1f },
        lift = LIFTS.getOrElse(prefs.subPlace.toInt()) { 0f },
    )
}

private fun proLook(pro: SubPro) = SubLook(
    font = pro.font, bold = pro.bold, italic = pro.italic,
    text = argb(pro.text, pro.textOpacity),
    outline = argb(pro.outline, 100f), outlineSize = pro.outlineSize,
    shadow = argb(pro.shadow, 100f), shadowSize = pro.shadowSize,
    boxed = pro.boxed, back = argb(pro.back, pro.backOpacity),
    scale = pro.size / 100f, lift = pro.lift,
)

/// RGB plus transparența în procente → ARGB.
fun argb(rgb: UInt, opacity: Float): Int {
    val alpha = (opacity.coerceIn(0f, 100f) / 100f * 255f).toInt()
    return (alpha shl 24) or (rgb.toInt() and 0xFFFFFF)
}
