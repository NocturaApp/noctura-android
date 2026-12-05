//! 👍 / 👎 pe pagina unui titlu, ca pe desktop (`thumb.rs` acolo). Aprecierea
//! stă în „nota” titlului din gusturile profilului: un rând „taste” cu cheia
//! profil/film:id și conținutul `{note, film}`. Desktopul o citește la fel, deci
//! un 👍 dat pe telefon îi schimbă și recomandările de pe calculator.

use std::time::{SystemTime, UNIX_EPOCH};

use serde_json::{Value, json};

use crate::details::Details;
use crate::store::with_store;

/// „up”, „down” sau „none”.
#[uniffi::export]
pub fn thumb_of(id: String) -> String {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return "none".to_string() };
        let Some(item) = store.items.get(&format!("taste/{uid}/film:{id}")) else { return "none".to_string() };
        let note = &item.body["note"];
        if note["liked"].as_bool() == Some(true) {
            return "up".to_string();
        }
        if note["disliked"].as_bool() == Some(true) {
            return "down".to_string();
        }
        "none".to_string()
    })
}

/// Pune aprecierea; restul notei (de câte ori a fost deschis, cât s-a văzut) rămâne.
#[uniffi::export]
pub fn set_thumb(details: Details, thumb: String) {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return };
        let key = format!("{uid}/film:{}", details.id);
        let old = store.items.get(&format!("taste/{key}")).map(|item| item.body["note"].clone());
        let note = rated(old.unwrap_or(Value::Null), &details, &thumb, now_s());
        store.put("taste", &key, json!({ "note": note, "film": film(&details) }));
    })
}

fn rated(mut note: Value, details: &Details, thumb: &str, now: u64) -> Value {
    if !note.is_object() {
        note = json!({});
    }
    note["id"] = json!(details.id);
    note["title"] = json!(details.name);
    note["last"] = json!(now);
    note["liked"] = json!(thumb == "up");
    note["disliked"] = json!(thumb == "down");
    note
}

/// Ce știe desktopul despre titlu (`film.rs` acolo), ca să-l poată cântări.
pub fn film(details: &Details) -> Value {
    json!({
        "id": details.id, "kind": details.kind, "title": details.name, "year": details.year,
        "poster": details.poster, "genres": details.genres, "cast": details.cast,
        "directors": details.directors, "rating": details.rating,
    })
}

fn now_s() -> u64 {
    SystemTime::now().duration_since(UNIX_EPOCH).unwrap_or_default().as_secs()
}

#[cfg(test)]
mod tests {
    use super::*;

    fn heat() -> Details {
        Details {
            id: "tt0113277".into(), kind: "movie".into(), name: "Heat".into(), poster: None, background: None,
            logo: None, description: None, year: Some(1995), minutes: None, rating: None, genres: Vec::new(),
            cast: Vec::new(), directors: Vec::new(), episodes: Vec::new(),
        }
    }

    #[test]
    fn a_thumb_keeps_the_rest_of_the_note() {
        let old = json!({ "id": "tt0113277", "opened": 3, "liked": true });
        let note = rated(old, &heat(), "down", 50);
        assert_eq!(note["opened"], 3);
        assert_eq!(note["liked"], false);
        assert_eq!(note["disliked"], true);
        assert_eq!(note["last"], 50);
    }
}
