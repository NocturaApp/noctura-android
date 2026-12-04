// Butonul „Redă” de pe pagina titlului: alb, pe toată lățimea, ca pe Netflix
// pe telefon. La seriale pornește primul episod și spune care e.
package app.noctura

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Details

@Composable
fun PlayButton(details: Details, onPlay: (PlayRequest) -> Unit) {
    val first = details.episodes.firstOrNull()
    val label = if (first == null) "Redă" else "Redă S${first.season} E${first.number}"
    Button(
        onClick = { onPlay(firstRequest(details)) },
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
    ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

private fun firstRequest(details: Details): PlayRequest {
    val first = details.episodes.firstOrNull()
        ?: return PlayRequest(details.kind, details.id, details.name, poster = details.poster)
    return PlayRequest(details.kind, first.id, details.name, first.season.toInt(), first.number.toInt(), details.poster)
}
