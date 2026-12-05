// Ce film pornește playerul: tipul și id-ul pentru add-on-uri, numele pentru
// bara de sus și, la seriale, sezonul și episodul, ca motorul să aleagă
// fișierul potrivit dintr-un torrent cu tot sezonul.
package app.noctura

import android.content.Context
import android.content.Intent

data class PlayRequest(
    val kind: String,
    val id: String,
    val title: String,
    val season: Int? = null,
    val episode: Int? = null,
    // Pentru „Continuă vizionarea” de pe calculator.
    val poster: String? = null,
    // Sursa aleasă de om în „Altă sursă”; fără ea, Noctura alege singură.
    val link: String? = null,
)

fun Context.startPlayer(request: PlayRequest) {
    val intent = Intent(this, PlayerActivity::class.java)
        .putExtra("kind", request.kind)
        .putExtra("id", request.id)
        .putExtra("title", request.title)
        .putExtra("season", request.season ?: 0)
        .putExtra("episode", request.episode ?: 0)
        .putExtra("poster", request.poster)
        .putExtra("link", request.link)
    startActivity(intent)
}

/// Sezonul 0 nu ajunge aici (Cinemeta îl folosește pentru extra), deci 0
/// înseamnă „film”.
fun Intent.playRequest(): PlayRequest {
    val season = getIntExtra("season", 0)
    val episode = getIntExtra("episode", 0)
    return PlayRequest(
        kind = getStringExtra("kind") ?: "movie",
        id = getStringExtra("id") ?: "",
        title = getStringExtra("title") ?: "",
        season = if (season > 0) season else null,
        episode = if (episode > 0) episode else null,
        poster = getStringExtra("poster"),
        link = getStringExtra("link"),
    )
}
