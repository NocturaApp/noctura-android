// Corpul paginii unui titlu: descrierea, distribuția și regia, apoi, la
// seriale, episoadele. Butonul „Redă” stă deasupra tuturor. Mesajul de eroare stă tot aici, în locul corpului.
package app.noctura

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Details
import uniffi.noctura_mobile.Resume

fun LazyListScope.titleBody(details: Details, resume: Resume?, onPlay: (PlayRequest) -> Unit) {
    item { PlayButton(details, resume, onPlay) }
    item { About(details) }
    if (details.episodes.isNotEmpty()) {
        item {
            Episodes(details.episodes, onPick = { episode ->
                onPlay(PlayRequest(details.kind, episode.id, details.name, episode.season.toInt(), episode.number.toInt(), details.poster))
            })
        }
    }
}

@Composable
private fun About(details: Details) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        details.description?.let {
            Text(it, color = Noctura.Text, fontSize = 15.sp, lineHeight = 22.sp)
        }
        // Ca pe Netflix: primii trei actori ajung ca să recunoști filmul.
        if (details.cast.isNotEmpty()) {
            People("Cu", details.cast.take(3))
        }
        if (details.directors.isNotEmpty()) {
            People("Regia", details.directors)
        }
        if (details.genres.isNotEmpty()) {
            People("Genuri", details.genres)
        }
    }
}

@Composable
private fun People(label: String, names: List<String>) {
    Text(
        "$label: ${names.joinToString(", ")}",
        color = Noctura.TextMuted,
        fontSize = 13.sp,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
fun TitleFailed(onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "Nu am putut încărca detaliile. Verifică dacă ai internet.",
            color = Noctura.TextMuted,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Noctura.Accent),
            modifier = Modifier.padding(top = 16.dp),
        ) {
            Text("Încearcă din nou", color = Noctura.Text)
        }
    }
}
