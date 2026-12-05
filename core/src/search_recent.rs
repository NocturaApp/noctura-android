//! Căutările sugerate sub câmpul gol, ca pe desktop (`search_hints.rs`): întâi
//! ultimele căutări ale profilului (doar cele după care a deschis un titlu, deci
//! cele care au găsit ceva), apoi, până la șase, ce e popular acum la Cinemeta.
//! Căutările stau doar pe telefon, în `searches.json`, câte o listă pe profil.

use std::collections::HashMap;
use std::fs;
use std::path::PathBuf;

use crate::net::runtime;

const MOST: usize = 6;

#[uniffi::export]
pub fn search_hints() -> Vec<String> {
    let mut hints = recent();
    if hints.len() < MOST {
        for card in runtime().block_on(crate::cinemeta::catalog("movie".into(), Vec::new())) {
            if hints.len() == MOST {
                break;
            }
            if !hints.iter().any(|known| known.eq_ignore_ascii_case(&card.name)) {
                hints.push(card.name);
            }
        }
    }
    hints
}

/// Pune căutarea prima; „spid” și apoi „spider” rămân una singură.
#[uniffi::export]
pub fn remember_search(query: String) {
    let query = query.trim().to_string();
    if query.chars().count() < 3 {
        return;
    }
    let mut all = read();
    let list = all.entry(profile()).or_default();
    let lower = query.to_lowercase();
    list.retain(|old| !lower.starts_with(&old.to_lowercase()) && !old.to_lowercase().starts_with(&lower));
    list.insert(0, query);
    list.truncate(MOST);
    let _ = fs::write(file(), serde_json::to_string(&all).unwrap_or_default());
}

fn recent() -> Vec<String> {
    read().remove(&profile()).unwrap_or_default()
}

fn profile() -> String {
    crate::store::with_store(|store| store.profile.clone().unwrap_or_default())
}

fn read() -> HashMap<String, Vec<String>> {
    serde_json::from_str(&fs::read_to_string(file()).unwrap_or_default()).unwrap_or_default()
}

fn file() -> PathBuf {
    crate::folders::data().join("searches.json")
}
