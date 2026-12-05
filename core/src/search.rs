//! Căutarea: textul omului trimis la Cinemeta, separat pentru filme și seriale,
//! ca pe desktop. Rezultatele vin ca două rânduri de postere, cu titlul ca cod
//! pe care Kotlin îl traduce.

use crate::cards::Row;
use crate::rows::{Wanted, fetch_rows};

/// Sub două litere Cinemeta răspunde cu orice; nu-l deranjăm degeaba.
const SHORTEST: usize = 2;

#[uniffi::export]
pub fn search(query: String) -> Vec<Row> {
    let query = query.trim().to_string();
    if query.chars().count() < SHORTEST {
        return Vec::new();
    }
    let mut wanted = Vec::new();
    for (title, kind) in [("movies", "movie"), ("series", "series")] {
        let extra = vec![("search".to_string(), query.clone())];
        let (link, catalog) = (crate::cinemeta::LINK.to_string(), "top".to_string());
        wanted.push(Wanted { title: title.to_string(), link, kind: kind.to_string(), catalog, extra });
    }
    fetch_rows(wanted)
}
