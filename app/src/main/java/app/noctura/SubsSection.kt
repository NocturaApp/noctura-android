// Setări → Subtitrări, ca pe desktop: limba pornită singură, apoi cum arată.
// Alegerile simple (mărime, culoare, fundal, loc) ajung celor mai mulți; modul
// Pro le înlocuiește cu reglaje fine (`SubsPro.kt`). Proba de sus arată pe loc
// cum va arăta textul peste film, ca omul să nu pornească un film ca să vadă.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import uniffi.noctura_mobile.Prefs

@Composable
fun SubsSection(prefs: Prefs, onChange: (Prefs) -> Unit) {
    SectionCard(stringResource(R.string.subtitles)) {
        ChoiceLabel(stringResource(R.string.sub_language))
        ChoiceChips(listOf("") + APP_LANGUAGES, { if (it.isEmpty()) text(R.string.subs_off) else languageName(it) }, prefs.subLang) { onChange(prefs.copy(subLang = it)) }
        SubsPreview(prefs)
        SwitchRow(stringResource(R.string.pro_mode), prefs.subPro.on) { onChange(prefs.copy(subPro = prefs.subPro.copy(on = it))) }
        if (prefs.subPro.on) SubsPro(prefs.subPro) { onChange(prefs.copy(subPro = it)) }
        else SubsSimple(prefs, onChange)
        SubsRoField(prefs, onChange)
    }
}

@Composable
private fun SubsSimple(prefs: Prefs, onChange: (Prefs) -> Unit) {
    ChoiceLabel(stringResource(R.string.size))
    val sizes = listOf(text(R.string.small), text(R.string.normal), text(R.string.large), text(R.string.very_large))
    ChoiceChips(listOf(0u, 1u, 2u, 3u), { sizes[it.toInt()] }, prefs.subSize) { onChange(prefs.copy(subSize = it)) }
    ChoiceLabel(stringResource(R.string.sub_color))
    val colors = listOf(text(R.string.white), text(R.string.yellow))
    ChoiceChips(listOf(0u, 1u), { colors[it.toInt()] }, prefs.subColor) { onChange(prefs.copy(subColor = it)) }
    ChoiceLabel(stringResource(R.string.sub_place))
    val places = listOf(text(R.string.place_bottom), text(R.string.place_higher))
    ChoiceChips(listOf(0u, 1u), { places[it.toInt()] }, prefs.subPlace) { onChange(prefs.copy(subPlace = it)) }
    SwitchRow(stringResource(R.string.background), prefs.subBox) { onChange(prefs.copy(subBox = it)) }
}
