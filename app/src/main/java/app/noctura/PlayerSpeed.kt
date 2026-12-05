// Viteza de redare, ca pe Netflix și pe desktop (player_speed.rs): 0.5× … 2×.
// Alegerea închide panoul; mpv păstrează tonul vocilor la orice viteză.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

private val SPEEDS = listOf(0.5, 0.75, 1.0, 1.25, 1.5, 2.0)

@Composable
fun SpeedPanel(mpv: Mpv, onClose: () -> Unit) {
    val normal = stringResource(R.string.speed_normal)
    SidePanel(stringResource(R.string.speed), onClose) {
        for (speed in SPEEDS) {
            item {
                val label = if (speed == 1.0) "1× ($normal)" else speedLabel(speed)
                TrackLine(label, mpv.speed == speed) { mpv.changeSpeed(speed); onClose() }
            }
        }
    }
}

/// „1.25×”, „2×”: fără zecimale de prisos.
fun speedLabel(speed: Double): String = speed.toString().removeSuffix(".0") + "×"
