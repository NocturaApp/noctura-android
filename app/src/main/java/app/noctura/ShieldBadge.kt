// Insigna din bara de sus a playerului, ca pe desktop (player_shield.rs): verde
// „Protejat” cu VPN sau proxy, galben „Neprotejat” fără. Cine a ales drumul
// direct vede așa, la fiecare film, că adresa lui e la vedere.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Safe = Color(0xFF6BD49A)

@Composable
fun ShieldBadge(shielded: Boolean) {
    val color = if (shielded) Safe else Noctura.Warn
    val label = stringResource(if (shielded) R.string.protected_on else R.string.protected_off)
    Text(
        label, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 8.dp).background(color.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}
