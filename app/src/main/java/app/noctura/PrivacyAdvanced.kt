// Setările avansate de confidențialitate, ca pe desktop: dacă și cataloagele,
// sursele și subtitrările merg prin proxy (altfel doar torentele) și
// descoperirea locală (LSD). Implicit amândouă oprite; fiecare spune ce face.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import uniffi.noctura_mobile.Prefs

@Composable
fun PrivacyAdvanced(prefs: Prefs, onSave: (Prefs) -> Unit) {
    ChoiceLabel(stringResource(R.string.advanced))
    SwitchRow(stringResource(R.string.catalogs_proxy), prefs.catalogsProxy) { onSave(prefs.copy(catalogsProxy = it)) }
    val proxyNote = if (prefs.proxy.isBlank()) R.string.catalogs_proxy_none else R.string.catalogs_proxy_note
    SettingsNoteText(stringResource(proxyNote))
    SwitchRow(stringResource(R.string.lsd), prefs.lsd) { onSave(prefs.copy(lsd = it)) }
    SettingsNoteText(stringResource(R.string.lsd_note))
}
