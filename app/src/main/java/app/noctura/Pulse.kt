// Stratul care pulsează peste o poză încă pe drum, ca pe desktop. Toate
// straturile pulsează în același ritm, după ceasul cadrelor: fiecare cu ceasul
// lui ar clipi în valuri pe un rând de postere.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.PI
import kotlin.math.cos
import androidx.compose.runtime.getValue

/// O pulsație întreagă, în milisecunde; aceeași ca `PERIOD` din `skeleton.rs`.
private const val PERIOD = 1600L

@Composable
fun Pulse(modifier: Modifier = Modifier) {
    // Timpul cadrului e același pentru toate posterele desenate în el.
    val now by produceState(0L) { while (true) withFrameMillis { value = it } }
    Box(
        modifier
            .graphicsLayer { alpha = wave(now) }
            .background(Noctura.Skeleton),
    )
}

/// De la 0 la 1 și înapoi, lin, ca `wave()` de pe desktop.
private fun wave(now: Long): Float {
    val phase = (now % PERIOD).toFloat() / PERIOD
    return (0.5 - 0.5 * cos(phase * 2 * PI)).toFloat()
}
