// Bucățile comune ale pașilor de configurare: punctele de sus, butoanele de jos
// („Înapoi” / „Continuă”), titlul cu nota lui, pagina care se derulează și
// cardul pentru o alegere (la adresă și la calitate).
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/// Câte un punct pentru pașii de după bun venit; cel de acum e coral.
@Composable
fun StepDots(step: Int) {
    Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.Center) {
        for (dot in 1 until SETUP_STEPS) {
            val color = if (dot == step) Noctura.Accent else Noctura.Skeleton
            Box(Modifier.padding(horizontal = 4.dp).size(8.dp).background(color, CircleShape))
        }
    }
}

@Composable
fun SetupFooter(last: Boolean, onBack: () -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        WideButton(stringResource(R.string.back), light = false, Modifier.weight(1f), icon = null, onClick = onBack)
        val label = stringResource(if (last) R.string.setup_enter else R.string.setup_continue)
        WideButton(label, light = true, Modifier.weight(1f), icon = null, onClick = onNext)
    }
}

@Composable
fun SetupHeading(title: String, note: String) {
    Text(title, color = Noctura.Text, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 24.dp))
    Text(note, color = Noctura.TextMuted, fontSize = 15.sp, modifier = Modifier.padding(top = 8.dp, bottom = 16.dp))
}

/// Un pas care se derulează, cu marginile obișnuite.
@Composable
fun SetupPage(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), content = content)
}

/// O alegere dintre mai multe: cea aleasă are contur coral. `warn` face nota
/// galbenă, pentru alegerea care lasă adresa IP la vedere.
@Composable
fun ChoiceCard(title: String, note: String, lit: Boolean, warn: Boolean = false, onClick: () -> Unit) {
    val edge = if (lit) Noctura.Accent else Color.Transparent
    val shape = RoundedCornerShape(10.dp)
    Column(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).border(2.dp, edge, shape)
            .background(Noctura.Surface, shape).clickable(onClick = onClick).padding(16.dp),
    ) {
        Text(title, color = Noctura.Text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Text(note, color = if (warn) Noctura.Warn else Noctura.TextMuted, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

/// Text centrat pe un rând întreg, pentru pagina de bun venit.
@Composable
fun CenterText(text: String, size: Int, bold: Boolean = false, color: Color = Noctura.Text) {
    Text(
        text, color = color, fontSize = size.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp), textAlign = TextAlign.Center,
    )
}
