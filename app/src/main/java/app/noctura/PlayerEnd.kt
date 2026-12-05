// Ce se întâmplă la finalul filmului, ca pe desktop. La un episod cu altul după
// el: „Urmează”. La ultimul episod: „Ai terminat serialul”. La un film: playerul
// se închide. Finalul începe odată cu genericul, dacă fișierul are capitolul
// lui (chapters.rs); altfel la ultima secundă.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import uniffi.noctura_mobile.inCredits

@Composable
fun PlayerEnd(series: SeriesInPlayer?, chapters: String, mpv: Mpv, onSwitch: (PlayRequest) -> Unit, onExit: () -> Unit) {
    var cancelled by remember { mutableStateOf(false) }
    var dismissed by remember { mutableStateOf(false) }
    val credits = inCredits(chapters, mpv.position) && !mpv.ended
    val ending = mpv.ended || credits
    val next = series?.next
    PrefetchNext(next, mpv)
    when {
        series?.last == true && ending && !dismissed -> FinaleCard(series.details, credits, onExit) { dismissed = true }
        next != null && ending && !cancelled -> NextUpCard(nextLabel(next, series), onNow = { onSwitch(next) }, onCancel = { cancelled = true })
        // Un film, sau un serial fără „Urmează”: la final, înapoi la pagina titlului.
        mpv.ended && (next == null || dismissed) -> LaunchedEffect(Unit) { onExit() }
    }
}

/// „S2:E5 · Numele episodului”.
private fun nextLabel(next: PlayRequest, series: SeriesInPlayer): String {
    val episode = series.episodes.firstOrNull { it.id == next.id }
    val name = episode?.title?.takeIf { it.isNotBlank() } ?: return "S${next.season}:E${next.episode}"
    return "S${next.season}:E${next.episode} · $name"
}
