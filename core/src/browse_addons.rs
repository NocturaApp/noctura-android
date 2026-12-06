//! Cataloagele add-on-urilor instalate pe paginile Filme și Seriale, ca pastile
//! după genuri, cum le arată desktopul în filele lui: „Popular pe Kitsu”,
//! „Nou pe Archive” și altele. O pastilă deschide grila catalogului.

use noctura_addons::Catalog;

use crate::cards::Card;
use crate::catalog_films::catalog_films;
use crate::film::card_of;
use crate::net::runtime;

#[derive(uniffi::Record, Clone)]
pub struct BrowseSource {
    pub link: String,
    pub catalog: String,
    pub name: String,
    /// Dacă add-on-ul știe să dea și pagina a doua (`skip`); altfel o pagină e tot.
    pub pages: bool,
}

/// Cataloagele de tipul cerut care se pot arăta fără nimic altceva, din toate
/// add-on-urile în afară de Cinemeta (el dă deja grila și genurile).
#[uniffi::export]
pub fn browse_sources(kind: String) -> Vec<BrowseSource> {
    let mut found = Vec::new();
    // Cataloagele add-on-urilor n-au genuri sigure: la copii nu le arătăm.
    if crate::kids::is_kids() {
        return found;
    }
    for addon in crate::addons_store::load() {
        if addon.link == crate::cinemeta::LINK {
            continue;
        }
        for catalog in addon.manifest.browse_catalogs(&kind) {
            let name = catalog.name.clone().unwrap_or(addon.manifest.name.clone());
            let pages = takes_skip(&catalog);
            found.push(BrowseSource { link: addon.link.clone(), catalog: catalog.id, name, pages });
        }
    }
    found
}

/// Pagina care începe la `skip`; fără pagini, după prima nu mai vine nimic.
#[uniffi::export]
pub fn browse_source(source: BrowseSource, kind: String, skip: u32) -> Vec<Card> {
    if skip > 0 && !source.pages {
        return Vec::new();
    }
    let mut extra = Vec::new();
    if skip > 0 {
        extra.push(("skip".to_string(), skip.to_string()));
    }
    let films = runtime().block_on(catalog_films(source.link, kind, source.catalog, extra));
    films.iter().map(card_of).collect()
}

fn takes_skip(catalog: &Catalog) -> bool {
    catalog.extra.iter().any(|extra| extra.name == "skip") || catalog.extra_supported.iter().any(|name| name == "skip")
}
