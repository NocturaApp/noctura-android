//! Rândurile „Cu Tom Hanks” și „Regizat de Christopher Nolan”, ca pe desktop
//! (`people_rows.rs`): oamenii din titlurile care i-au plăcut (scor mare în
//! profil), dacă printre titlurile aduse pe Acasă sunt destule nepornite cu ei.
//! Altele la fiecare încărcare, dintre primii câțiva.

use noctura_core::jitter::jitter;
use noctura_core::pool::Pool;
use noctura_core::profile::Profile;
use noctura_core::rank::done;
use noctura_core::taste::Taste;

use crate::film::Film;
use crate::home_order::Shelf;

const LIKED_ENOUGH: f32 = 1.;
const LOOKED_AT: usize = 5;
const ROWS: usize = 2;
const ROW_LEAST: usize = 6;

pub fn people_shelves(pool: &Pool, liked: &Profile, taste: &Taste, seed: u64) -> Vec<Shelf> {
    let mut people: Vec<(f32, &String)> = Vec::new();
    for (key, like) in &liked.likes {
        if (key.starts_with("c:") || key.starts_with("d:")) && *like >= LIKED_ENOUGH {
            people.push((*like, key));
        }
    }
    people.sort_by(|a, b| b.0.total_cmp(&a.0));
    people.truncate(LOOKED_AT);
    people.sort_by(|a, b| jitter(seed, b.1).total_cmp(&jitter(seed, a.1)));
    let mut shelves = Vec::new();
    for (_, key) in people {
        if let (Some(shelf), true) = (person_shelf(key, &pool.films, taste), shelves.len() < ROWS) {
            shelves.push(shelf);
        }
    }
    shelves
}

fn person_shelf(key: &str, pool: &[Film], taste: &Taste) -> Option<Shelf> {
    let (kind, name) = key.split_once(':')?;
    let mut shown_name = None;
    let mut films = Vec::new();
    for film in pool {
        let list = if kind == "d" { &film.directors } else { &film.cast };
        let Some(found) = list.iter().find(|person| person.to_lowercase() == name) else { continue };
        shown_name.get_or_insert(found.clone());
        if !done(taste.note_of(&film.id)) && !films.iter().any(|known: &Film| known.id == film.id) {
            films.push(film.clone());
        }
    }
    if films.len() < ROW_LEAST {
        return None;
    }
    let prefix = if kind == "d" { "by" } else { "with" };
    Some(Shelf { title: format!("{prefix}:{}", shown_name?), films, weight: 1. })
}
