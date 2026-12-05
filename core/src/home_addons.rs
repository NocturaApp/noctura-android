//! Rândurile din cataloagele add-on-urilor instalate pe Acasă, ca pe desktop:
//! fiecare add-on cu cataloage (altul decât Cinemeta, care dă deja restul
//! rândurilor) aduce primele lui cataloage de filme și seriale, cu numele lor.
//! Cataloagele care cer ceva (o căutare, un gen anume) nu se pot arăta singure.

use noctura_addons::Catalog;

use crate::addons_store::load;
use crate::rows::Wanted;

/// Câte cataloage de la fiecare add-on și câte în total, ca Acasă să nu fie numai ale lor.
const EACH: usize = 2;
const MOST: usize = 6;

pub fn addon_wanted() -> Vec<Wanted> {
    let mut wanted = Vec::new();
    for addon in load() {
        if addon.link == crate::cinemeta::LINK {
            continue;
        }
        let mut taken = 0;
        for catalog in &addon.manifest.catalogs {
            if taken == EACH || wanted.len() == MOST || !shown_alone(catalog) {
                continue;
            }
            let name = catalog.name.clone().unwrap_or(addon.manifest.name.clone());
            wanted.push(Wanted {
                title: format!("text:{name}"),
                link: addon.link.clone(),
                kind: catalog.kind.clone(),
                catalog: catalog.id.clone(),
                extra: Vec::new(),
            });
            taken += 1;
        }
    }
    wanted
}

fn shown_alone(catalog: &Catalog) -> bool {
    let film_or_series = catalog.kind == "movie" || catalog.kind == "series";
    let needs = !catalog.extra_required.is_empty() || catalog.extra.iter().any(|extra| extra.is_required);
    film_or_series && !needs
}
