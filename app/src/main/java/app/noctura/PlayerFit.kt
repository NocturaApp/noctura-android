// Filmul pe tot ecranul sau întreg, cu benzi negre. Telefoanele sunt mai lungi
// decât filmele (20:9 față de 16:9 sau 2.39:1), deci întreg înseamnă benzi.
// „Pe tot ecranul” taie marginile, ca la Netflix; se schimbă cu două degete
// (depărtate umple, apropiate arată tot) sau din butonul de sus, și rămâne ales
// pentru filmele următoare.
package app.noctura

import android.content.Context
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.PointerInputScope

private const val PREFS = "noctura"
private const val FILL = "fill_screen"

fun savedFill(context: Context): Boolean =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(FILL, false)

fun saveFill(context: Context, fill: Boolean) =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(FILL, fill).apply()

/// Un gest cu două degete: cât s-au depărtat de la început până la ridicare.
/// Nu consumă atingerile, ca atingerea simplă și cea dublă să meargă mai departe.
suspend fun PointerInputScope.detectPinch(onPinch: (fill: Boolean) -> Unit) {
    awaitEachGesture {
        var zoom = 1f
        do {
            val event = awaitPointerEvent()
            if (event.changes.count { it.pressed } >= 2) zoom *= event.calculateZoom()
        } while (event.changes.any { it.pressed })
        if (zoom > 1.15f) onPinch(true)
        if (zoom < 0.87f) onPinch(false)
    }
}
