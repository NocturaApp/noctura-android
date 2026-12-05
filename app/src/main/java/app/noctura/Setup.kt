// Configurarea de la prima pornire, ca pe desktop: bun venit și limba, cum își
// ascunde omul adresa, sursele, ce-i place, cine se uită, calitatea și rezumatul.
// Fără ea, omul ajungea direct pe Acasă fără add-on-uri, iar „Redă” nu avea de
// unde porni filmul. Pasul „Stocare” de pe desktop lipsește: pe telefon nu e nimic
// de ales acolo. Fiecare alegere se salvează pe loc, ca în Setări, deci o
// configurare lăsată la jumătate nu pierde nimic.
package app.noctura

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

/// Pașii: 0 bun venit, 1 adresa, 2 surse, 3 gusturi, 4 profiluri, 5 calitate, 6 gata.
const val SETUP_STEPS = 7

@Composable
fun SetupScreen(settings: SettingsState, who: Who, server: ServerState, onDone: () -> Unit) {
    val context = LocalContext.current
    // Trece și prin repornirea ecranului de la schimbarea limbii.
    var step by rememberSaveable { mutableIntStateOf(0) }
    val taste = remember { TasteState() }
    SetupLoad(settings)
    BackHandler(enabled = step > 0) { step -= 1 }
    val next = {
        if (step < SETUP_STEPS - 1) step += 1
        else { markSetupDone(context, true); onDone() }
    }
    Column(Modifier.fillMaxSize().background(Noctura.Bg).topSafePadding().navigationBarsPadding()) {
        if (step > 0) StepDots(step)
        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            // Înainte, pasul nou vine din dreapta; înapoi, din stânga.
            transitionSpec = {
                val side = if (targetState > initialState) 1 else -1
                (slideInHorizontally { it * side / 5 } + fadeIn()) togetherWith fadeOut()
            },
            label = "setup",
        ) { shown ->
            Box(Modifier.fillMaxSize()) {
                when (shown) {
                    0 -> SetupWelcome(onStart = next)
                    1 -> SetupPrivacy(settings)
                    2 -> SetupSources(settings)
                    3 -> SetupTaste(taste)
                    4 -> SetupViewers(who, server)
                    5 -> SetupQuality(settings)
                    else -> SetupSummary(settings, taste, who)
                }
            }
        }
        if (step > 0) SetupFooter(last = step == SETUP_STEPS - 1, onBack = { step -= 1 }, onNext = next)
    }
}
