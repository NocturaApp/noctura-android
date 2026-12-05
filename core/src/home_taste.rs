//! „Recomandate pentru tine”, ca pe desktop (`recommend.rs`): fiecare film încă
//! nepornit primește un scor din potrivirea cu profilul și atracția lui (popular,
//! notă mare), plus puțin noroc. Din loc în loc intră câte un film bine cotat din
//! afara gusturilor de până acum, ca omul să descopere și altceva.

use std::collections::HashMap;

use crate::film::Film;
use crate::jitter::jitter;
use crate::note_weight::known;
use crate::taste_note::Note;
use crate::taste_profile::{Profile, taste_match};

/// Pe locurile acestea intră un film de descoperit.
const EXPLORE_AT: [usize; 3] = [4, 10, 16];
const MOST: usize = 40;

/// Ce știe Acasă despre om: profilul și notele, după id.
pub struct Taste {
    pub profile: Profile,
    pub notes: HashMap<String, Note>,
}

pub fn recommended(pool: &[Film], taste: &Taste, seed: u64) -> Vec<Film> {
    if taste.profile.is_empty() {
        return Vec::new();
    }
    let (mut picks, mut strangers) = (Vec::new(), Vec::new());
    for (order, film) in pool.iter().enumerate() {
        if film.kind != "movie" || known(taste.notes.get(&film.id)) {
            continue;
        }
        let fit = taste_match(film, &taste.profile);
        let score = fit + appeal(film, order, pool.len()) + 0.5 * jitter(seed, &film.id);
        match fit > 0. {
            true => picks.push((score, film)),
            false => strangers.push((jitter(seed, &film.id), film)),
        }
    }
    picks.sort_by(|a, b| b.0.total_cmp(&a.0));
    strangers.sort_by(|a, b| b.0.total_cmp(&a.0));
    let mut films: Vec<Film> = picks.iter().take(MOST).map(|(_, film)| (*film).clone()).collect();
    let good = strangers.iter().filter(|(_, film)| film.rating.is_some_and(|rating| rating >= 7.));
    for (place, (_, film)) in EXPLORE_AT.iter().zip(good) {
        if *place <= films.len() {
            films.insert(*place, (*film).clone());
        }
    }
    films
}

/// Cele de la începutul catalogului (populare) și cele cu notă IMDb mare primesc un avans.
pub fn appeal(film: &Film, order: usize, len: usize) -> f32 {
    let popular = 0.4 * (1. - order as f32 / len.max(1) as f32);
    let rated = match film.rating {
        Some(rating) => ((rating - 6.5) * 0.2).clamp(-0.3, 0.5),
        None => 0.,
    };
    popular + rated
}

/// Titlurile unui catalog în ordinea omului: întâi ce i se potrivește, fără cele
/// pornite deja. Fără profil rămâne ordinea catalogului, cu puțin noroc.
pub fn personal_order(films: &[Film], taste: &Taste, seed: u64) -> Vec<Film> {
    let mut scored = Vec::new();
    for (order, film) in films.iter().enumerate() {
        if crate::note_weight::done(taste.notes.get(&film.id)) {
            continue;
        }
        let score = taste_match(film, &taste.profile) + appeal(film, order, films.len());
        scored.push((score + 0.6 * jitter(seed, &film.id), film));
    }
    scored.sort_by(|a, b| b.0.total_cmp(&a.0));
    scored.into_iter().map(|(_, film)| film.clone()).collect()
}
