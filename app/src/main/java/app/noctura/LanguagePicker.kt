// Limba aplicației, aleasă din Noctura, nu doar din setările telefonului. Android
// o ține minte pentru aplicație (Android 13 și mai nou) și repornește ecranul în
// limba nouă. Pe telefoanele mai vechi, Noctura vorbește limba telefonului, deci
// alegerea nu apare deloc. Din Setări, limba aleasă e a profilului de acum
// (`ProfileLanguage.kt`).
package app.noctura

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.util.Locale

/// Codul limbii în care arată aplicația acum; Android scrie indoneziana „in”.
fun appLanguage(context: Context): String {
    val code = context.resources.configuration.locales[0].language
    return if (code == "in") "id" else code
}

/// Numele limbii în limba ei („Deutsch”, „日本語”), ca fiecare să și-o găsească.
fun nativeName(code: String): String {
    val locale = Locale.forLanguageTag(code)
    return locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LanguagePicker(titled: Boolean = true) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val now = appLanguage(context)
    if (titled) CenterText(stringResource(R.string.setup_language), 15, color = Noctura.TextMuted)
    FlowRow(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (code in APP_LANGUAGES) {
            Chip(nativeName(code), lit = code == now) {
                val manager = context.getSystemService(LocaleManager::class.java)
                rememberProfileLanguage(context, code)
                manager.applicationLocales = LocaleList.forLanguageTags(code)
            }
        }
    }
}
