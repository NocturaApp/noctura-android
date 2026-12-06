//! Cataloagele aduse pentru Acasă (`home.rs`), puse în rânduri: fiecare cu
//! greutatea felului lui (un gen plăcut urcă, un deceniu plăcut la fel) și cu
//! titlurile în ordinea omului. Cataloagele add-on-urilor rămân în ordinea lor:
//! cine le-a făcut a ales-o. Tot aici e grămada tuturor titlurilor aduse, din
//! care se aleg recomandările.

use noctura_core::personal::{genre_fit, personal_order};
use noctura_core::pool::Pool;
use noctura_core::profile::Profile;
use noctura_core::taste::Taste;

use crate::film::Film;
use crate::home_eras::era_like;
use crate::home_order::Shelf;

/// Fiecare catalog cu greutatea felului lui și titlurile în ordinea omului.
pub fn catalog_shelves(found: Vec<(String, Vec<Film>)>, liked: &Profile, taste: &Taste, seed: u64) -> Vec<Shelf> {
    let mut shelves = Vec::new();
    for (title, films) in found {
        let weight = match title.split_once(':') {
            Some(("genre", genre)) => 0.3 + genre_fit(liked, genre),
            Some(("era", decade)) => 0.3 + era_like(liked, decade.parse().unwrap_or(0)) / 3.,
            Some(("text", _)) => 0.4,
            _ if title.starts_with("popular") => 0.8,
            _ => 0.5,
        };
        let films = match title.starts_with("text:") {
            true => films,
            false => personal_order(&films, liked, taste, seed),
        };
        shelves.push(Shelf { title, films, weight });
    }
    shelves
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

/// Toate titlurile aduse, o dată fiecare, în ordinea în care au venit; ce știe
/// în plus un rând despre un titlu se adaugă.
pub fn pool_of(found: &[(String, Vec<Film>)]) -> Pool {
    let mut pool = Pool::default();
    for (_, films) in found {
        for film in films {
            pool.add(film.clone());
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
        assert_eq!(pool_of(&rows).films.len(), 3);
    }
}
