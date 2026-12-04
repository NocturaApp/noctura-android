//! Rândurile de pe Acasă: filmele și serialele populare de la Cinemeta, apoi
//! câteva genuri. Pe desktop Acasă amestecă mai multe surse și ce ți-a plăcut;
//! aici pornim cu partea care nu cere nimic de la om, ca să avem ce arăta din
//! prima secundă.

use crate::cards::Row;

/// Titlul rândului, tipul (`movie` sau `series`) și genul, dacă e cazul.
/// Genurile sunt scrise cum le cere Cinemeta, în engleză.
const ROWS: [(&str, &str, &str); 6] = [
    ("Filme populare", "movie", ""),
    ("Seriale populare", "series", ""),
    ("Acțiune", "movie", "Action"),
    ("Comedie", "movie", "Comedy"),
    ("SF", "movie", "Sci-Fi"),
    ("Animație", "movie", "Animation"),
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
