// Bara de sus de pe Acasă, ca pe desktop: sigla și „Noctura” în stânga,
// avatarul profilului în dreapta. Stă peste fundalul posterului mare și se
// închide spre bara de stare, ca textul să se citească pe orice poster.
package app.noctura

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Profile

@Composable
fun HomeTopBar(profile: Profile?, solid: Boolean, onProfile: () -> Unit) {
    // Peste poster, o umbră care se stinge; după ce omul derulează, bara devine
    // plină, ca sigla să nu se amestece cu posterele de sub ea.
    val shade = if (solid) SolidColor(Noctura.Bg.copy(alpha = 0.95f))
    else Brush.verticalGradient(listOf(Noctura.Bg.copy(alpha = 0.9f), Color.Transparent))
    Row(
        Modifier.fillMaxWidth().background(shade).statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(R.drawable.noctura_logo), contentDescription = null, modifier = Modifier.size(30.dp))
        Spacer(Modifier.width(10.dp))
        Text("Noctura", color = Noctura.Text, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        if (profile != null) {
            Avatar(profile, 32.dp, Modifier.clickable(onClick = onProfile))
        }
    }
}
