//! Mai multe rânduri cerute deodată de la Cinemeta, pentru Acasă și Căutare:
//! toate cererile pleacă împreună, iar rândurile rămân în ordinea cerută.
//! Cele goale (eroare sau niciun rezultat) nu ajung pe ecran.

use crate::cards::Row;
use crate::cinemeta;
use crate::net::runtime;

/// Fiecare rând: titlul de pe ecran, tipul și parametrii catalogului.
pub fn fetch_rows(wanted: Vec<(&str, &str, Vec<(String, String)>)>) -> Vec<Row> {
    let mut tasks = Vec::new();
    for (title, kind, extra) in wanted {
        let task = runtime().spawn(cinemeta::catalog(kind.to_string(), extra));
        tasks.push((title, task));
    }
    let mut rows = Vec::new();
    for (title, task) in tasks {
        let cards = runtime().block_on(task).unwrap_or_default();
        if !cards.is_empty() {
            rows.push(Row {
                title: title.to_string(),
                cards,
            });
        }
    }
    rows
}
