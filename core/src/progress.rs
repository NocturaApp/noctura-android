//! Cât a văzut omul din fiecare film, ca „Redă” să continue de unde a rămas,
//! pe telefon sau pe calculator. Forma e a desktopului: cheia e profilul plus
//! fișierul din torrent, iar filmul e „văzut” de la 90% încolo.

use serde_json::json;

use crate::store::{Store, with_store};

const FINISHED_AT: f64 = 0.9;
/// Sub jumătate de minut nu merită să întrebăm de unde continuăm.
const WORTH_RESUMING: f64 = 30.0;

#[derive(uniffi::Record)]
pub struct Watched {
    /// `movie` sau `series`, cum vine de la Cinemeta.
    pub kind: String,
    /// Id-ul de la Cinemeta (`tt…`, la episoade `tt…:1:3`).
    pub id: String,
    pub name: String,
    pub poster: Option<String>,
    pub info_hash: String,
    pub file_index: u32,
    pub season: Option<u32>,
    pub episode: Option<u32>,
    pub position: f64,
    pub duration: f64,
}

#[uniffi::export]
pub fn save_progress(watched: Watched) {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return };
        let finished = watched.duration > 0.0 && watched.position >= watched.duration * FINISHED_AT;
        let kind = if watched.season.is_some() { "episode" } else { "movie" };
        let body = json!({
            "kind": kind, "name": watched.name, "poster": watched.poster.unwrap_or_default(),
            "source": "cinemeta", "source_id": watched.id,
            "infohash": watched.info_hash, "file_index": watched.file_index, "file_name": "", "magnet": "",
            "season": watched.season, "episode": watched.episode,
            "position": watched.position, "duration": watched.duration, "finished": finished,
        });
        let key = format!("{uid}/{}:{}", watched.info_hash, watched.file_index);
        store.put("progress", &key, body);
    })
}

/// Secunda de la care continuăm; 0 pentru un film nou sau deja văzut. Căutăm
/// întâi exact fișierul pornit, apoi orice fișier al aceluiași titlu.
#[uniffi::export]
pub fn resume_at(info_hash: String, file_index: u32, id: String) -> f64 {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return 0.0 };
        let exact = format!("progress/{uid}/{info_hash}:{file_index}");
        if let Some(item) = store.items.get(&exact) {
            return position(&item.body);
        }
        newest_for_title(store, &uid, &id)
    })
}

fn newest_for_title(store: &Store, uid: &str, id: &str) -> f64 {
    let prefix = format!("{uid}/");
    let mut found = None;
    for item in store.of_kind("progress") {
        if item.key.starts_with(&prefix) && item.body["source_id"].as_str() == Some(id) {
            if found.is_none_or(|(at, _)| item.changed_at > at) {
                found = Some((item.changed_at, position(&item.body)));
            }
        }
    }
    found.map(|(_, seconds)| seconds).unwrap_or(0.0)
}

fn position(body: &serde_json::Value) -> f64 {
    let seconds = body["position"].as_f64().unwrap_or(0.0);
    if body["finished"].as_bool() == Some(true) || seconds < WORTH_RESUMING {
        return 0.0;
    }
    seconds
}
