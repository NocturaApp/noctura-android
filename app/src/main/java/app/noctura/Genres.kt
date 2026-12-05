// Numele genurilor în limba telefonului. Cinemeta le dă doar în engleză
// („Sci-Fi”), iar desktopul le traduce la fel (`genre_names.rs`); un gen pe
// care nu-l știm rămâne cum l-a scris Cinemeta.
package app.noctura

fun genreName(cinemeta: String): String {
    val id = when (cinemeta) {
        "Action" -> R.string.genre_action
        "Adventure" -> R.string.genre_adventure
        "Animation" -> R.string.genre_animation
        "Biography" -> R.string.genre_biography
        "Comedy" -> R.string.genre_comedy
        "Crime" -> R.string.genre_crime
        "Documentary" -> R.string.genre_documentary
        "Drama" -> R.string.genre_drama
        "Family" -> R.string.genre_family
        "Fantasy" -> R.string.genre_fantasy
        "History" -> R.string.genre_history
        "Horror" -> R.string.genre_horror
        "Mystery" -> R.string.genre_mystery
        "Romance" -> R.string.genre_romance
        "Sci-Fi" -> R.string.genre_scifi
        "Sport" -> R.string.genre_sport
        "Thriller" -> R.string.genre_thriller
        "War" -> R.string.genre_war
        "Western" -> R.string.genre_western
        "Reality-TV" -> R.string.genre_reality
        else -> return cinemeta
    }
    return text(id)
}
