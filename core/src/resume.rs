//! „Continuă vizionarea”: titlurile începute de profilul ales, cel mai nou
//! primul, ca rândul de pe desktop (`history_shelf.rs`). Un titlu apare o
//! singură dată, cu episodul văzut ultima oară. Filmele terminate lipsesc; cele
//! de pe Internet Archive au id-ul `ia:…` (`archive.rs`).

use std::cmp::Reverse;

use crate::progress::{SOURCE, title_id};
use crate::store::{Item, Store, with_store};

/// Cât de lung e rândul; pe desktop sunt tot cam atâtea.
const LIMIT: usize = 20;

#[derive(uniffi::Record)]
pub struct Resume {
    /// `movie` sau `series`.
    pub kind: String,
    /// Id-ul titlului la Cinemeta, pentru pagina lui.
    pub id: String,
    /// Ce pornește playerul: filmul sau episodul (`tt…:1:3`).
    pub play_id: String,
    pub name: String,
    pub poster: Option<String>,
    pub season: Option<u32>,
    pub episode: Option<u32>,
    /// Cât s-a văzut, de la 0 la 1, pentru bara de sub poster.
    pub done: f32,
    /// Minutele rămase, ca pe desktop („96 min rămase”).
    pub minutes_left: u32,
    /// Văzut până la capăt (90%), pentru istoric.
    pub finished: bool,
    /// Când s-a uitat ultima oară, în milisecunde.
    pub watched_at: i64,
    /// Telefonul îl poate porni: vine din add-on-uri, nu din Internet Archive.
    pub playable: bool,
}

#[uniffi::export]
pub fn continue_watching() -> Vec<Resume> {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return Vec::new() };
        let mut newest = newest_per_title(store, &uid);
        newest.retain(|item| item.body["finished"].as_bool() != Some(true));
        newest.sort_by_key(|item| Reverse(item.changed_at));
        newest.into_iter().take(LIMIT).map(resume).collect()
    })
}

/// Unde a rămas profilul la un titlu, pentru butonul „Continuă” de pe pagina lui.
#[uniffi::export]
pub fn resume_title(id: String) -> Option<Resume> {
    continue_watching().into_iter().find(|resume| resume.id == id)
}

fn newest_per_title<'a>(store: &'a Store, uid: &str) -> Vec<&'a Item> {
    let prefix = format!("{uid}/");
    let mut newest: Vec<&Item> = Vec::new();
    for item in store.of_kind("progress") {
        if !item.key.starts_with(&prefix) || !playable(&item.body) {
            continue;
        }
        let same = newest.iter().position(|seen| seen.body["source_id"] == item.body["source_id"]);
        match same {
            Some(at) if newest[at].changed_at < item.changed_at => newest[at] = item,
            Some(_) => {}
            None => newest.push(item),
        }
    }
    newest
}

pub fn resume(item: &Item) -> Resume {
    let body = &item.body;
    let source_id = body["source_id"].as_str().unwrap_or("");
    let id = match body["source"].as_str() == Some(crate::archive::SOURCE) {
        true => crate::archive::title_id(source_id),
        false => title_id(source_id).to_string(),
    };
    let season = body["season"].as_u64().map(|n| n as u32);
    let episode = body["episode"].as_u64().map(|n| n as u32);
    let play_id = match (season, episode) {
        (Some(s), Some(e)) => format!("{id}:{s}:{e}"),
        _ => id.clone(),
    };
    let (position, duration) = (body["position"].as_f64().unwrap_or(0.0), body["duration"].as_f64().unwrap_or(0.0));
    let done = if duration > 0.0 { (position / duration).clamp(0.0, 1.0) as f32 } else { 0.0 };
    let minutes_left = ((duration - position).max(0.0) / 60.0).ceil() as u32;
    let poster = body["poster"].as_str().filter(|url| !url.is_empty()).map(String::from);
    Resume {
        kind: body["kind"].as_str().unwrap_or("movie").to_string(),
        name: body["name"].as_str().unwrap_or("").to_string(),
        finished: body["finished"].as_bool() == Some(true),
        watched_at: item.changed_at,
        playable: playable(body),
        id, play_id, poster, season, episode, done, minutes_left,
    }
}

/// Ce poate porni telefonul: titlurile din add-on-uri și cele de pe Internet Archive.
fn playable(body: &serde_json::Value) -> bool {
    let source = body["source"].as_str();
    source == Some(SOURCE) || source == Some(crate::archive::SOURCE)
}

#[cfg(test)]
mod tests {
    use super::*;
    use serde_json::json;

    fn item(key: &str, at: i64, body: serde_json::Value) -> Item {
        Item { kind: "progress".into(), key: key.into(), body, changed_at: at }
    }

    #[test]
    fn an_episode_plays_by_its_episode_id() {
        let body = json!({"source": "stremio", "source_id": "tt1", "kind": "series", "name": "S",
            "season": 1, "episode": 2, "position": 600.0, "duration": 1200.0});
        let resume = resume(&item("u/a:1", 20, body));
        assert_eq!(resume.id, "tt1");
        assert_eq!(resume.play_id, "tt1:1:2");
        assert_eq!(resume.minutes_left, 10);
        assert_eq!(resume.done, 0.5);
    }

    #[test]
    fn a_film_keeps_its_own_id() {
        let body = json!({"source": "stremio", "source_id": "tt9", "kind": "movie", "name": "F",
            "position": 0.0, "duration": 0.0});
        let resume = resume(&item("u/b:0", 1, body));
        assert_eq!(resume.play_id, "tt9");
        assert_eq!(resume.done, 0.0);
    }
}
