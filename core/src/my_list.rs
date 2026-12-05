//! „Lista mea”: titlurile puse deoparte ca să le vezi mai târziu, aceleași pe
//! telefon și pe calculator. Fiecare titlu e un rând „list” în jurnalul de
//! sincronizare, cu cheia profil/id și conținutul `{on, item}` în forma
//! desktopului (`my_list_form.rs` acolo); scos din listă rămâne `{on: false}`,
//! ca scoaterea să ajungă și pe celelalte dispozitive.

use std::cmp::Reverse;

use serde_json::{Value, json};

use crate::cards::Card;
use crate::store::with_store;

/// Lista profilului ales, cel mai nou titlu primul, ca pe Netflix.
#[uniffi::export]
pub fn my_list() -> Vec<Card> {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return Vec::new() };
        let prefix = format!("{uid}/");
        let mut mine = Vec::new();
        for item in store.of_kind("list") {
            if item.key.starts_with(&prefix) && item.body["on"].as_bool() == Some(true) {
                mine.push(item);
            }
        }
        mine.sort_by_key(|item| Reverse(item.changed_at));
        let mut cards = Vec::new();
        for item in mine {
            if let Some(card) = card_of(&item.body["item"]) {
                cards.push(card);
            }
        }
        cards
    })
}

#[uniffi::export]
pub fn set_in_my_list(card: Card, on: bool) {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return };
        let body = if on { json!({ "on": true, "item": saved(&card) }) } else { json!({ "on": false }) };
        store.put("list", &format!("{uid}/{}", card.id), body);
    });
    crate::taste_events::title_listed(&card, on);
}

/// Forma desktopului pentru un titlu dintr-un add-on, cu posterul ca imagine.
fn saved(card: &Card) -> Value {
    json!({
        "source": "addon", "kind": card.kind, "id": card.id, "title": card.name,
        "art": "poster", "picture": card.poster.clone().unwrap_or_default(),
    })
}

/// Titlurile din Internet Archive puse în listă pe calculator nu au încă de
/// unde porni pe telefon, așa că nu le arătăm aici; pe calculator rămân.
fn card_of(saved: &Value) -> Option<Card> {
    if saved["source"].as_str() != Some("addon") {
        return None;
    }
    let picture = saved["picture"].as_str().unwrap_or_default();
    let poster = if saved["art"].as_str() == Some("poster") && !picture.is_empty() { Some(picture.to_string()) } else { None };
    Some(Card {
        id: saved["id"].as_str()?.to_string(),
        kind: saved["kind"].as_str().unwrap_or("movie").to_string(),
        name: saved["title"].as_str().unwrap_or_default().to_string(),
        poster,
        year: None,
        rating: None,
        genres: Vec::new(),
    })
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn a_title_saved_on_the_phone_reads_back_the_same() {
        let card = Card {
            id: "tt0013442".to_string(),
            kind: "movie".to_string(),
            name: "Nosferatu".to_string(),
            poster: Some("https://example.com/p.jpg".to_string()),
            year: None,
            rating: None,
            genres: Vec::new(),
        };
        let back = card_of(&saved(&card)).unwrap();
        assert_eq!(back.id, "tt0013442");
        assert_eq!(back.name, "Nosferatu");
        assert_eq!(back.poster.as_deref(), Some("https://example.com/p.jpg"));
    }

    #[test]
    fn archive_titles_from_the_computer_stay_off_the_phone() {
        let saved = json!({ "source": "archive", "id": "nosferatu", "title": "Nosferatu", "art": "thumb", "picture": "nosferatu" });
        assert!(card_of(&saved).is_none());
    }
}
