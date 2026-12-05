// Un rând din „Altă sursă”, ca pe desktop (`details_stream_row.rs`): calitatea
// ca etichetă și numele fișierului, apoi seederii, mărimea și add-on-ul mărunt
// dedesubt, cu steagurile limbilor. Filmările din sală și dublajele străine se
// văd, dar estompat; sursa aleasă data trecută are „Aleasă de tine” cu verde.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Source

@Composable
fun SourceRow(source: Source, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).alpha(if (source.cam || source.foreign) 0.45f else 1f)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            qualityName(source.quality), color = Noctura.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            modifier = Modifier.width(52.dp).clip(RoundedCornerShape(4.dp)).background(Noctura.Bg).padding(vertical = 4.dp),
        )
        Column(Modifier.padding(start = 12.dp)) {
            Text(source.filename ?: source.label, color = Noctura.Text, fontSize = 14.sp, maxLines = 2)
            Text(facts(source), color = Noctura.TextMuted, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(top = 2.dp))
            if (source.chosen) Text(stringResource(R.string.chosen_by_you), color = Noctura.Safe, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

/// „120 seederi · 2.1 GB · Torrentio”: doar ce se știe.
private fun facts(source: Source): String {
    val parts = mutableListOf<String>()
    source.seeders?.let { parts.add(text(R.string.seeders, it.toString())) }
    source.size?.let { parts.add(it) }
    parts.add(source.addon)
    // Cinci steaguri încap pe rând; restul se numără, ca pe desktop.
    if (source.flags.isNotEmpty()) parts.add(source.flags.take(5).joinToString(" ") + if (source.flags.size > 5) " +${source.flags.size - 5}" else "")
    return parts.joinToString(" · ")
}
