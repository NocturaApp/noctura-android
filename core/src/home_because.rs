//! Rândurile „Pentru că ai văzut X”, ca pe desktop (`because.rs`): pentru
//! titlurile care i-au plăcut omului cel mai mult în ultima vreme, cele care
//! seamănă cu ele. Asemănarea pune greutate pe ce leagă cu adevărat două titluri:
//! același regizor, aceeași serie (cuvinte din titlu), aceiași actori, apoi
//! genurile și deceniul. Altele la fiecare încărcare, dintre primele preferate.

use crate::film::Film;
use crate::home_order::Shelf;
use crate::home_taste::Taste;
use crate::jitter::jitter;
use crate::note_weight::{known, note_weight};
use crate::taste_note::Touched;
use crate::taste_profile::fade;

/// Cât trebuie să-i fi plăcut (cam „văzut pe jumătate”) ca să aibă rândul lui.
const LIKED_ENOUGH: f32 = 1.5;
const ANCHORS_LOOKED_AT: usize = 4;
const ROWS: usize = 2;
/// Sub atât, titlul doar are un gen în comun.
const ALIKE_ENOUGH: f32 = 2.;

pub fn because_shelves(pool: &[Film], touched: &[Touched], taste: &Taste, seed: u64, now: u64) -> Vec<Shelf> {
    let mut anchors: Vec<(f32, &Film)> = Vec::new();
    for one in touched {
        let weight = note_weight(&one.note, now) * fade(now, one.note.last);
        if let (true, Some(film)) = (weight >= LIKED_ENOUGH, &one.film) {
            anchors.push((weight + jitter(seed, &film.id), film));
        }
    }
    anchors.sort_by(|a, b| b.0.total_cmp(&a.0));
    let mut shelves = Vec::new();
    for (_, anchor) in anchors.into_iter().take(ANCHORS_LOOKED_AT) {
        let films = alike(anchor, pool, taste, seed);
        if films.len() >= 6 && shelves.len() < ROWS {
            shelves.push(Shelf { title: format!("because:{}", anchor.name), films, weight: 1.3 });
        }
    }
    shelves
}

fn alike(anchor: &Film, pool: &[Film], taste: &Taste, seed: u64) -> Vec<Film> {
    let traits = anchor.keys();
    let mut found: Vec<(f32, &Film)> = Vec::new();
    for film in pool {
        let same_kind = (film.kind == "series") == (anchor.kind == "series");
        if film.id == anchor.id || !same_kind || known(taste.notes.get(&film.id)) {
            continue;
        }
        let score: f32 = film.keys().iter().filter(|key| traits.contains(key)).map(|key| weight_of(key)).sum();
        if score >= ALIKE_ENOUGH {
            found.push((score + 0.5 * jitter(seed, &film.id), film));
        }
    }
    found.sort_by(|a, b| b.0.total_cmp(&a.0));
    found.into_iter().map(|(_, film)| film.clone()).collect()
}

fn weight_of(key: &str) -> f32 {
    match key.split_once(':').map(|(kind, _)| kind) {
        Some("d") => 3.,
        Some("w") => 2.5,
        Some("c") => 1.5,
        Some("g") => 1.,
        Some("y") => 0.5,
        _ => 0.,
    }
}
