// Miezul Rust nu știe limba telefonului, așa că trimite coduri scurte
// („no_space”, „popular_movies”) în loc de texte; aici devin textul din
// strings.xml. Un cod pe care nu-l știm apare cum e, ca să se vadă ce lipsește.
package app.noctura

fun coreText(code: String): String {
    val id = when (code) {
        // Titlurile rândurilor de pe Acasă și din Căutare.
        "popular_movies" -> R.string.popular_movies
        "popular_series" -> R.string.popular_series
        "genre_action" -> R.string.genre_action
        "genre_comedy" -> R.string.genre_comedy
        "genre_scifi" -> R.string.genre_scifi
        "genre_animation" -> R.string.genre_animation
        "movies" -> R.string.movies
        "series" -> R.string.series
        // Pornirea filmului.
        "no_sources_found" -> R.string.no_sources_found
        "engine_failed" -> R.string.engine_failed
        "no_space" -> R.string.no_space
        "nothing_started" -> R.string.nothing_started
        "start_stopped" -> R.string.start_stopped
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
