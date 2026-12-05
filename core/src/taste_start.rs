//! Genurile și epocile alese la configurare („Ce-ți place?”), ca pe desktop: un
//! rând „taste” cu cheia profil/start și conținutul `{genres, eras}`. Desktopul îl
//! scrie și îl citește la fel (`start_item` acolo), deci alegerea de pe telefon
//! ajunge și pe calculator, și invers. Genurile sunt cum le scrie Cinemeta
//! („Sci-Fi”); epocile sunt decenii (1990, 2000).

use serde_json::json;

use crate::store::with_store;

#[derive(uniffi::Record, Default)]
pub struct StartTaste {
    pub genres: Vec<String>,
    pub eras: Vec<u32>,
}

#[uniffi::export]
pub fn start_taste() -> StartTaste {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return StartTaste::default() };
        let Some(item) = store.items.get(&format!("taste/{uid}/start")) else { return StartTaste::default() };
        let genres = item.body["genres"].as_array().cloned().unwrap_or_default();
        let eras = item.body["eras"].as_array().cloned().unwrap_or_default();
        StartTaste {
            genres: genres.iter().filter_map(|genre| genre.as_str().map(String::from)).collect(),
            eras: eras.iter().filter_map(|era| era.as_u64().map(|era| era as u32)).collect(),
        }
    })
}

#[uniffi::export]
pub fn set_start_taste(taste: StartTaste) {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return };
        store.put("taste", &format!("{uid}/start"), json!({ "genres": taste.genres, "eras": taste.eras }));
    })
}
