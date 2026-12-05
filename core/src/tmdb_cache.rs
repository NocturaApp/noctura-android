//! Titlurile traduse de la TMDB (`tmdb.rs`), ținute pe disc într-un fișier pe
//! limbă (`tmdb-ro.json`), ca o pagină deschisă a doua oară să nu mai aștepte
//! după rețea. Se pun peste detaliile de la Cinemeta doar unde TMDB are text.

use std::collections::HashMap;
use std::fs;
use std::path::PathBuf;

use crate::details::Details;
use crate::tmdb::{Local, find_local};

/// Codul TMDB al limbii aplicației; `None` la engleză, unde Cinemeta ajunge.
fn tmdb_language() -> Option<String> {
    let code = crate::source_lang::app_language();
    match code.as_str() {
        "" | "en" => None,
        // Android scrie indoneziana „in”; TMDB, ca ISO, „id”.
        "in" => Some("id".to_string()),
        _ => Some(code),
    }
}

pub fn localize(details: &mut Details) {
    let Some(language) = tmdb_language() else { return };
    if !details.id.starts_with("tt") {
        return;
    }
    let mut cache = read(&language);
    let local = match cache.get(&details.id) {
        Some(local) => local.clone(),
        None => {
            let Some(local) = find_local(&details.id, &language) else { return };
            cache.insert(details.id.clone(), local.clone());
            write(&language, &cache);
            local
        }
    };
    if !local.title.is_empty() {
        details.name = local.title;
    }
    if !local.about.is_empty() {
        details.description = Some(local.about);
    }
}

fn file(language: &str) -> PathBuf {
    crate::folders::data().join(format!("tmdb-{language}.json"))
}

fn read(language: &str) -> HashMap<String, Local> {
    let text = fs::read_to_string(file(language)).unwrap_or_default();
    serde_json::from_str(&text).unwrap_or_default()
}

fn write(language: &str, cache: &HashMap<String, Local>) {
    if let Err(error) = fs::write(file(language), serde_json::to_string(cache).unwrap_or_default()) {
        eprintln!("noctura: traducerile TMDB nu s-au salvat: {error}");
    }
}
