// Caută o versiune nouă pe GitHub, cu cele două canale de pe desktop
// (update_channel.rs). Stabil: ultimul release adevărat, pe care GitHub îl dă
// direct (`releases/latest` sare peste cele de test). Test: și release-urile pe
// care release.yml le face la fiecare push pe main. Dintre ele îl luăm pe cel cu
// versiunea cea mai mare, ca omul de pe canalul de test să primească și
// versiunile stabile.
package app.noctura

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

private const val RELEASES = "https://api.github.com/repos/NocturaApp/noctura-android/releases"
// Numele are aceeași formă în fiecare release (release.yml).
private const val APK = "noctura-android.apk"

/// O versiune de pe GitHub: APK-ul ei și pagina release-ului.
class NewVersion(val version: String, val apk: String, val page: String)

/// Versiunea cea mai nouă de pe canal, sau `null` dacă nu e mai nouă decât `current`.
fun findUpdate(current: String, test: Boolean): NewVersion? {
    val found = when (test) {
        true -> newest(JSONArray(read("$RELEASES?per_page=30")))
        false -> release(JSONObject(read("$RELEASES/latest")))
    }
    if (found == null || !isNewer(found.version, current)) return null
    return found
}

private fun newest(list: JSONArray): NewVersion? {
    var best: NewVersion? = null
    for (i in 0 until list.length()) {
        val one = release(list.getJSONObject(i)) ?: continue
        if (best == null || isNewer(one.version, best.version)) best = one
    }
    return best
}

/// `null` pentru un release care încă n-are APK-ul (se construiește) sau are o
/// etichetă pe care n-o înțelegem.
private fun release(json: JSONObject): NewVersion? {
    val version = json.getString("tag_name").removePrefix("v")
    if (numbers(version) == null) return null
    val assets = json.getJSONArray("assets")
    for (i in 0 until assets.length()) {
        val asset = assets.getJSONObject(i)
        if (asset.getString("name") != APK) continue
        return NewVersion(version, asset.getString("browser_download_url"), json.getString("html_url"))
    }
    return null
}

private fun read(url: String): String {
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.setRequestProperty("Accept", "application/vnd.github+json")
    connection.connectTimeout = 15_000
    connection.readTimeout = 15_000
    return connection.inputStream.bufferedReader().use { it.readText() }
}
