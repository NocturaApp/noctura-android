// Setări → Stocare, ca pe desktop (`settings_storage.rs` acolo): cât ocupă
// filmele și cât e liber, ce rămâne pe telefon după un film (nimic, până la o
// limită sau tot), seed-ul după terminare și golirea cache-ului. Regula o aplică
// motorul singur (`cache_policy.rs`); dedesubt, torentele de acum (DownloadsList.kt).
package app.noctura

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import uniffi.noctura_mobile.Prefs

/// Modurile, în ordinea din `Prefs.cache`, cu titlul și explicația lor.
private val MODES = listOf(
    R.string.cache_after_watch to R.string.cache_after_watch_note,
    R.string.cache_limit to R.string.cache_limit_note,
    R.string.cache_keep_all to R.string.cache_keep_all_note,
)
private val LIMITS = listOf(5u, 10u, 20u, 50u)

@Composable
fun StorageSection(state: SettingsState, onSave: (Prefs) -> Unit, onClear: () -> Unit) {
    val context = LocalContext.current
    SectionCard(stringResource(R.string.storage)) {
        val size = state.filmsSize?.let { Formatter.formatShortFileSize(context, it.toLong()) } ?: "…"
        val free = Formatter.formatShortFileSize(context, context.cacheDir.usableSpace)
        Text(stringResource(R.string.films_on_phone_free, size, free), color = Noctura.Text)
        state.prefs?.let { prefs -> CacheChoices(prefs, onSave) }
        SmallButton(stringResource(R.string.clear_cache), busy = state.clearing, onClick = onClear)
        SettingsNoteText(stringResource(R.string.storage_note))
        DownloadsList()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CacheChoices(prefs: Prefs, onSave: (Prefs) -> Unit) {
    ChoiceLabel(stringResource(R.string.cache_after_film))
    val names = MODES.map { stringResource(it.first) }
    // Pe rânduri, nu într-un rând care se derulează: trei moduri încap toate la vedere.
    FlowRow(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        names.forEachIndexed { index, name ->
            Chip(name, lit = prefs.cache == index.toUInt()) { onSave(prefs.copy(cache = index.toUInt())) }
        }
    }
    val note = MODES.getOrNull(prefs.cache.toInt())?.second ?: R.string.cache_limit_note
    SettingsNoteText(stringResource(note))
    if (prefs.cache == 1u) {
        ChoiceLabel(stringResource(R.string.cache_limit_size))
        ChoiceChips(LIMITS, { "$it GB" }, prefs.cacheLimit) { onSave(prefs.copy(cacheLimit = it)) }
    }
    SwitchRow(stringResource(R.string.seed_after), prefs.seed) { onSave(prefs.copy(seed = it)) }
    SettingsNoteText(stringResource(R.string.seed_after_note))
}
