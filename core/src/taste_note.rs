//! Ce a făcut profilul cu fiecare titlu atins: deschis, pornit, cât a văzut, pus în
//! „Lista mea”, 👍 sau 👎. E „nota” de pe desktop (`taste.rs` acolo), în același
//! rând „taste” cu cheia profil/film:id și conținutul `{note, film}`, deci
//! gusturile se adună de pe toate dispozitivele. Din note iese profilul de gust
//! (`noctura_core::profile`), iar din el rândurile personale de pe Acasă.

use std::cmp::Reverse;

use noctura_core::taste::Taste;
use serde_json::{Value, json};

use crate::film::Film;
use crate::store::with_store;
use crate::taste_start::start_taste;

pub use noctura_core::taste::Note;

/// O notă și titlul ei, cum le-a scris dispozitivul care l-a atins.
pub struct Touched {
    pub note: Note,
    pub film: Option<Film>,
}

/// Toate notele profilului ales.
fn touched() -> Vec<Touched> {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return Vec::new() };
        let prefix = format!("taste/{uid}/film:");
        let mut found = Vec::new();
        // Cheile sunt în ordine, deci notele profilului stau una lângă alta.
        for (key, item) in store.items.range(prefix.clone()..) {
            if !key.starts_with(&prefix) {
                break;
            }
            let Ok(note) = serde_json::from_value::<Note>(item.body["note"].clone()) else { continue };
            let film = serde_json::from_value::<Film>(item.body["film"].clone()).ok();
            found.push(Touched { note, film });
        }
        found
    })
}

/// Gusturile profilului ales în forma desktopului, din care `noctura_core` scoate
/// profilul de gust și rândurile de pe Acasă: notele (cea mai nouă prima), ce
/// știm despre fiecare titlu atins și ce a ales omul la configurare.
pub fn taste_now() -> Taste {
    let mut taste = Taste::default();
    for one in touched() {
        if let Some(film) = one.film {
            taste.facts.insert(one.note.id.clone(), film);
        }
        taste.films.push(one.note);
    }
    taste.films.sort_by_key(|note| Reverse(note.last));
    let start = start_taste();
    taste.genres = start.genres;
    taste.eras = start.eras;
    taste
}

/// Schimbă nota titlului (sau face una nouă) și o trimite la sincronizare.
/// `film` e ce știm despre titlu; fără el rămâne ce era scris.
pub fn change_note(id: &str, title: &str, film: Option<Value>, change: impl FnOnce(&mut Note)) {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return };
        let key = format!("{uid}/film:{id}");
        let old = store.items.get(&format!("taste/{key}")).map(|item| item.body.clone());
        let old = old.unwrap_or(Value::Null);
        let mut note: Note = serde_json::from_value(old["note"].clone()).unwrap_or_default();
        note.id = id.to_string();
        note.title = title.to_string();
        note.last = crate::taste_events::now_s();
        change(&mut note);
        let film = merged(old["film"].clone(), film.unwrap_or(Value::Null));
        store.put("taste", &key, json!({ "note": note, "film": film }));
    })
}

/// Ce știm deja rămâne unde noul nu spune nimic: „Lista mea” nu știe actorii,
/// dar nu trebuie să-i șteargă pe cei scriși la deschiderea paginii.
fn merged(old: Value, new: Value) -> Value {
    let Value::Object(mut known) = old else { return new };
    let Value::Object(fresh) = new else { return Value::Object(known) };
    for (field, value) in fresh {
        let empty = value.is_null() || value.as_array().is_some_and(|list| list.is_empty());
        if !empty {
            known.insert(field, value);
        }
    }
    Value::Object(known)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn known_facts_stay() {
        let old = json!({ "id": "tt1", "cast": ["A"], "year": 1999 });
        let new = json!({ "id": "tt1", "cast": [], "year": null, "title": "X" });
        assert_eq!(merged(old, new), json!({ "id": "tt1", "cast": ["A"], "year": 1999, "title": "X" }));
    }
}
