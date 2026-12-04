// „Continuă vizionarea” pe Acasă, ca pe Netflix pe telefon: posterul cu un
// buton de redare în mijloc, episodul și minutele rămase dedesubt și bara
// coral cu cât s-a văzut. O atingere pornește filmul de unde a rămas.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Resume

@Composable
fun ContinueRow(started: List<Resume>, onPlay: (Resume) -> Unit) {
    Column(Modifier.padding(top = 18.dp)) {
        RowTitle(stringResource(R.string.continue_watching))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(started) { resume -> ResumeCard(resume, onPlay) }
        }
    }
}

@Composable
private fun ResumeCard(resume: Resume, onPlay: (Resume) -> Unit) {
    Column(Modifier.width(110.dp).clip(RoundedCornerShape(6.dp)).background(Noctura.Surface).clickable { onPlay(resume) }) {
        Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
            Artwork(resume.poster, resume.name, Modifier.matchParentSize())
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.55f))
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.play), tint = Color.White)
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.25f))) {
            Box(Modifier.fillMaxWidth(resume.done).fillMaxHeight().background(Noctura.Accent))
        }
        Text(resumeLabel(resume), color = Noctura.TextMuted, fontSize = 12.sp, maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
    }
}

/// „S2:E4 · 31 min” la seriale, „96 min rămase” la filme.
fun resumeLabel(resume: Resume): String {
    val season = resume.season
    val episode = resume.episode
    if (season != null && episode != null) return "S$season:E$episode · " + text(R.string.minutes, resume.minutesLeft.toInt())
    return text(R.string.minutes_left, resume.minutesLeft.toInt())
}

/// Ce primește playerul ca să continue titlul început.
fun Resume.playRequest() = PlayRequest(kind, playId, name, season?.toInt(), episode?.toInt(), poster)
