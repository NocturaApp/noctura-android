// Atingerile de pe film, ca la YouTube și Netflix: o atingere arată sau ascunde
// butoanele, două atingeri pe jumătatea stângă dau 10 secunde înapoi, pe cea
// dreaptă 10 înainte. Un semn scurt pe partea aceea arată că s-a sărit.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay

const val SEEK_SECONDS = 10

suspend fun PointerInputScope.detectPlayerTaps(onTap: () -> Unit, onSeek: (Int) -> Unit) {
    detectTapGestures(
        onTap = { onTap() },
        onDoubleTap = { at -> onSeek(if (at.x < size.width / 2) -SEEK_SECONDS else SEEK_SECONDS) },
    )
}

/// `seconds` e -10 sau +10; `count` crește la fiecare salt, ca semnul să
/// rămână pe ecran cât omul tot atinge de două ori.
@Composable
fun BoxScope.SeekFlash(seconds: Int, count: Int, onGone: () -> Unit) {
    LaunchedEffect(count) {
        delay(700)
        onGone()
    }
    val side = if (seconds < 0) Alignment.CenterStart else Alignment.CenterEnd
    val label = if (seconds < 0) "« ${-seconds} s" else "${seconds} s »"
    Box(
        // Deasupra stratului întunecat al butoanelor, ca să se vadă la fel de clar.
        Modifier.align(side).zIndex(1f).padding(horizontal = 56.dp)
            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(label, color = Noctura.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
