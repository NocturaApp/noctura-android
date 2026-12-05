// Pasul „Calitatea imaginii”: ce caută „Redă” întâi (pornire rapidă sau cea mai
// bună imagine, `GoalCards.kt`) și înălțimea, cu ce câștigă și ce pierde omul la
// fiecare alegere, ca pe desktop. Se schimbă oricând din Setări → Redare.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/// Înălțimea căutată și nota ei; 0 e „Automată” (1080p pe telefon).
private val CHOICES = listOf(
    0u to R.string.setup_q_auto_note,
    2160u to R.string.setup_q_4k_note,
    1080u to R.string.setup_q_1080_note,
    720u to R.string.setup_q_720_note,
)

@Composable
fun SetupQuality(state: SettingsState) {
    SetupPage {
        SetupHeading(stringResource(R.string.picture_quality), stringResource(R.string.setup_quality_note))
        val prefs = state.prefs ?: return@SetupPage
        GoalCards(prefs) { savePrefs(state, it) }
        ChoiceLabel(stringResource(R.string.picture_height))
        for ((height, note) in CHOICES) {
            ChoiceCard(qualityLabel(height), stringResource(note), prefs.quality == height) {
                savePrefs(state, prefs.copy(quality = height))
            }
        }
    }
}

fun qualityLabel(height: UInt): String = if (height == 0u) text(R.string.quality_auto) else qualityName(height)
