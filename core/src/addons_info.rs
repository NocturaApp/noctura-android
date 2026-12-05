//! Un add-on cum îl arată Setările, ca un card din „Descoperă add-on-uri” de pe
//! desktop (`settings_addon_card.rs` acolo): ce aduce (cataloage, surse,
//! subtitrări), dacă e pornit, dacă e din lista oficială și, pentru unul care
//! cere configurare, pagina pe care omul își face linkul.
//! `check_addon` citește manifestul unui link lipit fără să-l instaleze, ca omul
//! să vadă ce primește înainte de „Instalează” (`settings_addon_check.rs`).

use noctura_addons::{Addon, base_of};

use crate::net::{http, runtime};

#[derive(uniffi::Record)]
pub struct AddonInfo {
    pub link: String,
    pub name: String,
    pub description: String,
    pub logo: Option<String>,
    /// Dă surse de redare pentru filme sau seriale.
    pub streams: bool,
    pub catalogs: bool,
    pub subtitles: bool,
    /// Oprit din Setări: rămâne instalat, dar nu e întrebat.
    pub enabled: bool,
    /// Din lista oficială a Stremio; altfel, din cea a comunității.
    pub official: bool,
    /// Pagina de configurare, când add-on-ul nu merge fără ea.
    pub configure: Option<String>,
}

pub fn info(addon: &Addon, official: bool) -> AddonInfo {
    let manifest = &addon.manifest;
    let streams = manifest.serves("stream", "movie", "tt") || manifest.serves("stream", "series", "tt");
    let configure = match manifest.behavior_hints.configuration_required {
        true => Some(format!("{}/configure", base_of(&addon.link))),
        false => None,
    };
    AddonInfo {
        link: addon.link.clone(),
        name: manifest.name.clone(),
        description: manifest.description.clone(),
        logo: manifest.logo.clone(),
        streams,
        catalogs: !manifest.catalogs.is_empty(),
        subtitles: manifest.has("subtitles"),
        enabled: !crate::addons_off::is_off(&addon.link),
        official,
        configure,
    }
}

/// Manifestul de la `link`, fără să-l salveze; `None` dacă nu e un add-on.
#[uniffi::export]
pub fn check_addon(link: String) -> Option<AddonInfo> {
    match runtime().block_on(noctura_addons::install(&http(), link.trim())) {
        Ok(addon) => Some(info(&addon, false)),
        Err(error) => {
            eprintln!("noctura: {link} nu e un add-on: {error:#}");
            None
        }
    }
}
