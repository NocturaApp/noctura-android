//! Sursa aleasă de om, ținută minte per titlu, ca pe desktop (`noctura_chosen.rs`):
//! o atingere în „Altă sursă” o scrie, iar „Redă” o pornește data viitoare, dacă
//! add-on-urile o mai dau. La seriale ținem minte torrentul: un pachet cu tot
//! sezonul dă și episodul următor, cu alt fișier din același torrent.

use serde_json::json;

use crate::progress::title_id;
use crate::store::with_store;

/// Ce deosebește o sursă de alta: torrentul cu fișierul lui, altfel linkul.
pub fn key_of(link: &str, file_idx: Option<u32>) -> String {
    match (info_hash(link), file_idx) {
        (Some(hash), Some(index)) => format!("{hash}:{index}"),
        (Some(hash), None) => hash,
        _ => link.to_string(),
    }
}

/// `None` uită alegerea: titlul se întoarce la alegerea automată.
#[uniffi::export]
pub fn remember_source(id: String, key: Option<String>) {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return };
        store.put("chosen", &format!("{uid}/{}", title_id(&id)), json!({ "version": key }));
    })
}

/// Cheia aleasă pentru titlu (`tt…`, sau episodul, din care luăm serialul).
pub fn chosen_key(id: &str) -> Option<String> {
    with_store(|store| {
        let uid = store.profile.clone()?;
        let item = store.items.get(&format!("chosen/{uid}/{}", title_id(id)))?;
        item.body["version"].as_str().map(String::from)
    })
}

/// Aceeași sursă, sau același torrent la alt episod.
pub fn same(chosen: &str, key: &str) -> bool {
    chosen == key || torrent_of(chosen).is_some() && torrent_of(chosen) == torrent_of(key)
}

/// Infohash-ul din cheie; `None` la linkuri, care nu încep cu un infohash.
fn torrent_of(key: &str) -> Option<&str> {
    let hash = key.split(':').next()?;
    let looks_like_hash = hash.len() >= 32 && hash.chars().all(|c| c.is_ascii_alphanumeric());
    looks_like_hash.then_some(hash)
}

/// Infohash-ul dintr-un magnet, cu litere mici.
fn info_hash(link: &str) -> Option<String> {
    let start = link.find("urn:btih:")? + "urn:btih:".len();
    let rest = &link[start..];
    let end = rest.find('&').unwrap_or(rest.len());
    Some(rest[..end].to_lowercase())
}

#[cfg(test)]
mod tests {
    use super::*;

    const HASH: &str = "0123456789abcdef0123456789abcdef01234567";

    #[test]
    fn keeps_the_season_pack() {
        let magnet = format!("magnet:?xt=urn:btih:{}&dn=x", HASH.to_uppercase());
        assert_eq!(key_of(&magnet, Some(3)), format!("{HASH}:3"));
        assert!(same(&format!("{HASH}:3"), &format!("{HASH}:5")));
        assert!(!same("https://a.b/1.mkv", "https://a.b/2.mkv"));
    }
}
