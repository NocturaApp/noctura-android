// Unde a rămas omul se schimbă doar în player, care e altă activitate. Ecranele
// care arată progresul (Acasă, pagina titlului) îl citesc din nou la întoarcere.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/// Playerul scrie poziția abia când se închide, adică puțin după ce ecranul de
/// dedesubt a revenit; o a doua citire după atâtea milisecunde o prinde și pe ea.
const val PLAYER_SAVES_MS = 1500L

/// Crește de fiecare dată când aplicația revine în față; bun drept cheie pentru `LaunchedEffect`.
@Composable
fun backFromPlayer(): Int {
    var back by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { back += 1 }
    return back
}
