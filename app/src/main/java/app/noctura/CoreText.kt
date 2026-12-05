// Miezul Rust nu știe limba telefonului, așa că trimite coduri scurte
// („no_space”, „popular_movies”) în loc de texte; aici devin textul din
// strings.xml. Un cod pe care nu-l știm apare cum e, ca să se vadă ce lipsește.
package app.noctura

fun coreText(code: String): String {
    // Rândurile de gen vin ca „genre:Action”.
    if (code.startsWith("genre:")) return genreName(code.removePrefix("genre:"))
    val id = when (code) {
        // Titlurile rândurilor de pe Acasă și din Căutare.
        "popular_movies" -> R.string.popular_movies
        "popular_series" -> R.string.popular_series
        "rated_movie" -> return text(R.string.top_rated, text(R.string.movies))
        "rated_series" -> return text(R.string.top_rated, text(R.string.series))
        "movies" -> R.string.movies
        "series" -> R.string.series
        // Pornirea filmului.
        "no_sources_found" -> R.string.no_sources_found
        "engine_failed" -> R.string.engine_failed
        "no_space" -> R.string.no_space
        "nothing_started" -> R.string.nothing_started
        "start_stopped" -> R.string.start_stopped
        "proxy_down" -> R.string.proxy_down
        // Legarea și sincronizarea cu Noctura Server.
        "server_unreachable" -> R.string.server_unreachable
        "bad_code" -> R.string.bad_code
        "not_noctura" -> R.string.not_noctura
        "server_offline" -> R.string.server_offline
        "unlinked" -> R.string.unlinked
        else -> return code
    }
    return text(id)
}
