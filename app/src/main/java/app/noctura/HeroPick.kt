// Ce titlu ajunge în posterul mare de pe Acasă, ca pe desktop (`hero_pick.rs`):
// unul dintre primele trei din fiecare rând, ales la întâmplare la fiecare
// încărcare, ca Acasă să nu înceapă mereu cu același film. Deasupra lui scrie
// rândul din care vine; dacă omul l-a început deja, și unde a rămas.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Resume
import uniffi.noctura_mobile.Row

/// `from` e numele rândului, deja tradus; `started`, unde a rămas, dacă a început.
class HeroPick(val card: Card, val from: String, val started: Resume?)

/// Din fiecare rând, doar primele câteva: mai jos nu le vede nimeni oricum.
/// `started` se pune separat (`HomeScreen`): „Continuă vizionarea” vine mai târziu.
fun heroOf(rows: List<Row>): HeroPick? {
    val candidates = rows.flatMap { row -> row.cards.take(3).map { row to it } }.distinctBy { it.second.id }
    val (row, card) = candidates.randomOrNull() ?: return null
    return HeroPick(card, coreText(row.title), null)
}

@Composable
fun HeroKicker(from: String) {
    if (from.isEmpty()) return
    Text(
        from.uppercase(), color = Noctura.TextOnArt.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(bottom = 4.dp),
    )
}

/// Bara „Ai rămas la”, ca în „Continuă vizionarea”: cât s-a văzut și cât mai e.
@Composable
fun HeroStopped(resume: Resume) {
    Column(Modifier.fillMaxWidth(0.8f).padding(top = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.25f))) {
            Box(Modifier.fillMaxWidth(resume.done).fillMaxHeight().background(Noctura.Accent))
        }
        Text(text(R.string.you_stopped_at, resumeLabel(resume)), color = Noctura.TextOnArt, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
    }
}
