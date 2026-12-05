// Bara de sus de pe Acasă, ca pe desktop: sigla și „Noctura” în stânga,
// avatarul profilului în dreapta, iar dedesubt pastilele Seriale și Filme.
// Stă peste fundalul posterului mare și se închide treptat cât omul derulează, ca la Netflix: o trecere bruscă de la
// transparent la plin clipea, iar textul rândurilor se vedea pe sub ceas.
package app.noctura

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Profile

/// Cât de plină e bara, de la 0 (sus de tot) la 1 (după o bucată de derulare).
fun barShade(list: LazyListState): Float {
    if (list.firstVisibleItemIndex > 0) return 1f
    return (list.firstVisibleItemScrollOffset / FULL_AFTER_PX).coerceIn(0f, 1f)
}

/// După câți pixeli derulați bara e plină.
private const val FULL_AFTER_PX = 500f

@Composable
fun HomeTopBar(profile: Profile?, shade: () -> Float, onProfile: () -> Unit, onPage: (Page) -> Unit) {
    // Umbra și plinul se desenează din `shade` la fiecare cadru, fără să refacă
    // bara: derularea rămâne lină.
    val fade = Brush.verticalGradient(listOf(Noctura.Bg.copy(alpha = 0.9f), Color.Transparent))
    Column(
        Modifier.fillMaxWidth()
            .drawBehind {
                drawRect(fade)
                drawRect(Noctura.Bg, alpha = shade())
            }
            .statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.noctura_logo), contentDescription = null, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(10.dp))
            Text("Noctura", color = Noctura.Text, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            if (profile != null) {
                Avatar(profile, 32.dp, Modifier.clickable(onClick = onProfile))
            }
        }
        // Filele Filme și Seriale de pe desktop, ca pastilele de sub sigla Netflix.
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlineChip(stringResource(R.string.series)) { onPage(Page.Series) }
            OutlineChip(stringResource(R.string.movies)) { onPage(Page.Movies) }
        }
    }
}

@Composable
private fun OutlineChip(label: String, onClick: () -> Unit) {
    Text(
        label, color = Noctura.Text, fontSize = 14.sp,
        modifier = Modifier.clip(RoundedCornerShape(16.dp)).border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 6.dp),
    )
}
