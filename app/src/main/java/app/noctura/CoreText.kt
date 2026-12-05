// Miezul Rust nu știe limba telefonului, așa că trimite coduri scurte
// („no_space”, „popular_movies”) în loc de texte; aici devin textul din
// strings.xml. Un cod pe care nu-l știm apare cum e, ca să se vadă ce lipsește.
package app.noctura

fun coreText(code: String): String {
    // Rândurile cu un nume în ele vin ca „genre:Action”, „because:Heat” și așa mai departe.
    rowName(code)?.let { return it }
    val id = when (code) {
        // Titlurile rândurilor de pe Acasă și din Căutare.
        "popular_movies" -> R.string.popular_movies
        "recommended" -> R.string.recommended_for_you
        "popular_series" -> R.string.popular_series
        "rated_movie" -> return text(R.string.top_rated, text(R.string.movies))
        "rated_series" -> return text(R.string.top_rated, text(R.string.series))
        "movies" -> R.string.movies
        "series" -> R.string.series
        "archive_blender" -> R.string.archive_blender
        "archive_comedy" -> R.string.archive_comedy
        "archive_noir" -> R.string.archive_noir
        "archive_silent" -> R.string.archive_silent
        "archive_cartoons" -> R.string.archive_cartoons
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

/// Titlurile de rânduri care poartă un nume: genul, titlul, omul, deceniul,
/// numele catalogului unui add-on (deja scris de add-on, deci rămâne cum e).
private fun rowName(code: String): String? {
    val (kind, name) = code.split(":", limit = 2).takeIf { it.size == 2 } ?: return null
    return when (kind) {
        "genre" -> genreName(name)
        // Rândurile profilului „Copii” (`kids.rs`).
        "rated_genre" -> text(R.string.top_rated, genreName(name))
        "series_genre" -> text(R.string.genre_series, genreName(name))
        "because" -> text(R.string.because_watched, name)
        "with" -> text(R.string.with_person, name)
        "by" -> text(R.string.directed_by, name)
        "era" -> eraName(name.toIntOrNull() ?: return null)
        "text" -> name
        else -> null
    }
}

/// Ca pe desktop: „anii '90” până în 2000, apoi „anii 2000”; ce e mai vechi de 1970, „Clasice”.
private fun eraName(decade: Int): String = when {
    decade < 1970 -> text(R.string.classics)
    decade < 2000 -> text(R.string.films_from, "'%02d".format(decade % 100))
    else -> text(R.string.films_from, decade.toString())
}
