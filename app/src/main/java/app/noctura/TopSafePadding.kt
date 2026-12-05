// Bara de stare a telefonului e ascunsă (MainActivity.kt), deci sus nu mai
// trebuie lăsat loc pentru oră și baterie. Rămâne doar decupajul camerei, pe
// telefoanele care îl au: titlurile și butoanele nu au voie să intre sub el.
package app.noctura

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/// Spațiul de sus: cât decupajul camerei, sau nimic pe un ecran fără decupaj.
@Composable
fun Modifier.topSafePadding(): Modifier =
    windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top))
