//! Ce vede un profil „Copii”, cu aceleași reguli ca pe desktop (`kids.rs`): doar
//! titlurile pe care Cinemeta le pune la Animation sau Family și nu și la Horror,
//! Thriller, Crime sau War. Un titlu fără genuri nu apare: la copii, unul
//! necunoscut e mai bine lipsă decât nepotrivit. Acasă cere doar categoriile lor.

use crate::film::Film;
use crate::rows::Wanted;
use crate::store::with_store;

/// Cel puțin unul dintre ele trebuie să fie printre genuri.
pub const WANTED: [&str; 2] = ["Animation", "Family"];
/// Niciunul dintre ele nu are voie să fie printre genuri.
const BANNED: [&str; 4] = ["Horror", "Thriller", "Crime", "War"];

pub fn genres_ok(genres: &[String]) -> bool {
    let has = |name: &str| genres.iter().any(|genre| genre.eq_ignore_ascii_case(name));
    WANTED.iter().any(|name| has(name)) && !BANNED.iter().any(|name| has(name))
}

/// Profilul ales acum e pentru copii.
pub fn is_kids() -> bool {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return false };
        let item = store.items.get(&format!("profile/{uid}"));
        item.is_some_and(|item| item.body["kids"].as_bool() == Some(true))
    })
}

/// Rândurile de pe Acasă pentru copii: filme, cele mai bine notate și seriale,
/// din fiecare gen potrivit.
pub fn kids_wanted() -> Vec<Wanted> {
    let mut wanted = Vec::new();
    for genre in WANTED {
        wanted.push(Wanted::top(&format!("genre:{genre}"), "movie", genre));
        let mut rated = Wanted::rated("movie");
        rated.title = format!("rated_genre:{genre}");
        rated.extra.push(("genre".to_string(), genre.to_string()));
        wanted.push(rated);
        wanted.push(Wanted::top(&format!("series_genre:{genre}"), "series", genre));
    }
    wanted
}

/// Doar titlurile potrivite; rândurile rămase goale pleacă.
pub fn kids_only(found: Vec<(String, Vec<Film>)>) -> Vec<(String, Vec<Film>)> {
    let mut rows = Vec::new();
    for (title, mut films) in found {
        films.retain(|film| genres_ok(&film.genres));
        if !films.is_empty() {
            rows.push((title, films));
        }
    }
    rows
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn like_the_desktop() {
        let genres = |list: &[&str]| list.iter().map(|name| name.to_string()).collect::<Vec<_>>();
        assert!(genres_ok(&genres(&["Animation", "Comedy"])));
        assert!(!genres_ok(&genres(&["Family", "Horror"])));
        assert!(!genres_ok(&genres(&["Drama"])));
        assert!(!genres_ok(&[]));
    }
}
