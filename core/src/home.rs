//! Rândurile de pe Acasă, ca pe desktop (`home_build.rs`): cele populare și cele
//! bine notate de la Cinemeta, „Recomandate pentru tine”, „Pentru că ai văzut X”,
//! actorii și regizorii preferați, perioadele, genurile și cataloagele
//! add-on-urilor și filmele libere de pe Internet Archive (`archive_home.rs`; la
//! un profil „Copii”, doar categoriile lor, `kids.rs`). Fiecare rând are o greutate (cât îi place omului ce e în el),
//! iar `home_order.rs` le ordonează cu puțin noroc, altul la fiecare încărcare.

use std::collections::HashMap;

use crate::cards::Row;
use crate::home_addons::addon_wanted;
use crate::home_because::because_shelves;
use crate::home_catalogs::{catalog_shelves, merged, pool_of};
use crate::home_eras::era_years;
use crate::home_order::{Shelf, ordered};
use crate::home_people::people_shelves;
use crate::home_taste::{Taste, recommended};
use crate::jitter::new_seed;
use crate::rows::{Wanted, fetch_films};
use crate::taste_events::now_s;
use crate::taste_note::touched;
use crate::taste_profile::profile;
use crate::taste_start::start_taste;

/// Genurile de filme de pe Acasă, cum le scrie Cinemeta.
const GENRES: [&str; 10] =
    ["Action", "Comedy", "Thriller", "Sci-Fi", "Horror", "Animation", "Romance", "Crime", "Drama", "Family"];

/// Toate rândurile, cerute deodată. Lista goală înseamnă „fără rețea”.
#[uniffi::export]
pub fn home_rows() -> Vec<Row> {
    let (now, seed) = (now_s(), new_seed());
    let touched = touched();
    let notes: HashMap<_, _> = touched.iter().map(|one| (one.note.id.clone(), one.note.clone())).collect();
    let taste = Taste { profile: profile(&touched, &start_taste(), now), notes };
    let kids = crate::kids::is_kids();
    let wanted = if kids { crate::kids::kids_wanted() } else { all_wanted(&taste, seed) };
    let archive = crate::archive_home::ask_archive();
    let mut found = merged(fetch_films(wanted));
    if kids {
        found = crate::kids::kids_only(found);
    }
    if found.is_empty() {
        return Vec::new();
    }
    let pool = pool_of(&found);
    let mut shelves = catalog_shelves(found, &taste, seed);
    let films = recommended(&pool, &taste, seed);
    shelves.push(Shelf { title: "recommended".into(), films, weight: 1.5 });
    shelves.extend(because_shelves(&pool, &touched, &taste, seed, now));
    shelves.extend(people_shelves(&pool, &taste, seed));
    shelves.extend(crate::archive_home::archive_shelves(archive));
    ordered(shelves, seed)
}

/// Populare, bine notate, genurile, anii plăcuți și cataloagele add-on-urilor.
fn all_wanted(taste: &Taste, seed: u64) -> Vec<Wanted> {
    let mut wanted = vec![
        Wanted::top("popular_movies", "movie", ""),
        Wanted::top("popular_series", "series", ""),
        Wanted::rated("movie"),
        Wanted::rated("series"),
    ];
    for genre in GENRES {
        wanted.push(Wanted::top(&format!("genre:{genre}"), "movie", genre));
    }
    for year in era_years(&taste.profile, seed) {
        wanted.push(Wanted::year(year));
    }
    wanted.extend(addon_wanted());
    wanted
}
