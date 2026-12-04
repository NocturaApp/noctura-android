// Butoanele mari, ca pe desktop și pe Netflix: alb cu text negru pentru acțiunea
// principală („Redă”), gri translucid pentru cea de alături („Detalii”).
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WideButton(
    label: String,
    light: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = if (light) Icons.Filled.PlayArrow else Icons.Outlined.Info,
    onClick: () -> Unit,
) {
    val back = if (light) Color.White else Color.White.copy(alpha = 0.22f)
    val front = if (light) Color.Black else Color.White
    Row(
        modifier.height(42.dp).clip(RoundedCornerShape(6.dp)).background(back).clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = front, modifier = Modifier.padding(end = 6.dp).size(22.dp))
        }
        Text(label, color = front, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
