// „Sari peste intro” (sau „rezumat”), ca pe Netflix și pe desktop
// (player_skip.rs): apare cât filmul e într-un capitol numit așa, chiar dacă
// celelalte butoane sunt ascunse, și sare la capitolul următor. Fără capitole cu
// astfel de nume nu apare deloc: nu ghicim unde se termină genericul.
package app.noctura

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import uniffi.noctura_mobile.skippableAt

@Composable
fun SkipButton(chapters: String, mpv: Mpv) {
    val skip = skippableAt(chapters, mpv.position) ?: return
    val label = stringResource(if (skip.recap) R.string.skip_recap else R.string.skip_intro)
    Box(Modifier.fillMaxSize().padding(end = 32.dp, bottom = 110.dp), contentAlignment = Alignment.BottomEnd) {
        OutlineButton(label) { mpv.seekTo(skip.end) }
    }
}
