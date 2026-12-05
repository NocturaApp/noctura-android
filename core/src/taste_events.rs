//! Semnalele de gust trimise de ecrane: pagina unui titlu deschisă, un titlu
//! pornit, cât s-a văzut la ieșirea din player, pus sau scos din „Lista mea”.
//! Fiecare schimbă nota titlului (`taste_note.rs`), la fel ca pe desktop
//! (`taste_events.rs` acolo), ca Acasă să învețe și din ce face omul pe telefon.

use std::time::{SystemTime, UNIX_EPOCH};

use serde_json::json;

use crate::cards::Card;
use crate::details::Details;
use crate::taste_note::change_note;
use crate::thumbs::film;

#[uniffi::export]
pub fn title_opened(details: Details) {
    change_note(&details.id, &details.name, Some(film(&details)), |note| note.opened += 1);
}

#[uniffi::export]
pub fn title_played(details: Details) {
    change_note(&details.id, &details.name, Some(film(&details)), |note| note.plays += 1);
}

/// La ieșirea din player: până unde a ajuns, din toată durata (în secunde).
#[uniffi::export]
pub fn title_watched(id: String, name: String, position: f64, duration: f64) {
    if duration <= 0. || position <= 0. {
        return;
    }
    change_note(&id, &name, None, |note| {
        note.reached = note.reached.max(position / duration);
        note.seconds = note.seconds.max(position);
    });
}

/// Din „Lista mea”: scos după ce fusese pus spune și el ceva (`unlisted`).
pub fn title_listed(card: &Card, on: bool) {
    let film = json!({
        "id": card.id, "kind": card.kind, "title": card.name, "year": card.year,
        "poster": card.poster, "genres": card.genres, "rating": card.rating,
    });
    change_note(&card.id, &card.name, Some(film), |note| {
        note.unlisted = note.listed && !on;
        note.listed = on;
    });
}

pub fn now_s() -> u64 {
    SystemTime::now().duration_since(UNIX_EPOCH).unwrap_or_default().as_secs()
}
