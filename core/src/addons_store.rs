//! Add-on-urile instalate pe telefon, ținute în `addons.json` în folderul
//! aplicației. Ca pe desktop, Noctura nu vine cu surse de filme: omul își
//! alege add-on-urile din Setări. După faza 4 vor veni și de la Noctura Server.

use std::fs;
use std::path::PathBuf;

use noctura_addons::Addon;

use crate::net::{http, runtime};

/// Un add-on, cum îl arată ecranul de Setări.
#[derive(uniffi::Record)]
pub struct AddonInfo {
    pub link: String,
    pub name: String,
    pub description: String,
    pub logo: Option<String>,
    /// Dă surse de redare pentru filme sau seriale.
    pub streams: bool,
}

#[uniffi::export]
pub fn installed_addons() -> Vec<AddonInfo> {
    let mut list = Vec::new();
    for addon in load() {
        list.push(info(&addon));
    }
    list
}

/// Aduce manifestul și îl adaugă la listă; `None` dacă linkul nu e un add-on.
#[uniffi::export]
pub fn install_addon(link: String) -> Option<AddonInfo> {
    let addon = match runtime().block_on(noctura_addons::install(http(), &link)) {
        Ok(addon) => addon,
        Err(error) => {
            eprintln!("noctura: add-on-ul {link} nu s-a instalat: {error:#}");
            return None;
        }
    };
    let mut list = load();
    list.retain(|old| old.link != addon.link);
    list.push(addon.clone());
    save(&list);
    Some(info(&addon))
}

#[uniffi::export]
pub fn remove_addon(link: String) {
    let mut list = load();
    list.retain(|addon| addon.link != link);
    save(&list);
}

pub fn load() -> Vec<Addon> {
    let text = fs::read_to_string(file()).unwrap_or_default();
    serde_json::from_str(&text).unwrap_or_default()
}

fn save(list: &[Addon]) {
    let text = serde_json::to_string_pretty(list).unwrap_or_default();
    if let Err(error) = fs::write(file(), text) {
        eprintln!("noctura: add-on-urile nu s-au salvat: {error}");
    }
}

fn file() -> PathBuf {
    crate::folders::data().join("addons.json")
}

pub fn info(addon: &Addon) -> AddonInfo {
    let manifest = &addon.manifest;
    let streams = manifest.serves("stream", "movie", "tt") || manifest.serves("stream", "series", "tt");
    AddonInfo {
        link: addon.link.clone(),
        name: manifest.name.clone(),
        description: manifest.description.clone(),
        logo: manifest.logo.clone(),
        streams,
    }
}
