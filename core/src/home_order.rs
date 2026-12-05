//! Ordinea rândurilor de pe Acasă, ca pe desktop (`home_order.rs`). Fiecare rând
//! vine cu o greutate: cât îi place omului ce e în el și cât de important e felul
//! lui. Peste ea se pune puțin noroc, altul la fiecare încărcare. Un titlu apare
//! o singură dată pe ecran (rândurile de mai jos îl pierd), iar ce nu încape pe
//! Acasă rămâne în `more`, pentru pagina întregului rând.

use std::collections::HashSet;

use crate::cards::Row;
use crate::film::Film;
use crate::jitter::jitter;

/// Cât poate muta norocul un rând față de greutatea lui.
const LUCK: f32 = 0.9;
/// Câte titluri arată un rând pe Acasă; restul sunt pe pagina lui.
pub const ROW_MOST: usize = 20;
/// Un rând cu mai puțin de atât pare gol.
const ROW_LEAST: usize = 6;
/// Destule cât să fie de unde alege, nu cât să nu se mai termine.
const ROWS_MOST: usize = 18;

pub struct Shelf {
    /// Codul titlului, tradus în Kotlin (`CoreText.kt`).
    pub title: String,
    pub films: Vec<Film>,
    pub weight: f32,
}

pub fn ordered(mut shelves: Vec<Shelf>, seed: u64) -> Vec<Row> {
    for shelf in &mut shelves {
        shelf.weight += LUCK * jitter(seed, &shelf.title);
    }
    shelves.sort_by(|a, b| b.weight.total_cmp(&a.weight));
    let mut taken = HashSet::new();
    let mut rows = Vec::new();
    for shelf in shelves {
        if rows.len() == ROWS_MOST {
            break;
        }
        let (mut cards, mut more) = (Vec::new(), Vec::new());
        for film in &shelf.films {
            match cards.len() < ROW_MOST && !taken.contains(&film.id) {
                true => cards.push(film.card()),
                false => more.push(film.card()),
            }
        }
        if cards.len() < ROW_LEAST {
            continue;
        }
        for card in &cards {
            taken.insert(card.id.clone());
        }
        rows.push(Row { title: shelf.title, cards, more });
    }
    rows
}

#[cfg(test)]
mod tests {
    use super::*;

    fn shelf(title: &str, ids: &[&str], weight: f32) -> Shelf {
        let films = ids.iter().map(|id| Film { id: id.to_string(), ..Film::default() }).collect();
        Shelf { title: title.into(), films, weight }
    }

    #[test]
    fn a_title_shows_once_and_thin_rows_go() {
        let rows = ordered(vec![
            shelf("a", &["1", "2", "3", "4", "5", "6"], 10.),
            shelf("b", &["1", "7", "8", "9", "10", "11", "12"], 5.),
            shelf("c", &["1", "2", "13"], 0.),
        ], 0);
        assert_eq!(rows.len(), 2);
        assert_eq!(rows[1].cards.len(), 6);
        assert_eq!(rows[1].more.len(), 1);
    }
}
