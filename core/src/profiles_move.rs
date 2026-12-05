//! Ce se întâmplă cu progresul, „Lista mea” și gusturile unui profil local la
//! legarea cu serverul, ca pe desktop (`noctura_sync_join.rs` acolo):
//! - „Unește după nume”: totul trece pe profilul serverului cu același nume;
//! - „Doar profilurile serverului”: rămâne pe telefon, dar nu pleacă la server.
//! Lucrurile unui profil au cheia „uid/…”, deci le găsim după început.

use crate::store::{Item, Store};

/// Mută lucrurile profilului `from` pe `to`. Fiecare își păstrează ora lui, ca la
/// același film să rămână ce e mai nou, de pe telefon sau de pe server.
pub fn move_items(store: &mut Store, from: &str, to: &str) {
    for old in owned_by(store, from) {
        unqueue(store, &old);
        let rest = &old.key[from.len() + 1..];
        let key = format!("{to}/{rest}");
        let id = format!("{}/{key}", old.kind);
        if store.items.get(&id).is_some_and(|known| known.changed_at >= old.changed_at) {
            continue;
        }
        let moved = Item { kind: old.kind.clone(), key, body: old.body.clone(), changed_at: old.changed_at };
        store.items.insert(id, moved.clone());
        store.outbox.push(moved);
    }
}

/// Lucrurile profilului nu mai pleacă la server; profilul însuși dispare din listă.
pub fn keep_here(store: &mut Store, uid: &str) {
    for old in owned_by(store, uid) {
        unqueue(store, &old);
    }
}

fn unqueue(store: &mut Store, old: &Item) {
    store.outbox.retain(|sent| !(sent.kind == old.kind && sent.key == old.key));
}

fn owned_by(store: &Store, uid: &str) -> Vec<Item> {
    let prefix = format!("{uid}/");
    let mut found = Vec::new();
    for item in store.items.values() {
        if item.kind != "profile" && item.key.starts_with(&prefix) {
            found.push(item.clone());
        }
    }
    found
}

#[cfg(test)]
mod tests {
    use super::*;
    use serde_json::json;

    fn item(kind: &str, key: &str, at: i64) -> Item {
        Item { kind: kind.into(), key: key.into(), body: json!({ "at": at }), changed_at: at }
    }

    #[test]
    fn newest_wins_after_moving() {
        let mut store = Store::default();
        for one in [item("progress", "a/tt1", 5), item("progress", "a/tt2", 5), item("progress", "b/tt2", 9)] {
            store.items.insert(format!("{}/{}", one.kind, one.key), one.clone());
            store.outbox.push(one);
        }
        store.outbox.retain(|sent| sent.key.starts_with("a/"));
        move_items(&mut store, "a", "b");
        assert_eq!(store.items["progress/b/tt1"].changed_at, 5);
        assert_eq!(store.items["progress/b/tt2"].changed_at, 9);
        let queued: Vec<&str> = store.outbox.iter().map(|sent| sent.key.as_str()).collect();
        assert_eq!(queued, ["b/tt1"]);
    }
}
