//! OpenSubtitles, add-on-ul de subtitrări al Stremio, vine cu Noctura, ca pe
//! desktop (`opensubtitles.rs` acolo): fără el, un telefon nou n-ar avea nicio
//! subtitrare până nu instalează omul un add-on de care poate n-a auzit.

use noctura_addons::{Addon, Manifest, Resource};

use crate::addons_store::load;

pub const LINK: &str = "https://opensubtitles-v3.strem.io/manifest.json";

/// Add-on-urile instalate, plus OpenSubtitles dacă omul nu l-a pus deja de mână,
/// plus Subs.ro dacă omul și-a pus cheia în Setări.
pub fn subtitle_addons() -> Vec<Addon> {
    let mut all = load();
    if !all.iter().any(|addon| addon.link == LINK) {
        all.push(addon());
    }
    let key = crate::prefs::get_prefs().subsro_key;
    if !key.trim().is_empty() {
        all.push(crate::subsro::addon(key.trim()));
    }
    all
}

/// Manifestul îl știm, nu-l mai cerem la fiecare film.
fn addon() -> Addon {
    let mut manifest = Manifest {
        id: "org.stremio.opensubtitlesv3".to_string(),
        name: "OpenSubtitles".to_string(),
        types: vec!["movie".to_string(), "series".to_string()],
        id_prefixes: Some(vec!["tt".to_string()]),
        ..Manifest::default()
    };
    manifest.resources.push(Resource::Name("subtitles".to_string()));
    Addon { link: LINK.to_string(), manifest }
}
