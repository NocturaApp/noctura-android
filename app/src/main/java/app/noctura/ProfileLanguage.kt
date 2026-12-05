// Limba aplicației ține de profil, ca pe desktop, unde fiecare profil are limba
// lui: cine alege engleza nu schimbă limba copiilor. O ținem doar pe telefon,
// într-un fișier mic de preferințe; la intrarea într-un profil o punem pe a lui.
package app.noctura

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import uniffi.noctura_mobile.chosenProfile

private const val FILE = "profile_languages"

/// Din alegerea de limbă: devine limba profilului de acum.
fun rememberProfileLanguage(context: Context, code: String) {
    val uid = chosenProfile() ?: return
    context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(uid, code).apply()
}

/// La intrarea într-un profil. Un profil care n-a ales nimic păstrează limba de acum.
fun applyProfileLanguage(context: Context, uid: String) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val code = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(uid, null) ?: return
    // Schimbarea limbii face ecranul din nou; o facem doar când chiar e altă limbă.
    if (code == appLanguage(context)) return
    context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags(code)
}
