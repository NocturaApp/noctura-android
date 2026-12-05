// „Altă sursă”, ca pe desktop (`details_streams.rs`): lista întreagă a
// variantelor de la add-on-uri, într-o foaie care urcă de jos. Deasupra,
// pastilele de calitate („Toate · 58”, „1080p · 25”), ca omul care vrea 1080p
// să nu caute printre zeci de fișiere 4K. O atingere pornește varianta aceea.
// Din player, când sursa de acum s-a împotmolit, sus apare un rând galben.
package app.noctura

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Source
import uniffi.noctura_mobile.findSources
import uniffi.noctura_mobile.rememberSource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceSheet(request: PlayRequest, stalled: Boolean, onDismiss: () -> Unit, onPlay: (PlayRequest) -> Unit) {
    // `null` cât timp add-on-urile caută.
    var sources by remember { mutableStateOf<List<Source>?>(null) }
    var shown by remember { mutableStateOf(0u) }
    LaunchedEffect(request.id) { sources = withContext(Dispatchers.IO) { findSources(request.kind, request.id) } }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Noctura.Surface) {
        HideSheetStatusBar()
        Text(stringResource(R.string.other_source), color = Noctura.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, bottom = 8.dp))
        // Ca pe desktop (player_sources_menu.rs): omul află de ce ar schimba sursa.
        if (stalled) Text(stringResource(R.string.source_stalled), color = Noctura.Warn, fontSize = 14.sp, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp))
        val found = sources
        when {
            found == null -> Waiting()
            found.isEmpty() -> Text(stringResource(R.string.no_versions), color = Noctura.TextMuted, modifier = Modifier.padding(16.dp))
            else -> {
                QualityChips(found, shown, onPick = { shown = it })
                LazyColumn {
                    items(found.filter { shown == 0u || qualityStep(it.quality) == shown }) { source ->
                        SourceRow(source) {
                            remember(request, source, found)
                            onPlay(request.copy(link = source.link))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Waiting() {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Noctura.Accent)
        Text(stringResource(R.string.looking_for_versions), color = Noctura.TextMuted, modifier = Modifier.padding(top = 72.dp))
    }
}

/// Ținută minte pentru data viitoare, ca pe desktop. Sursa pe care „Redă” ar alege-o
/// oricum nu e o alegere: altfel titlul ar rămâne legat de ea și când apare una mai bună.
private fun remember(request: PlayRequest, picked: Source, found: List<Source>) {
    val best = found.firstOrNull { !it.chosen }
    val key = if (picked.key == best?.key) null else picked.key
    Thread { rememberSource(request.id, key) }.start()
}
