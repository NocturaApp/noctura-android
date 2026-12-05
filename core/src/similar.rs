//! „Mai multe ca acesta” sub un titlu, ca pe Netflix și pe desktop. Cinemeta nu
//! știe ce seamănă cu ce, așa că luăm titlurile populare din primele două genuri
//! ale lui și le punem întâi pe cele care au cele mai multe genuri în comun.

use crate::cards::Card;
use crate::cinemeta;
use crate::net::runtime;

/// Câte titluri arătăm: patru rânduri de câte trei.
const MOST: usize = 12;

#[uniffi::export]
pub fn similar_titles(kind: String, id: String, genres: Vec<String>) -> Vec<Card> {
    let mut tasks = Vec::new();
    for genre in genres.iter().take(2) {
        let extra = vec![("genre".to_string(), genre.clone())];
        tasks.push(runtime().spawn(cinemeta::catalog(kind.clone(), extra)));
    }
    let mut found: Vec<Card> = Vec::new();
    for task in tasks {
        for card in runtime().block_on(task).unwrap_or_default() {
            if card.id != id && !found.iter().any(|old| old.id == card.id) {
                found.push(card);
            }
        }
    }
    // Sortarea e stabilă: la același număr de genuri rămâne ordinea de popularitate.
    found.sort_by_key(|card| std::cmp::Reverse(shared(&card.genres, &genres)));
    found.truncate(MOST);
    found
}

fn shared(theirs: &[String], ours: &[String]) -> usize {
    theirs.iter().filter(|genre| ours.contains(genre)).count()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn shared_genres_are_counted() {
        let ours = vec!["Action".to_string(), "Drama".to_string()];
        let theirs = vec!["Drama".to_string(), "Action".to_string(), "Crime".to_string()];
        assert_eq!(shared(&theirs, &ours), 2);
    }
}
