//! Cinemeta, add-on-ul de metadate Stremio pe care îl folosește și desktopul
//! (`crates/app/src/cinemeta.rs`): fără cheie API, dă cataloage, căutare și
//! detaliile unui titlu după id-ul IMDb. Nu-i cerem manifestul: îl știm.

use noctura_addons::{Addon, Catalog, Manifest, Meta};

use crate::cards::{Card, card};
use crate::net::http;

pub const LINK: &str = "https://v3-cinemeta.strem.io/manifest.json";

fn addon() -> Addon {
    Addon {
        link: LINK.to_string(),
        manifest: Manifest::default(),
    }
}

/// Catalogul „top” al tipului, cu `extra` ca `genre=Action` sau `search=…`.
pub async fn catalog(kind: String, extra: Vec<(String, String)>) -> Vec<Card> {
    catalog_of(kind, "top", extra).await
}

/// Un catalog Cinemeta după id („top”, „imdbRating”), cu `extra` ca `genre=Action`,
/// `search=…` sau `skip=100`. O eroare dă o listă goală: un rând lipsă e mai bun
/// decât un ecran stricat.
pub async fn catalog_of(kind: String, id: &str, extra: Vec<(String, String)>) -> Vec<Card> {
    let top = Catalog {
        kind: kind.clone(),
        id: id.to_string(),
        ..Catalog::default()
    };
    match addon().catalog(&http(), &top, &extra).await {
        Ok(previews) => previews.into_iter().map(card).collect(),
        Err(error) => {
            eprintln!("noctura: catalogul {kind} {extra:?} n-a venit: {error:#}");
            Vec::new()
        }
    }
}

pub async fn meta(kind: &str, id: &str) -> Option<Meta> {
    match addon().meta(&http(), kind, id).await {
        Ok(meta) => Some(meta),
        Err(error) => {
            eprintln!("noctura: detaliile {kind}/{id} n-au venit: {error:#}");
            None
        }
    }
}
