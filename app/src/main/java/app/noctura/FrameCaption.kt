// Numele titlului scris jos pe poză, pentru titlurile de pe Internet Archive: poza
// lor e un cadru din film (`archive.org/services/img`), fără titlu pe ea, deci fără
// nume omul n-ar ști ce e. Posterele obișnuite au deja numele desenat pe ele.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun isFrame(url: String?): Boolean = url?.contains("archive.org/services/img/") == true

@Composable
fun BoxScope.FrameCaption(name: String) {
    val shade = Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)))
    Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().background(shade).padding(start = 8.dp, end = 8.dp, top = 24.dp, bottom = 8.dp)) {
        Text(name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis, lineHeight = 16.sp)
    }
}
