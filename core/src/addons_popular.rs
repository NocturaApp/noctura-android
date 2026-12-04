//! Lista din care omul alege add-on-uri: catalogul comunității de pe
//! stremio-addons.net, același ca pe desktop (`addon_lists.rs`). Păstrăm doar
//! add-on-urile pentru filme și seriale, care se instalează fără configurare.

use noctura_addons::{Addon, Listed, parse_collection};

use crate::addons_store::{AddonInfo, info};
use crate::net::{http, runtime};

const COMMUNITY: &str = "https://stremio-addons.net/api/addon_catalog/all/stremio-addons.net.json";
/// Pe un ecran de telefon o listă mai lungă nu mai e citită de nimeni.
const MOST: usize = 40;

#[uniffi::export]
pub fn popular_addons() -> Vec<AddonInfo> {
    let body = match runtime().block_on(fetch()) {
        Ok(body) => body,
        Err(error) => {
            eprintln!("noctura: lista de add-on-uri n-a venit: {error:#}");
            return Vec::new();
        }
    };
    let mut list = Vec::new();
    for listed in parse_collection(&body).unwrap_or_default() {
        if usable(&listed) && list.len() < MOST {
            let addon = Addon {
                link: listed.link.clone(),
                manifest: listed.manifest.clone(),
            };
            list.push(info(&addon));
        }
    }
    list
}

async fn fetch() -> anyhow::Result<String> {
    Ok(http().get(COMMUNITY).send().await?.error_for_status()?.text().await?)
}

fn usable(listed: &Listed) -> bool {
    let manifest = &listed.manifest;
    let films = manifest.types.iter().any(|kind| kind == "movie" || kind == "series");
    let local = listed.link.contains("://127.0.0.1") || listed.link.contains("://localhost");
    films && !local && listed.link.ends_with("/manifest.json") && !manifest.behavior_hints.configuration_required
}
