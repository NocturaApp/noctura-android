// Butonul „Redă” de pe pagina titlului: alb, pe toată lățimea, ca pe Netflix
// pe telefon. Un titlu început devine „Continuă”, cu bara de progres și
// minutele rămase dedesubt; la seriale pornește episodul la care ai rămas.
// Dedesubt, „Altă sursă” deschide lista variantelor pentru ce ar porni „Redă”.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Details
import uniffi.noctura_mobile.Resume

@Composable
fun PlayButton(details: Details, resume: Resume?, onPlay: (PlayRequest) -> Unit, onChoose: (PlayRequest) -> Unit) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp)) {
        Play(details, resume, onPlay)
        val next = resume?.playRequest() ?: firstRequest(details)
        WideButton(stringResource(R.string.other_source), light = false, Modifier.fillMaxWidth().padding(top = 8.dp), icon = null) { onChoose(next) }
    }
}

@Composable
private fun Play(details: Details, resume: Resume?, onPlay: (PlayRequest) -> Unit) {
    Column {
        if (resume != null) {
            val season = resume.season
            val episode = resume.episode
            val label = if (season != null && episode != null) {
                stringResource(R.string.continue_episode, season.toInt(), episode.toInt())
            } else {
                stringResource(R.string.resume)
            }
            WideButton(label, light = true, Modifier.fillMaxWidth()) { onPlay(resume.playRequest()) }
            Left(resume)
        } else {
            val first = details.episodes.firstOrNull()
            val label = if (first == null) stringResource(R.string.play) else stringResource(R.string.play_episode, first.season.toInt(), first.number.toInt())
            WideButton(label, light = true, Modifier.fillMaxWidth()) { onPlay(firstRequest(details)) }
        }
    }
}

/// Bara subțire cu cât s-a văzut și minutele rămase, ca sub „Resume” pe Netflix.
@Composable
private fun Left(resume: Resume) {
    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(3.dp).background(Color.White.copy(alpha = 0.25f))) {
            Box(Modifier.fillMaxWidth(resume.done).fillMaxHeight().background(Noctura.Accent))
        }
        Text(stringResource(R.string.minutes_left, resume.minutesLeft.toInt()), color = Noctura.TextMuted, fontSize = 12.sp, modifier = Modifier.padding(start = 10.dp))
    }
}

private fun firstRequest(details: Details): PlayRequest {
    val first = details.episodes.firstOrNull()
        ?: return PlayRequest(details.kind, details.id, details.name, poster = details.poster)
    return PlayRequest(details.kind, first.id, details.name, first.season.toInt(), first.number.toInt(), details.poster)
}
