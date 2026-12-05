// Bucățile cardurilor de la finalul unui episod („Urmează”, „Ai terminat
// serialul”) și ale butonului „Sari peste intro”: fundalul închis și butoanele,
// cel principal alb, celălalt stins, ca pe desktop (player_next.rs).
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CardButton(label: String, main: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    val back = if (main) Color.White else Color.White.copy(alpha = 0.14f)
    Text(
        label, color = if (main) Color.Black else Noctura.Text, fontSize = 15.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(shape).background(back).clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 10.dp),
    )
}

/// „Sari peste intro”: chenar alb pe fundal închis, ca pe Netflix.
@Composable
fun OutlineButton(label: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Text(
        label, color = Noctura.Text, fontSize = 16.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(shape).background(PanelBack).border(1.dp, Color.White.copy(alpha = 0.7f), shape)
            .clickable(onClick = onClick).padding(horizontal = 22.dp, vertical = 12.dp),
    )
}
