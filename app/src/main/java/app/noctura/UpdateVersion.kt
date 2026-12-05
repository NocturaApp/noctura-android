// Versiunile: care e versiunea aceasta și dacă alta e mai nouă. Aceeași regulă
// ca pe desktop (update_version.rs): o versiune de test are a patra cifră,
// numărul build-ului, deci „0.2.0.57” e mai nouă decât „0.2.0” și mai veche
// decât „0.2.1”, fără nicio regulă în plus.
package app.noctura

import android.content.Context
import android.content.pm.ApplicationInfo

/// „0.2.0” sau „0.2.0.57”, cum a pus-o release.yml în APK.
fun currentVersion(context: Context): String =
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""

/// Un build de pe calculator (debug) nu caută singur versiuni noi la pornire:
/// ar anunța mereu release-ul de pe GitHub peste cel la care lucrăm.
fun isLocalBuild(context: Context): Boolean =
    context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0

/// `latest` e mai nouă decât `current`? Se compară pe numere („0.10.0” > „0.9.0”);
/// o etichetă pe care n-o înțelegem nu e niciodată „mai nouă”.
fun isNewer(latest: String, current: String): Boolean {
    val a = numbers(latest) ?: return false
    val b = numbers(current) ?: return false
    for (i in 0 until maxOf(a.size, b.size)) {
        // O cifră în plus (numărul build-ului) face versiunea mai nouă.
        val x = a.getOrElse(i) { -1 }
        val y = b.getOrElse(i) { -1 }
        if (x != y) return x > y
    }
    return false
}

fun numbers(version: String): List<Int>? {
    val parts = mutableListOf<Int>()
    for (part in version.split(".")) parts.add(part.toIntOrNull() ?: return null)
    return parts
}
