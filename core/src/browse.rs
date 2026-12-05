//! Filele Filme și Seriale: o grilă cu cele mai populare titluri, eventual
//! dintr-un singur gen, ca ecranele Filme și Seriale de pe desktop. Grila se
//! umple pe pagini: Cinemeta dă câte o sută de titluri și sare peste `skip`.

use crate::cards::Card;
use crate::cinemeta;
use crate::net::runtime;

/// Genurile din filtrul de deasupra grilei, cum le scrie Cinemeta.
const MOVIE_GENRES: [&str; 14] = [
    "Action", "Comedy", "Drama", "Thriller", "Horror", "Sci-Fi", "Animation", "Romance", "Crime",
    "Adventure", "Fantasy", "Family", "Documentary", "Mystery",
];
const SERIES_GENRES: [&str; 12] = [
    "Drama", "Comedy", "Crime", "Action", "Sci-Fi", "Animation", "Mystery", "Thriller", "Fantasy",
    "Documentary", "Family", "Reality-TV",
];

#[uniffi::export]
pub fn browse_genres(kind: String) -> Vec<String> {
    let list: &[&str] = if kind == "series" { &SERIES_GENRES } else { &MOVIE_GENRES };
    list.iter().map(|genre| genre.to_string()).collect()
}

/// Pagina care începe la `skip`; un gen gol înseamnă toate genurile.
#[uniffi::export]
pub fn browse(kind: String, genre: String, skip: u32) -> Vec<Card> {
    let mut extra = Vec::new();
    if !genre.is_empty() {
        extra.push(("genre".to_string(), genre));
    }
    if skip > 0 {
        extra.push(("skip".to_string(), skip.to_string()));
    }
    runtime().block_on(cinemeta::catalog(kind, extra))
}
