//! Căutarea și paginile Filme/Seriale la un profil „Copii”. Cinemeta nu pune
//! genurile în rezultatele căutării, așa că pentru fiecare titlu fără ele le cerem
//! din detaliile lui, toate deodată, ca pe desktop (`kids_search.rs`). Rămân
//! doar titlurile potrivite (`kids.rs`).

use crate::cards::Card;
use crate::kids::genres_ok;
use crate::net::runtime;

/// Câte titluri verificăm dintr-un rând: primele sunt cele căutate de fapt.
const MOST: usize = 30;

pub fn kids_cards(cards: Vec<Card>) -> Vec<Card> {
    let mut tasks = Vec::new();
    for card in cards.into_iter().take(MOST) {
        let (kind, id) = (card.kind.clone(), card.id.clone());
        let known = !card.genres.is_empty();
        let task = runtime().spawn(async move {
            if known { None } else { crate::cinemeta::meta(&kind, &id).await }
        });
        tasks.push((card, task));
    }
    let mut kept = Vec::new();
    for (mut card, task) in tasks {
        if let Ok(Some(meta)) = runtime().block_on(task) {
            card.genres = meta.genre_list();
        }
        if genres_ok(&card.genres) {
            kept.push(card);
        }
    }
    kept
}
