//! Mai multe rânduri cerute deodată de la Cinemeta, pentru Acasă și Căutare:
//! toate cererile pleacă împreună, iar rândurile rămân în ordinea cerută.
//! Cele goale (eroare sau niciun rezultat) nu ajung pe ecran.

use crate::cards::Row;
use crate::cinemeta;
use crate::net::runtime;

/// Un rând cerut: codul titlului (tradus în Kotlin, `CoreText.kt`), tipul,
/// catalogul Cinemeta („top” sau „imdbRating”) și parametrii lui.
pub struct Wanted {
    pub title: String,
    pub kind: String,
    pub catalog: &'static str,
    pub extra: Vec<(String, String)>,
}

impl Wanted {
    /// Cele mai populare, eventual dintr-un gen.
    pub fn top(title: &str, kind: &str, genre: &str) -> Wanted {
        let mut extra = Vec::new();
        if !genre.is_empty() {
            extra.push(("genre".to_string(), genre.to_string()));
        }
        Wanted { title: title.to_string(), kind: kind.to_string(), catalog: "top", extra }
    }

    /// Cele mai bine notate pe IMDb.
    pub fn rated(kind: &str) -> Wanted {
        Wanted { title: format!("rated_{kind}"), kind: kind.to_string(), catalog: "imdbRating", extra: Vec::new() }
    }
}

pub fn fetch_rows(wanted: Vec<Wanted>) -> Vec<Row> {
    let mut tasks = Vec::new();
    for row in wanted {
        let task = runtime().spawn(cinemeta::catalog_of(row.kind, row.catalog, row.extra));
        tasks.push((row.title, task));
    }
    let mut rows = Vec::new();
    for (title, task) in tasks {
        let cards = runtime().block_on(task).unwrap_or_default();
        if !cards.is_empty() {
            rows.push(Row { title, cards });
        }
    }
    rows
}
