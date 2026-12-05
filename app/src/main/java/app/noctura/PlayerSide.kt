// Panoul din dreapta playerului, același pentru viteză, episoade și detaliile
// stream-ului, ca pe desktop: filmul rămâne la vedere în stânga, iar o atingere
// pe film închide panoul. Deschis e cel mult unul (vezi PlayerPanel).
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class PlayerPanel { None, Tracks, Speed, Episodes, Stats }

val PanelBack = Color(0xF2111626)

@Composable
fun SidePanel(title: String, onClose: () -> Unit, lines: LazyListScope.() -> Unit) {
    val outside = remember { MutableInteractionSource() }
    val inside = remember { MutableInteractionSource() }
    Box(Modifier.fillMaxSize().clickable(outside, indication = null, onClick = onClose)) {
        Column(
            Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(380.dp).background(PanelBack)
                .clickable(inside, indication = null) {}.padding(start = 20.dp, end = 8.dp, top = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Noctura.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.back), tint = Noctura.Text)
                }
            }
            LazyColumn(Modifier.padding(end = 12.dp), content = lines)
        }
    }
}
