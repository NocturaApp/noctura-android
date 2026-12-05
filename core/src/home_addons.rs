//! Rândurile din cataloagele add-on-urilor instalate pe Acasă, ca pe desktop:
//! fiecare add-on cu cataloage (altul decât Cinemeta, care dă deja restul
//! rândurilor) aduce primele lui cataloage de filme și seriale, cu numele lor.
//! Cataloagele care cer ceva (o căutare, un gen anume) nu se pot arăta singure.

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
        let mut catalogs = addon.manifest.browse_catalogs("movie");
        catalogs.extend(addon.manifest.browse_catalogs("series"));
        for catalog in catalogs {
            if taken == EACH || wanted.len() == MOST {
                break;
            }
            let name = catalog.name.clone().unwrap_or(addon.manifest.name.clone());
            wanted.push(Wanted {
                title: format!("text:{name}"),
                link: addon.link.clone(),
                kind: catalog.kind,
                catalog: catalog.id,
                extra: Vec::new(),
            });
            taken += 1;
        }
    }
    wanted
}

