//! Ce se întâmplă cu profilurile telefonului când îl legăm de server. Ca pe
//! desktop, „după nume”: un profil local cu același nume ca unul de pe server
//! devine acela, iar profilul „Eu” făcut singur la prima pornire, încă
//! nefolosit, dispare în loc să apară pe toate dispozitivele. Progresul lui trece
//! pe profilul serverului (`profiles_move.rs`). Cu „Doar profilurile serverului”
//! ales la legare, profilurile telefonului se ascund toate, dacă serverul are deja.

use crate::profiles::{FIRST, live};
use crate::profiles_move::{keep_here, move_items};
use crate::store::{Store, with_store};

pub fn merge_after_link() {
    with_store(|store| {
        let local: Vec<String> = store.outbox.iter().filter(|item| item.kind == "profile").map(|item| item.key.clone()).collect();
        // Un server fără profiluri le primește pe ale noastre, oricare ar fi alegerea.
        let only_server = store.only_server && local.len() < live(store).len();
        for uid in local {
            let Some(name) = name_of(store, &uid) else { continue };
            let twin = server_profile_named(store, &name);
            let unused = name == FIRST && !has_progress(store, &uid);
            if twin.is_none() && !unused && !only_server {
                continue;
            }
            match &twin {
                Some(twin) if !only_server => move_items(store, &uid, twin),
                _ => keep_here(store, &uid),
            }
            forget(store, &uid);
            if store.profile.as_deref() == Some(uid.as_str()) {
                store.profile = twin;
            }
        }
    });
}

fn name_of(store: &Store, uid: &str) -> Option<String> {
    let item = store.items.get(&format!("profile/{uid}"))?;
    Some(item.body["name"].as_str()?.to_string())
}

/// Un profil de pe server cu același nume: unul care nu e în coada noastră.
fn server_profile_named(store: &Store, name: &str) -> Option<String> {
    for item in live(store) {
        let local = store.outbox.iter().any(|sent| sent.kind == "profile" && sent.key == item.key);
        if !local && item.body["name"].as_str() == Some(name) {
            return Some(item.key.clone());
        }
    }
    None
}

fn has_progress(store: &Store, uid: &str) -> bool {
    let prefix = format!("{uid}/");
    store.of_kind("progress").iter().any(|item| item.key.starts_with(&prefix))
}

/// Profilul n-a ajuns niciodată la server, deci îl scoatem doar de pe telefon.
fn forget(store: &mut Store, uid: &str) {
    store.items.remove(&format!("profile/{uid}"));
    store.outbox.retain(|item| !(item.kind == "profile" && item.key == uid));
}
