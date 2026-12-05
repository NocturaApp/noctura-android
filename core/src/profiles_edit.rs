//! Facerea, schimbarea și ștergerea unui profil, ca formularul de pe desktop
//! (`noctura_viewer_form.rs`): numele, avatarul, „Profil pentru copii” și un PIN
//! opțional. Totul pleacă la sincronizare, deci apare și pe calculator. Un
//! profil șters rămâne ca `gone`, ca ștergerea să ajungă și la celelalte dispozitive;
//! datele lui de pe telefon pleacă odată cu el.

use std::collections::hash_map::RandomState;
use std::hash::{BuildHasher, Hasher};

use serde_json::json;

use crate::profiles::{COLORS, live, pin_of};
use crate::store::{Store, now_ms, with_store};

/// Întoarce uid-ul profilului nou, ca ecranul să-l poată alege pe loc.
#[uniffi::export]
pub fn add_profile(name: String, kids: bool, pin: String, picture: String) -> String {
    with_store(|store| add(store, name.trim(), kids, pin.trim(), &picture))
}

/// Culoarea rămâne cea de la început: după ea îl recunoaște omul.
#[uniffi::export]
pub fn edit_profile(uid: String, name: String, kids: bool, pin: String, picture: String) {
    with_store(|store| {
        let Some(item) = store.items.get(&format!("profile/{uid}")) else { return };
        let mut body = item.body.clone();
        body["name"] = json!(name.trim());
        body["kids"] = json!(kids);
        body["pin"] = json!(pin.trim());
        body["picture"] = json!(picture);
        store.put("profile", &uid, body);
    })
}

/// Ultimul profil nu se poate șterge: aplicația are nevoie de cineva care se uită.
#[uniffi::export]
pub fn remove_profile(uid: String) {
    with_store(|store| {
        if live(store).len() < 2 {
            return;
        }
        store.put("profile", &uid, json!({ "gone": true }));
        // Ca pe desktop, unde pleacă folderul profilului: lista, istoricul și
        // gusturile lui de pe telefon nu mai sunt ale nimănui.
        let prefix = format!("{uid}/");
        store.items.retain(|_, item| !item.key.starts_with(&prefix));
        if store.profile.as_deref() == Some(uid.as_str()) {
            store.profile = None;
        }
    })
}

/// PIN-ul de acum, pentru formular; ecranul îl cere doar după ce omul l-a scris corect.
#[uniffi::export]
pub fn profile_pin(uid: String) -> String {
    with_store(|store| match store.items.get(&format!("profile/{uid}")) {
        Some(item) => pin_of(&item.body).to_string(),
        None => String::new(),
    })
}

pub fn add(store: &mut Store, name: &str, kids: bool, pin: &str, picture: &str) -> String {
    let uid = new_uid();
    let color = live(store).len() % COLORS.len();
    let body = json!({ "name": name, "color": color, "kids": kids, "pin": pin, "picture": picture, "gone": false });
    store.put("profile", &uid, body);
    uid
}

/// 16 cifre hexa, ca uid-urile de pe desktop.
fn new_uid() -> String {
    let mut hasher = RandomState::new().build_hasher();
    hasher.write_i64(now_ms());
    format!("{:016x}", hasher.finish())
}
