//! Cataloagele aduse pentru Acasă (`home.rs`), puse în rânduri: fiecare cu
//! greutatea felului lui (un gen plăcut urcă, un deceniu plăcut la fel) și cu
//! titlurile în ordinea omului. Cataloagele add-on-urilor rămân în ordinea lor:
//! cine le-a făcut a ales-o. Tot aici e grămada tuturor titlurilor aduse, din
//! care se aleg recomandările.

use std::collections::HashSet;

use crate::film::Film;
use crate::home_eras::era_like;
use crate::home_order::Shelf;
use crate::home_taste::{Taste, personal_order};

/// Fiecare catalog cu greutatea felului lui și titlurile în ordinea omului.
pub fn catalog_shelves(found: Vec<(String, Vec<Film>)>, taste: &Taste, seed: u64) -> Vec<Shelf> {
    let mut shelves = Vec::new();
    for (title, films) in found {
        let weight = match title.split_once(':') {
            Some(("genre", genre)) => 0.3 + genre_fit(taste, genre),
            Some(("era", decade)) => 0.3 + era_like(&taste.profile, decade.parse().unwrap_or(0)) / 3.,
            Some(("text", _)) => 0.4,
            _ if title.starts_with("popular") => 0.8,
            _ => 0.5,
        };
        let films = match title.starts_with("text:") {
            true => films,
            false => personal_order(&films, taste, seed),
        };
        shelves.push(Shelf { title, films, weight });
    }
    shelves
}

/// Cât îi place genul, față de genul cel mai plăcut: între -1 și 1.
fn genre_fit(taste: &Taste, genre: &str) -> f32 {
    let likes = &taste.profile.likes;
    let best = likes.iter().filter(|(key, _)| key.starts_with("g:")).map(|(_, like)| *like).fold(0., f32::max);
    if best <= 0. {
        return 0.;
    }
    (taste.profile.like(&format!("g:{}", genre.to_lowercase())) / best).clamp(-1., 1.)
}

/// Anii aceluiași deceniu vin ca rânduri separate; aici devin unul singur.
pub fn merged(found: Vec<(String, Vec<Film>)>) -> Vec<(String, Vec<Film>)> {
    let mut rows: Vec<(String, Vec<Film>)> = Vec::new();
    for (title, films) in found {
        match rows.iter_mut().find(|(known, _)| *known == title) {
            Some((_, known)) => known.extend(films),
            None => rows.push((title, films)),
        }
    }
    rows
}

/// Toate titlurile aduse, o dată fiecare, în ordinea în care au venit.
pub fn pool_of(found: &[(String, Vec<Film>)]) -> Vec<Film> {
    let mut seen = HashSet::new();
    let mut pool = Vec::new();
    for (_, films) in found {
        for film in films {
            if seen.insert(film.id.clone()) {
                pool.push(film.clone());
            }
        }
    }
    pool
}

#[cfg(test)]
mod tests {
    use super::*;

    fn film(id: &str) -> Film {
        Film { id: id.into(), ..Film::default() }
    }

    #[test]
    fn years_of_a_decade_make_one_row() {
        let found = vec![("era:1990".into(), vec![film("a")]), ("x".into(), vec![film("b")]), ("era:1990".into(), vec![film("c")])];
        let rows = merged(found);
        assert_eq!(rows.len(), 2);
        assert_eq!(rows[0].1.len(), 2);
        assert_eq!(pool_of(&rows).len(), 3);
    }
}
