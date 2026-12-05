//! Profilurile, ca pe Netflix: aceleași pe toate dispozitivele legate de
//! server, fiecare cu culoarea lui și, dacă omul vrea, cu PIN. Le ținem în
//! forma desktopului (`kind = "profile"`, cheia e uid-ul), ca un profil făcut
//! pe telefon să apară și pe calculator.

use serde_json::Value;

use crate::store::{Item, Store, with_store};

/// Aceleași culori, în aceeași ordine, ca `who_colors.rs` de pe desktop.
pub const COLORS: [u32; 6] = [0x3B5BA9, 0xE5484D, 0x2F9E6E, 0xC27C0E, 0x8E4EC6, 0x0E8A9E];

/// Numele profilului făcut singur la prima pornire.
pub const FIRST: &str = "Eu";

#[derive(uniffi::Record)]
pub struct Profile {
    pub uid: String,
    pub name: String,
    /// ARGB, gata de pus în `Color` în Kotlin.
    pub color: u32,
    pub kids: bool,
    pub locked: bool,
    /// Avatarul ales pe desktop (`emoji-03`); gol când profilul n-are unul.
    pub picture: String,
}

/// Toate profilurile, după nume. Un telefon fără niciunul primește „Eu”.
#[uniffi::export]
pub fn profiles() -> Vec<Profile> {
    with_store(|store| {
        if live(store).is_empty() {
            crate::profiles_edit::add(store, FIRST, false, "", "");
        }
        let mut list: Vec<Profile> = live(store).into_iter().map(profile).collect();
        list.sort_by_key(|profile| profile.name.to_lowercase());
        list
    })
}

/// PIN-ul e text simplu, comparat pe telefon, exact ca pe desktop.
#[uniffi::export]
pub fn check_pin(uid: String, pin: String) -> bool {
    with_store(|store| match store.items.get(&format!("profile/{uid}")) {
        Some(item) => pin_of(&item.body) == pin.trim(),
        None => false,
    })
}

/// Avatarul nou al unui profil; restul profilului rămâne cum era.
#[uniffi::export]
pub fn set_picture(uid: String, picture: String) {
    with_store(|store| {
        let Some(item) = store.items.get(&format!("profile/{uid}")) else { return };
        let mut body = item.body.clone();
        body["picture"] = Value::String(picture);
        store.put("profile", &uid, body);
    })
}

#[uniffi::export]
pub fn choose_profile(uid: String) {
    with_store(|store| store.profile = Some(uid));
}

#[uniffi::export]
pub fn chosen_profile() -> Option<String> {
    with_store(|store| store.profile.clone())
}

pub fn live(store: &Store) -> Vec<&Item> {
    let all = store.of_kind("profile");
    all.into_iter().filter(|item| item.body["gone"] != Value::Bool(true)).collect()
}

fn profile(item: &Item) -> Profile {
    let body = &item.body;
    let color = body["color"].as_u64().unwrap_or(0) as usize % COLORS.len();
    Profile {
        uid: item.key.clone(),
        name: body["name"].as_str().unwrap_or("?").to_string(),
        color: 0xFF00_0000 | COLORS[color],
        kids: body["kids"].as_bool().unwrap_or(false),
        locked: !pin_of(body).is_empty(),
        picture: body["picture"].as_str().unwrap_or("").to_string(),
    }
}

pub fn pin_of(body: &Value) -> &str {
    body["pin"].as_str().unwrap_or("").trim()
}
