//! Add-on-urile de subtitrări pe care le întreabă playerul: cele instalate, plus
//! OpenSubtitles și Subs.ro care vin cu Noctura, la fel ca pe desktop
//! (`noctura_core::opensubtitles`, `noctura_core::subsro`). Fără OpenSubtitles un
//! telefon nou n-ar avea nicio subtitrare până nu instalează omul un add-on.

use noctura_addons::Addon;
use noctura_core::opensubtitles::{LINK, addon};

use crate::addons_store::load;

/// Add-on-urile instalate, plus OpenSubtitles dacă omul nu l-a pus deja de mână,
/// plus Subs.ro dacă omul și-a pus cheia în Setări (fără cheie nu se cere nimic).
pub fn subtitle_addons() -> Vec<Addon> {
    let mut all = load();
    if !all.iter().any(|addon| addon.link == LINK) {
        all.push(addon());
    }
    let key = crate::prefs::get_prefs().subsro_key;
    if !key.trim().is_empty() {
        all.push(noctura_core::subsro::addon(key.trim()));
    }
    all
}

/// Pagina de pe subs.ro unde omul își face cheia, după ce intră în cont.
#[uniffi::export]
pub fn subsro_key_page() -> String {
    noctura_core::subsro::KEY_PAGE.to_string()
}
