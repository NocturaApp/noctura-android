//! Rândurile de pe Acasă: ce e popular și ce e bine notat la Cinemeta, apoi
//! genurile, ca pe desktop. Un titlu apare o singură dată pe ecran: rândurile de
//! mai jos îl pierd, altfel aceleași postere s-ar repeta din rând în rând.
//! Rândurile genurilor alese la configurare vin primele; celelalte vin într-o
//! ordine nouă la fiecare pornire, ca Acasă să nu arate mereu la fel (desktopul
//! face la fel cu `jitter.rs`).

use std::collections::HashSet;
use std::time::{SystemTime, UNIX_EPOCH};

use crate::cards::Row;
use crate::rows::{Wanted, fetch_rows};

/// Sub atâtea titluri, după ce pleacă cele deja arătate, rândul nu mai merită.
const ROW_LEAST: usize = 6;

/// Genurile de filme de pe Acasă, cum le scrie Cinemeta.
const GENRES: [&str; 10] =
    ["Action", "Comedy", "Thriller", "Sci-Fi", "Horror", "Animation", "Romance", "Crime", "Drama", "Family"];

/// Toate rândurile, cerute deodată. Lista goală înseamnă „fără rețea”.
#[uniffi::export]
pub fn home_rows() -> Vec<Row> {
    let mut wanted = vec![
        Wanted::top("popular_movies", "movie", ""),
        Wanted::top("popular_series", "series", ""),
        Wanted::rated("movie"),
        Wanted::rated("series"),
    ];
    for genre in genre_order(&crate::taste_start::start_taste().genres) {
        wanted.push(Wanted::top(&format!("genre:{genre}"), "movie", &genre));
    }
    once_each(fetch_rows(wanted))
}

/// Scoate din fiecare rând titlurile arătate deja mai sus.
pub fn once_each(rows: Vec<Row>) -> Vec<Row> {
    let mut seen = HashSet::new();
    let mut kept = Vec::new();
    for mut row in rows {
        row.cards.retain(|card| seen.insert(card.id.clone()));
        if row.cards.len() >= ROW_LEAST {
            kept.push(row);
        }
    }
    kept
}

/// Întâi genurile alese de om, în ordinea lor, apoi restul, amestecate.
fn genre_order(chosen: &[String]) -> Vec<String> {
    let mut order = chosen.to_vec();
    for genre in shuffled(&GENRES) {
        if !order.iter().any(|known| known == genre) {
            order.push(genre.to_string());
        }
    }
    order
}

/// Altă ordine la fiecare pornire, fără o bibliotecă de numere aleatoare.
fn shuffled(genres: &[&'static str]) -> Vec<&'static str> {
    let mut seed = SystemTime::now().duration_since(UNIX_EPOCH).unwrap_or_default().as_nanos() as u64;
    let mut list = genres.to_vec();
    for i in (1..list.len()).rev() {
        seed = seed.wrapping_mul(6364136223846793005).wrapping_add(1442695040888963407);
        let j = (seed >> 33) as usize % (i + 1);
        list.swap(i, j);
    }
    list
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::cards::Card;

    fn row(ids: &[&str]) -> Row {
        let mut cards = Vec::new();
        for id in ids {
            cards.push(Card { id: id.to_string(), kind: "movie".into(), name: String::new(), poster: None, year: None, rating: None, genres: Vec::new() });
        }
        Row { title: "t".into(), cards }
    }

    #[test]
    fn chosen_genres_come_first_once() {
        let order = genre_order(&["Western".to_string(), "Comedy".to_string()]);
        assert_eq!(order[..2], ["Western".to_string(), "Comedy".to_string()]);
        assert_eq!(order.iter().filter(|genre| *genre == "Comedy").count(), 1);
        assert_eq!(order.len(), GENRES.len() + 1);
    }

    #[test]
    fn a_title_shows_once_and_thin_rows_go() {
        let rows = once_each(vec![row(&["a", "b", "c", "d", "e", "f"]), row(&["a", "g", "h", "i", "j", "k", "l"]), row(&["a", "b", "z"])]);
        assert_eq!(rows.len(), 2);
        assert_eq!(rows[1].cards.len(), 6);
    }
}
