// Corpul paginii unui titlu: descrierea, distribuția și regia, apoi, la
// seriale, episoadele. Butonul „Redă” stă deasupra tuturor, „Lista mea” sub
// descriere. Mesajul de eroare stă tot aici, în locul corpului.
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Details
import uniffi.noctura_mobile.Resume

fun LazyListScope.titleBody(details: Details, resume: Resume?, inList: Boolean, onList: () -> Unit, onPlay: (PlayRequest) -> Unit) {
    item { PlayButton(details, resume, onPlay) }
    item { About(details) }
    item { MyListButton(inList, onList) }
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
            People(stringResource(R.string.cast), details.cast.take(3))
        }
        if (details.directors.isNotEmpty()) {
            People(stringResource(R.string.directors), details.directors)
        }
        if (details.genres.isNotEmpty()) {
            People(stringResource(R.string.genres), details.genres)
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
            stringResource(R.string.title_failed),
            color = Noctura.TextMuted,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Noctura.Accent),
            modifier = Modifier.padding(top = 16.dp),
        ) {
            Text(stringResource(R.string.try_again), color = Noctura.Text)
        }
    }
}
