// Modul Pro al subtitrărilor, ca pe desktop (`settings_subs_pro.rs`): fontul,
// mărimea exactă, culorile cu transparență, conturul, umbra, caseta și cât de sus
// stă textul. Fiecare schimbare se vede pe loc în proba de deasupra.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import uniffi.noctura_mobile.SubPro
import uniffi.noctura_mobile.subProDefault

@Composable
fun SubsPro(pro: SubPro, onChange: (SubPro) -> Unit) {
    ChoiceLabel(stringResource(R.string.font))
    val fonts = listOf("") + subFonts().map { it.family }
    ChoiceChips(fonts, { it.ifEmpty { text(R.string.font_default) } }, pro.font) { onChange(pro.copy(font = it)) }
    SwitchRow(stringResource(R.string.bold), pro.bold) { onChange(pro.copy(bold = it)) }
    SwitchRow(stringResource(R.string.italic), pro.italic) { onChange(pro.copy(italic = it)) }
    Stepper(stringResource(R.string.size), pro.size, 50f, 300f, 10f, percent(pro.size)) { onChange(pro.copy(size = it)) }
    ColorRow(stringResource(R.string.text_color), pro.text) { onChange(pro.copy(text = it)) }
    Stepper(stringResource(R.string.opacity), pro.textOpacity, 0f, 100f, 10f, percent(pro.textOpacity)) { onChange(pro.copy(textOpacity = it)) }
    SwitchRow(stringResource(R.string.box), pro.boxed) { onChange(pro.copy(boxed = it)) }
    if (pro.boxed) {
        ColorRow(stringResource(R.string.box_color), pro.back) { onChange(pro.copy(back = it)) }
        Stepper(stringResource(R.string.opacity), pro.backOpacity, 0f, 100f, 10f, percent(pro.backOpacity)) { onChange(pro.copy(backOpacity = it)) }
    } else {
        // Cu casetă, conturul și umbra nu se văd: mpv desenează doar caseta.
        ColorRow(stringResource(R.string.outline), pro.outline) { onChange(pro.copy(outline = it)) }
        Stepper(stringResource(R.string.thickness), pro.outlineSize, 0f, 10f, 0.5f, "%.1f".format(pro.outlineSize)) { onChange(pro.copy(outlineSize = it)) }
        ColorRow(stringResource(R.string.shadow), pro.shadow) { onChange(pro.copy(shadow = it)) }
        Stepper(stringResource(R.string.distance), pro.shadowSize, 0f, 10f, 0.5f, "%.1f".format(pro.shadowSize)) { onChange(pro.copy(shadowSize = it)) }
    }
    Stepper(stringResource(R.string.sub_height), pro.lift, 0f, 50f, 2f, percent(pro.lift)) { onChange(pro.copy(lift = it)) }
    SmallButton(stringResource(R.string.reset), busy = false, filled = false) { onChange(subProDefault().copy(on = true)) }
}

private fun percent(value: Float) = "%.0f%%".format(value)
