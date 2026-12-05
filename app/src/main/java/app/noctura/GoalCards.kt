// Cele două alegeri pentru „Redă”, ca pe desktop (`goal_cards.rs` acolo): pornire
// rapidă cu copii WEB sau cea mai bună imagine, fiecare cu ce câștigă omul (bifă
// verde) și ce pierde (semn galben) scrise pe card. Aceleași carduri stau la
// configurare și în Setări → Redare, ca omul să le recunoască. Ordinea o face
// nucleul (`source_goal.rs`).
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Prefs

private class Goal(val title: Int, val tag: Int?, val pros: List<Int>, val cons: List<Int>)

/// În ordinea din `Prefs.goal`.
private val GOALS = listOf(
    Goal(R.string.goal_streaming, R.string.goal_recommended,
        listOf(R.string.goal_streaming_pro1, R.string.goal_streaming_pro2),
        listOf(R.string.goal_streaming_con1, R.string.goal_streaming_con2)),
    Goal(R.string.goal_picture, null,
        listOf(R.string.goal_picture_pro1, R.string.goal_picture_pro2),
        listOf(R.string.goal_picture_con1, R.string.goal_picture_con2)),
)

/// `fill`: în Setări cardurile stau pe o secțiune de culoarea lor, deci iau fundalul paginii.
@Composable
fun GoalCards(prefs: Prefs, fill: Color = Noctura.Surface, onSave: (Prefs) -> Unit) {
    GOALS.forEachIndexed { index, goal ->
        GoalCard(goal, prefs.goal == index.toUInt(), fill) { onSave(prefs.copy(goal = index.toUInt())) }
    }
}

fun goalName(goal: UInt): String = text(GOALS.getOrElse(goal.toInt()) { GOALS[0] }.title)

@Composable
private fun GoalCard(goal: Goal, lit: Boolean, fill: Color, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val edge = if (lit) Noctura.Accent else Color.Transparent
    Column(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).border(2.dp, edge, shape)
            .background(fill, shape).clickable(onClick = onClick).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(goal.title), color = Noctura.Text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            goal.tag?.let { Tag(stringResource(it)) }
        }
        for (pro in goal.pros) Line(Icons.Filled.Check, Noctura.Safe, stringResource(pro))
        for (con in goal.cons) Line(Icons.Filled.Warning, Noctura.Warn, stringResource(con))
    }
}

@Composable
private fun Tag(label: String) {
    Text(label, color = Noctura.Accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.background(Noctura.Accent.copy(alpha = 0.15f), RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 2.dp))
}

@Composable
private fun Line(icon: ImageVector, tint: Color, about: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.padding(top = 2.dp).size(15.dp))
        Text(about, color = Noctura.TextMuted, fontSize = 14.sp, lineHeight = 20.sp)
    }
}
