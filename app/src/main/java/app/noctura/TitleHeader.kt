// Capul paginii unui titlu: fundalul lat care se stinge în culoarea paginii,
// butonul „înapoi” peste el, apoi sigla titlului (sau numele, dacă nu are) și
// rândul cu anul, durata și nota.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Details

@Composable
fun TitleHeader(card: Card, details: Details?, onBack: () -> Unit) {
    // Fundalul lat dacă există; altfel posterul, tăiat, e mai bun decât nimic.
    val image = details?.background ?: bigPoster(card.poster)
    val fade = Brush.verticalGradient(listOf(Color.Transparent, Noctura.Bg))
    Column {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 10f).background(Noctura.Surface)) {
            AsyncImage(
                model = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(Modifier.matchParentSize().background(fade))
            BackButton(onBack)
        }
        TitleName(card.name, details?.logo)
        if (details != null) {
            TitleFacts(details)
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    IconButton(
        onClick = onBack,
        modifier = Modifier
            .statusBarsPadding()
            .padding(8.dp)
            .size(40.dp)
            .clip(CircleShape)
            .background(Noctura.Bg.copy(alpha = 0.6f)),
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Înapoi", tint = Noctura.Text)
    }
}

/// Sigla arată ca pe afiș; numele scris rămâne pentru titlurile fără siglă.
@Composable
private fun TitleName(name: String, logo: String?) {
    val modifier = Modifier.padding(horizontal = 16.dp).padding(top = 4.dp)
    if (logo != null) {
        AsyncImage(
            model = logo,
            contentDescription = name,
            contentScale = ContentScale.Fit,
            alignment = Alignment.CenterStart,
            modifier = modifier.fillMaxWidth(0.7f).height(72.dp),
        )
    } else {
        Text(name, color = Noctura.Text, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = modifier)
    }
}
