// Istoricul de vizionare, deschis din fila Profil: tot ce a pornit profilul,
// pe telefon sau pe calculator, cel mai nou primul și împărțit pe zile („Azi”,
// „Ieri”, apoi data). O atingere deschide pagina titlului.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Resume
import uniffi.noctura_mobile.watchHistory

@Composable
fun HistoryScreen(onBack: () -> Unit, onOpen: (Card) -> Unit) {
    val history = remember { mutableStateOf<List<Resume>?>(null) }
    val back = backFromPlayer()
    LaunchedEffect(back) { history.value = withContext(Dispatchers.IO) { watchHistory() } }
    Column(Modifier.fillMaxSize().background(Noctura.Bg).navigationBarsPadding()) {
        PageBar(stringResource(R.string.watch_history), onBack)
        val list = history.value ?: return@Column
        if (list.isEmpty()) {
            SettingsNote(stringResource(R.string.history_empty))
            return@Column
        }
        LazyColumn {
            // `groupBy` păstrează ordinea: zilele vin tot de la cea mai nouă.
            for ((day, watched) in list.groupBy { dayOf(it.watchedAt) }) {
                item { DayTitle(day) }
                items(watched) { entry -> HistoryRow(entry, onOpen) }
            }
        }
    }
}

@Composable
private fun DayTitle(day: LocalDate) {
    val today = LocalDate.now()
    val label = when (day) {
        today -> stringResource(R.string.today)
        today.minusDays(1) -> stringResource(R.string.yesterday)
        else -> day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
    }
    Text(label, color = Noctura.Text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 6.dp))
}

fun dayOf(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
