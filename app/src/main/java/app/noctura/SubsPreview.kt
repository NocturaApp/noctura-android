// Proba din Setări → Subtitrări: o bucată de „film” cu o replică scrisă exact cu
// aspectul ales (`SubsLook.kt`), la scară. mpv socotește mărimile pe o imagine
// înaltă de 720 de puncte, cu literele de 55; proba face la fel pe înălțimea ei.
package app.noctura

import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uniffi.noctura_mobile.Prefs

private val HEIGHT = 180.dp
/// Un punct mpv din proba înaltă de HEIGHT.
private val UNIT = HEIGHT / 720f

@Composable
fun SubsPreview(prefs: Prefs) {
    val look = subLook(prefs)
    val scene = Brush.verticalGradient(listOf(Color(0xFF3B4A6B), Color(0xFF8A6A4F), Color(0xFF2A2320)))
    Box(Modifier.padding(vertical = 8.dp).fillMaxWidth().height(HEIGHT).clip(RoundedCornerShape(8.dp)).background(scene)) {
        val bottom = UNIT * 22f + HEIGHT * (look.lift / 100f)
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = bottom, start = 12.dp, end = 12.dp)) {
            SampleLine(look)
        }
    }
}

@Composable
private fun SampleLine(look: SubLook) {
    val line = stringResource(R.string.sub_sample)
    val px = with(LocalDensity.current) { UNIT.toPx() }
    val shadow = if (look.boxed || look.shadowSize <= 0f) null
        else Shadow(Color(look.shadow), Offset(look.shadowSize * px, look.shadowSize * px))
    val style = TextStyle(
        fontSize = with(LocalDensity.current) { (UNIT * 55f * look.scale).toSp() },
        fontFamily = family(look.font),
        fontWeight = if (look.bold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (look.italic) FontStyle.Italic else FontStyle.Normal,
        textAlign = TextAlign.Center,
        shadow = shadow,
    )
    val box = if (look.boxed) Modifier.background(Color(look.back)).padding(horizontal = 4.dp) else Modifier
    Box(box) {
        // Conturul e același text, tras cu o linie groasă, sub textul plin.
        if (!look.boxed && look.outlineSize > 0f) {
            Text(line, style = style.copy(color = Color(look.outline), drawStyle = Stroke(width = look.outlineSize * px * 2f), shadow = null))
        }
        Text(line, style = style.copy(color = Color(look.text)))
    }
}

private fun family(name: String): FontFamily {
    val alias = subFonts().find { it.family == name }?.alias ?: return FontFamily.SansSerif
    return FontFamily(Typeface.create(alias, Typeface.NORMAL))
}
