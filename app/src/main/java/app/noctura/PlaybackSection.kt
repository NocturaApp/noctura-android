// Setări → Redare și Subtitrări, ca pe desktop: calitatea căutată întâi de
// „Redă” și cum arată subtitrările. Se salvează pe loc, fără buton „Salvează”;
// playerul le citește la fiecare film.
package app.noctura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import uniffi.noctura_mobile.Prefs

/// Înălțimile din „Calitatea imaginii”; 0 e „Automată”.
private val QUALITIES = listOf(0u, 2160u, 1080u, 720u)

/// Limbile aplicației, ca subtitrarea să poată porni în oricare dintre ele.
val APP_LANGUAGES = listOf("ro", "en", "es", "fr", "de", "pt", "ru", "zh", "ja", "hi", "bn", "ar", "ur", "id")

@Composable
fun PlaybackSection(prefs: Prefs, onChange: (Prefs) -> Unit) {
    SectionCard(stringResource(R.string.playback)) {
        Label(stringResource(R.string.picture_quality))
        Chips(QUALITIES, { if (it == 0u) text(R.string.quality_auto) else qualityName(it) }, prefs.quality) { onChange(prefs.copy(quality = it)) }
        SettingsNoteText(stringResource(R.string.quality_note))
    }
    SectionCard(stringResource(R.string.subtitles)) {
        Label(stringResource(R.string.sub_language))
        Chips(listOf("") + APP_LANGUAGES, { if (it.isEmpty()) text(R.string.subs_off) else languageName(it) }, prefs.subLang) { onChange(prefs.copy(subLang = it)) }
        Label(stringResource(R.string.size))
        val sizes = listOf(text(R.string.small), text(R.string.normal), text(R.string.large))
        Chips(listOf(0u, 1u, 2u), { sizes[it.toInt()] }, prefs.subSize) { onChange(prefs.copy(subSize = it)) }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.background), color = Noctura.Text, modifier = Modifier.weight(1f))
            Switch(
                checked = prefs.subBox,
                onCheckedChange = { onChange(prefs.copy(subBox = it)) },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Noctura.Accent),
            )
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(text, color = Noctura.TextMuted, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun <T> Chips(values: List<T>, name: (T) -> String, chosen: T, onPick: (T) -> Unit) {
    LazyRow(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(values) { value -> Chip(name(value), lit = value == chosen) { onPick(value) } }
    }
}
