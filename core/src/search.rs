//! Căutarea, ca pe desktop (`addon_search.rs`): textul omului merge la Cinemeta,
//! separat pentru filme și seriale, și la fiecare add-on instalat care are un
//! catalog în care se poate căuta, plus Internet Archive (`archive_search.rs`).
//! Fiecare add-on are rândul lui, cu numele lui.
//! Ecranul arată și câte surse a întrebat și câte au răspuns.

use std::collections::HashSet;

use crate::cards::{Card, Row};
use crate::catalog_films::try_catalog_films;
use crate::cinemeta::LINK;
use crate::film::card_of;
use crate::net::runtime;

/// Sub două litere Cinemeta răspunde cu orice; nu-l deranjăm degeaba.
const SHORTEST: usize = 2;

#[derive(uniffi::Record, Default)]
pub struct Found {
    pub rows: Vec<Row>,
    /// Câte surse (Cinemeta și add-on-urile) au fost întrebate și câte au răspuns.
    pub asked: u32,
    pub answered: u32,
}

/// Un loc de căutat: rândul în care intră, add-on-ul și catalogul lui.
struct Place {
    title: String,
    link: String,
    kind: String,
    catalog: String,
}

#[uniffi::export]
pub fn search(query: String) -> Found {
    let query = query.trim().to_string();
    if query.chars().count() < SHORTEST {
        return Found::default();
    }
    let mut tasks = Vec::new();
    for place in places() {
        let extra = vec![("search".to_string(), query.clone())];
        let asked = try_catalog_films(place.link.clone(), place.kind.clone(), place.catalog.clone(), extra);
        tasks.push((place, runtime().spawn(asked)));
    }
    let archive = crate::archive_search::archive_wanted()
        .then(|| runtime().spawn(crate::archive_search::archive_films(crate::archive_search::in_title(&query))));
    let (mut asked, mut answered) = (HashSet::new(), HashSet::new());
    let mut rows = Vec::new();
    for (place, task) in tasks {
        asked.insert(place.link.clone());
        let Ok(Ok(films)) = runtime().block_on(task) else { continue };
        answered.insert(place.link.clone());
        add(&mut rows, place.title, films.iter().map(card_of).collect());
    }
    // Internet Archive la urmă: filmele libere sunt o completare, nu ce caută omul întâi.
    if let Some(task) = archive {
        asked.insert(crate::archive::SOURCE.to_string());
        if let Ok(Ok(films)) = runtime().block_on(task) {
            answered.insert(crate::archive::SOURCE.to_string());
            add(&mut rows, format!("text:{}", crate::archive::SOURCE_NAME), films.iter().map(card_of).collect());
        }
    }
    if crate::kids::is_kids() {
        for row in rows.iter_mut() {
            row.cards = crate::kids_search::kids_cards(std::mem::take(&mut row.cards));
        }
    }
    rows.retain(|row| !row.cards.is_empty());
    Found { rows, asked: asked.len() as u32, answered: answered.len() as u32 }
}

/// Cinemeta pentru filme și seriale, apoi cataloagele cu căutare ale add-on-urilor.
/// Doar filme și seriale: pagina titlului și playerul nu știu alte feluri.
fn places() -> Vec<Place> {
    let cinemeta = |title: &str, kind: &str| Place { title: title.into(), link: LINK.into(), kind: kind.into(), catalog: "top".into() };
    let mut places = vec![cinemeta("movies", "movie"), cinemeta("series", "series")];
    // La copii doar Cinemeta: el știe genurile, după care alegem ce e potrivit.
    let others = if crate::kids::is_kids() { Vec::new() } else { crate::addons_store::load() };
    for addon in others {
        if addon.link == LINK {
            continue;
        }
        for catalog in addon.manifest.search_catalogs() {
            if catalog.kind == "movie" || catalog.kind == "series" {
                let title = format!("text:{}", addon.manifest.name);
                places.push(Place { title, link: addon.link.clone(), kind: catalog.kind, catalog: catalog.id });
            }
        }
    }
    places
}

/// Filmele și serialele aceluiași add-on merg în același rând, o dată fiecare.
fn add(rows: &mut Vec<Row>, title: String, cards: Vec<Card>) {
    let index = match rows.iter().position(|row: &Row| row.title == title) {
        Some(index) => index,
        None => {
            rows.push(Row { title, cards: Vec::new(), more: Vec::new() });
            rows.len() - 1
        }
    };
    for card in cards {
        if !rows[index].cards.iter().any(|known| known.id == card.id) {
            rows[index].cards.push(card);
        }
    }
}
