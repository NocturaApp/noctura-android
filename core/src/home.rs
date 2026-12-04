//! Rândurile de pe Acasă: filmele și serialele populare de la Cinemeta, apoi
//! câteva genuri. Pe desktop Acasă amestecă mai multe surse și ce ți-a plăcut;
//! aici pornim cu partea care nu cere nimic de la om, ca să avem ce arăta din
//! prima secundă.

use crate::cards::Row;

/// Codul titlului rândului, tipul (`movie` sau `series`) și genul, dacă e cazul.
/// Titlul e un cod pe care Kotlin îl traduce (`CoreText.kt`), ca rândurile să
/// apară în limba telefonului. Genurile sunt scrise cum le cere Cinemeta, în engleză.
const ROWS: [(&str, &str, &str); 6] = [
    ("popular_movies", "movie", ""),
    ("popular_series", "series", ""),
    ("genre_action", "movie", "Action"),
    ("genre_comedy", "movie", "Comedy"),
    ("genre_scifi", "movie", "Sci-Fi"),
    ("genre_animation", "movie", "Animation"),
];

/// Toate rândurile, cerute deodată. Un rând care nu vine (rețea, add-on căzut)
/// lipsește, în loc să strice tot ecranul; lista goală înseamnă „fără rețea”.
#[uniffi::export]
pub fn home_rows() -> Vec<Row> {
    let mut wanted = Vec::new();
    for (title, kind, genre) in ROWS {
        let mut extra = Vec::new();
        if !genre.is_empty() {
            extra.push(("genre".to_string(), genre.to_string()));
        }
        wanted.push((title, kind, extra));
    }
    crate::rows::fetch_rows(wanted)
}
