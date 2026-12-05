// Sub câmpul gol: căutările recente ale profilului și, până la șase, titluri
// populare acum, ca pe desktop. O atingere pune textul în câmp și caută. Mai jos,
// sub rezultate, câte surse au fost întrebate și câte au răspuns: dacă un add-on
// nu răspunde, omul știe de ce lipsește rândul lui.
package app.noctura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.searchHints

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchSuggest(onPick: (String) -> Unit) {
    var hints by remember { mutableStateOf(emptyList<String>()) }
    LaunchedEffect(Unit) { hints = withContext(Dispatchers.IO) { searchHints() } }
    Column(Modifier.padding(horizontal = 16.dp)) {
        SearchHint()
        if (hints.isNotEmpty()) {
            ChipsTitle(stringResource(R.string.search_try))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (hint in hints) Chip(hint, lit = false) { onPick(hint) }
            }
        }
    }
}

/// „3 din 4 surse au răspuns”; tăcut când a răspuns doar Cinemeta, singura sursă.
@Composable
fun SearchSources(asked: UInt, answered: UInt) {
    if (asked < 2u && answered == asked) return
    Text(
        stringResource(R.string.search_sources, answered.toInt(), asked.toInt()),
        color = Noctura.TextMuted, fontSize = 12.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
}
