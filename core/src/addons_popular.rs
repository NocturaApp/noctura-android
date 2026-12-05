//! Lista din care omul alege add-on-uri, în aceeași ordine ca pe desktop
//! (`addon_lists.rs` acolo): întâi cele oficiale ale Stremio, apoi cele ale
//! comunității de pe stremio-addons.net, cele mai populare primele. Păstrăm doar
//! add-on-urile pentru filme și seriale și lăsăm deoparte pe cele pentru adulți
//! (`addons_adult.rs`). Unul care cere configurare vine cu pagina lui.

use noctura_addons::{Addon, Listed, parse_collection};

use crate::addons_adult::adult;
use crate::addons_order::{by_popularity, slugs};
use crate::addons_info::{AddonInfo, info};
use crate::net::{http, runtime};
use crate::{cinemeta, opensubtitles};

const OFFICIAL: &str = "https://api.strem.io/addonsofficialcollection.json";
const COMMUNITY: &str = "https://stremio-addons.net/api/addon_catalog/all/stremio-addons.net.json";
/// Pagina „Popular” are câte 10 add-on-uri; primele trei ajung pentru un top.
const POPULAR: &str = "https://stremio-addons.net/addons?sort=popular&page=";
const POPULAR_PAGES: u32 = 3;
/// Pe un ecran de telefon o listă mai lungă nu mai e citită de nimeni.
const MOST: usize = 80;

#[uniffi::export]
pub fn popular_addons() -> Vec<AddonInfo> {
    let (official, community) = runtime().block_on(fetch_all());
    let mut list = Vec::new();
    add_usable(&mut list, official, true);
    add_usable(&mut list, community, false);
    list
}

fn add_usable(list: &mut Vec<AddonInfo>, found: Vec<Listed>, official: bool) {
    for listed in found {
        if usable(&listed) && list.len() < MOST {
            let addon = Addon { link: listed.link, manifest: listed.manifest };
            list.push(info(&addon, official));
        }
    }
}

async fn fetch_all() -> (Vec<Listed>, Vec<Listed>) {
    let mut popular = Vec::new();
    for page in 1..=POPULAR_PAGES {
        let html = text(&format!("{POPULAR}{page}")).await.unwrap_or_default();
        popular.extend(slugs(&html));
    }
    let official = collection(OFFICIAL).await;
    (official, by_popularity(collection(COMMUNITY).await, &popular))
}

async fn collection(url: &str) -> Vec<Listed> {
    match text(url).await {
        Ok(body) => parse_collection(&body).unwrap_or_default(),
        Err(error) => {
            eprintln!("noctura: lista de add-on-uri {url} n-a venit: {error:#}");
            Vec::new()
        }
    }
}

async fn text(url: &str) -> anyhow::Result<String> {
    Ok(http().get(url).send().await?.error_for_status()?.text().await?)
}

/// Cinemeta și OpenSubtitles vin deja cu Noctura; unul de pe calculatorul cu
/// Stremio (127.0.0.1) sau în protocolul vechi n-ar merge pe telefon.
fn usable(listed: &Listed) -> bool {
    let link = listed.link.as_str();
    let manifest = &listed.manifest;
    let films = manifest.types.iter().any(|kind| kind == "movie" || kind == "series");
    let builtin = link == cinemeta::LINK || link == opensubtitles::LINK;
    let local = link.contains("://127.0.0.1") || link.contains("://localhost");
    films && !builtin && !local && link.ends_with("/manifest.json") && !adult(manifest)
}
