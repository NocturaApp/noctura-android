//! Cât s-a văzut din fiecare episod al unui serial, pentru lista de episoade de
//! pe pagina lui, ca pe desktop: o bară sub imaginea episodului început și o
//! bifă la cel terminat. Se citește din același istoric ca „Continuă vizionarea”.

use std::collections::HashMap;

use crate::progress::{SOURCE, title_id};
use crate::store::with_store;

#[derive(uniffi::Record)]
pub struct Seen {
    pub season: u32,
    pub episode: u32,
    /// Cât s-a văzut, de la 0 la 1.
    pub done: f32,
    /// Văzut până la capăt (90%).
    pub finished: bool,
}

/// `id` e serialul (`tt…`). Pentru fiecare episod contează cea mai nouă vizionare.
#[uniffi::export]
pub fn episodes_seen(id: String) -> Vec<Seen> {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return Vec::new() };
        let prefix = format!("{uid}/");
        let mut newest: HashMap<(u32, u32), (i64, Seen)> = HashMap::new();
        for item in store.of_kind("progress") {
            let body = &item.body;
            let same_title = body["source"].as_str() == Some(SOURCE) && body["source_id"].as_str() == Some(title_id(&id));
            let (Some(season), Some(episode)) = (body["season"].as_u64(), body["episode"].as_u64()) else { continue };
            if !item.key.starts_with(&prefix) || !same_title {
                continue;
            }
            let at = (season as u32, episode as u32);
            if newest.get(&at).is_some_and(|(changed, _)| *changed >= item.changed_at) {
                continue;
            }
            let duration = body["duration"].as_f64().unwrap_or(0.0);
            let position = body["position"].as_f64().unwrap_or(0.0);
            let done = if duration > 0.0 { (position / duration).clamp(0.0, 1.0) as f32 } else { 0.0 };
            let finished = body["finished"].as_bool() == Some(true);
            newest.insert(at, (item.changed_at, Seen { season: at.0, episode: at.1, done, finished }));
        }
        newest.into_values().map(|(_, seen)| seen).collect()
    })
}
