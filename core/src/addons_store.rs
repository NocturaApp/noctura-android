//! Add-on-urile instalate pe telefon, ținute în `addons.json` în folderul
//! aplicației. Ca pe desktop, Noctura nu vine cu surse de filme: omul își
//! alege add-on-urile din Setări. Unul oprit rămâne în listă, dar nu e întrebat
//! (`addons_off.rs`).

use std::fs;
use std::path::PathBuf;

use noctura_addons::Addon;

use crate::addons_info::{AddonInfo, info};
use crate::net::{http, runtime};

#[uniffi::export]
pub fn installed_addons() -> Vec<AddonInfo> {
    let mut list = Vec::new();
    for addon in load_all() {
        list.push(info(&addon, false));
    }
    list
}

/// Aduce manifestul și îl adaugă la listă; `None` dacă linkul nu e un add-on.
#[uniffi::export]
pub fn install_addon(link: String) -> Option<AddonInfo> {
    let addon = match runtime().block_on(noctura_addons::install(&http(), &link)) {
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
    Some(info(&addon, false))
}

#[uniffi::export]
pub fn remove_addon(link: String) {
    let mut list = load();
    list.retain(|addon| addon.link != link);
    save(&list);
    crate::addons_off::set_addon_enabled(link, true);
}

/// Add-on-urile pornite: din ele vin sursele, căutarea, rândurile și subtitrările.
pub fn load() -> Vec<Addon> {
    let mut list = load_all();
    list.retain(|addon| !crate::addons_off::is_off(&addon.link));
    list
}

/// Toate, și cele oprite din Setări.
fn load_all() -> Vec<Addon> {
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
