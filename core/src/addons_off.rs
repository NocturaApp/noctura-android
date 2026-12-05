//! Add-on-urile oprite din Setări, ca bifa de pe desktop (`enabled` acolo): rămân
//! instalate, cu linkul lor configurat, dar nu sunt întrebate de surse, căutare,
//! Acasă sau subtitrări. Lista stă separat, în `addons-off.json`, ca
//! `addons.json` să rămână exact manifestele, cum le scrie `noctura-addons`.

use std::fs;
use std::path::PathBuf;

pub fn is_off(link: &str) -> bool {
    load().iter().any(|off| off == link)
}

#[uniffi::export]
pub fn set_addon_enabled(link: String, on: bool) {
    let mut off = load();
    off.retain(|old| *old != link);
    if !on {
        off.push(link);
    }
    let text = serde_json::to_string(&off).unwrap_or_default();
    if let Err(error) = fs::write(file(), text) {
        eprintln!("noctura: lista add-on-urilor oprite nu s-a salvat: {error}");
    }
}

fn load() -> Vec<String> {
    let text = fs::read_to_string(file()).unwrap_or_default();
    serde_json::from_str(&text).unwrap_or_default()
}

fn file() -> PathBuf {
    crate::folders::data().join("addons-off.json")
}
