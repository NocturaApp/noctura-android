//! Căutarea: textul omului trimis la Cinemeta, separat pentru filme și seriale,
//! ca pe desktop. Rezultatele vin ca două rânduri de postere, cu titlul ca cod
//! pe care Kotlin îl traduce.

use crate::cards::Row;

/// Sub două litere Cinemeta răspunde cu orice; nu-l deranjăm degeaba.
const SHORTEST: usize = 2;

#[uniffi::export]
pub fn search(query: String) -> Vec<Row> {
    let query = query.trim().to_string();
    if query.chars().count() < SHORTEST {
        return Vec::new();
    }
    let extra = vec![("search".to_string(), query)];
    crate::rows::fetch_rows(vec![
        ("movies", "movie", extra.clone()),
        ("series", "series", extra),
    ])
}
