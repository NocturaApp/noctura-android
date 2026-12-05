// Setări → Redare, ca pe desktop: calitatea căutată întâi de „Redă” și ce contează mai mult (`GoalCards.kt`). Se salvează
// pe loc, fără buton „Salvează”; playerul o citește la fiecare film. Subtitrările
// au secțiunea lor (`SubsSection.kt`).
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import uniffi.noctura_mobile.Prefs

/// Înălțimile din „Calitatea imaginii”; 0 e „Automată”.
private val QUALITIES = listOf(0u, 2160u, 1080u, 720u)

/// Limbile aplicației, ca subtitrarea să poată porni în oricare dintre ele.
val APP_LANGUAGES = listOf("ro", "en", "es", "fr", "de", "pt", "ru", "zh", "ja", "hi", "bn", "ar", "ur", "id")

@Composable
fun PlaybackSection(prefs: Prefs, onChange: (Prefs) -> Unit) {
    SectionCard(stringResource(R.string.playback)) {
        ChoiceLabel(stringResource(R.string.picture_quality))
        ChoiceChips(QUALITIES, { if (it == 0u) text(R.string.quality_auto) else qualityName(it) }, prefs.quality) { onChange(prefs.copy(quality = it)) }
        SettingsNoteText(stringResource(R.string.quality_note))
        ChoiceLabel(stringResource(R.string.setup_sum_goal))
        GoalCards(prefs, Noctura.Bg, onChange)
    }
    SubsSection(prefs, onChange)
}
