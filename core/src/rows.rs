//! Mai multe rânduri cerute deodată de la Cinemeta, pentru Acasă și Căutare:
//! toate cererile pleacă împreună, iar rândurile rămân în ordinea cerută.
//! Cele goale (eroare sau niciun rezultat) nu ajung pe ecran. Titlurile vin ca
//! `Film`, cu actori și regizori, ca Acasă să le poată cântări (`home_taste.rs`).

use crate::cards::Row;
use crate::catalog_films::catalog_films;
use crate::cinemeta::LINK;
use crate::film::Film;
use crate::net::runtime;

/// Un rând cerut: codul titlului (tradus în Kotlin, `CoreText.kt`), add-on-ul
/// (Cinemeta, dacă nu e altul), tipul, catalogul („top”, „imdbRating”, „year”)
/// și parametrii lui.
pub struct Wanted {
    pub title: String,
    pub link: String,
    pub kind: String,
    pub catalog: String,
    pub extra: Vec<(String, String)>,
}

impl Wanted {
    /// Cele mai populare, eventual dintr-un gen.
    pub fn top(title: &str, kind: &str, genre: &str) -> Wanted {
        let mut extra = Vec::new();
        if !genre.is_empty() {
            extra.push(("genre".to_string(), genre.to_string()));
        }
        Wanted { title: title.to_string(), link: LINK.to_string(), kind: kind.to_string(), catalog: "top".to_string(), extra }
    }

    /// Cele mai bine notate pe IMDb.
    pub fn rated(kind: &str) -> Wanted {
        let (link, catalog) = (LINK.to_string(), "imdbRating".to_string());
        Wanted { title: format!("rated_{kind}"), link, kind: kind.to_string(), catalog, extra: Vec::new() }
    }

    /// Filmele unui an; rândul poartă numele deceniului („era:1990”). Tot ce e
    /// dinainte de 1970 intră la „Clasice” („era:1960”, `home_eras.rs`).
    pub fn year(year: u32) -> Wanted {
        let extra = vec![("genre".to_string(), year.to_string())];
        let (link, catalog) = (LINK.to_string(), "year".to_string());
        Wanted { title: format!("era:{}", (year / 10 * 10).max(1960)), link, kind: "movie".to_string(), catalog, extra }
    }
}

/// Rândurile ca titluri și postere, pentru Căutare.
pub fn fetch_rows(wanted: Vec<Wanted>) -> Vec<Row> {
    let mut rows = Vec::new();
    for (title, films) in fetch_films(wanted) {
        let cards = films.iter().map(Film::card).collect();
        rows.push(Row { title, cards, more: Vec::new() });
    }
    rows
}

pub fn fetch_films(wanted: Vec<Wanted>) -> Vec<(String, Vec<Film>)> {
    let mut tasks = Vec::new();
    for row in wanted {
        let task = runtime().spawn(catalog_films(row.link, row.kind, row.catalog, row.extra));
        tasks.push((row.title, task));
    }
    let mut rows = Vec::new();
    for (title, task) in tasks {
        let films = runtime().block_on(task).unwrap_or_default();
        if !films.is_empty() {
            rows.push((title, films));
        }
    }
    rows
}
