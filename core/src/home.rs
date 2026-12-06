//! Rândurile de pe Acasă, ca pe desktop (`home_build.rs`): cele populare și cele
//! bine notate de la Cinemeta, „Recomandate pentru tine”, „Pentru că ai văzut X”,
//! actorii și regizorii preferați, perioadele, genurile și cataloagele
//! add-on-urilor și filmele libere de pe Internet Archive (`archive_home.rs`; la
//! un profil „Copii”, doar categoriile lor, `kids.rs`). Ce intră în rândurile
//! personale alege `noctura_core`, cu regulile desktopului. Fiecare rând are o
//! greutate, iar `home_order.rs` le ordonează cu puțin noroc.

use std::time::{SystemTime, UNIX_EPOCH};

use noctura_core::because::because_rows;
use noctura_core::pool::Pool;
use noctura_core::profile::{Profile, profile};
use noctura_core::recommend::recommended;

use crate::cards::Row;
use crate::home_addons::addon_wanted;
use crate::home_catalogs::{catalog_shelves, merged, pool_of};
use crate::home_eras::era_years;
use crate::home_order::{Shelf, ordered};
use crate::home_people::people_shelves;
use crate::rows::{Wanted, fetch_films};
use crate::taste_events::now_s;
use crate::taste_note::taste_now;

/// Genurile de filme de pe Acasă, cum le scrie Cinemeta.
const GENRES: [&str; 10] =
    ["Action", "Comedy", "Thriller", "Sci-Fi", "Horror", "Animation", "Romance", "Crime", "Drama", "Family"];

/// Toate rândurile, cerute deodată. Lista goală înseamnă „fără rețea”.
#[uniffi::export]
pub fn home_rows() -> Vec<Row> {
    let (now, seed) = (now_s(), new_seed());
    let taste = taste_now();
    // Titlurile atinse își au trăsăturile în note; grămada abia urmează.
    let liked = profile(&taste, &Pool::default(), now);
    let kids = crate::kids::is_kids();
    let wanted = if kids { crate::kids::kids_wanted() } else { all_wanted(&liked, seed) };
    let archive = crate::archive_home::ask_archive();
    let mut found = merged(fetch_films(wanted));
    if kids {
        found = crate::kids::kids_only(found);
    }
    if found.is_empty() {
        return Vec::new();
    }
    let pool = pool_of(&found);
    let mut shelves = catalog_shelves(found, &liked, &taste, seed);
    let films = recommended(&pool, &liked, &taste, seed, now);
    shelves.push(Shelf { title: "recommended".into(), films, weight: 1.5 });
    for (anchor, films) in because_rows(&pool, &taste, seed, now) {
        shelves.push(Shelf { title: format!("because:{}", anchor.title), films, weight: 1.3 });
    }
    shelves.extend(people_shelves(&pool, &liked, &taste, seed));
    shelves.extend(crate::archive_home::archive_shelves(archive));
    ordered(shelves, seed)
}

/// Populare, bine notate, genurile, anii plăcuți și cataloagele add-on-urilor.
fn all_wanted(liked: &Profile, seed: u64) -> Vec<Wanted> {
    let mut wanted = vec![
        Wanted::top("popular_movies", "movie", ""),
        Wanted::top("popular_series", "series", ""),
        Wanted::rated("movie"),
        Wanted::rated("series"),
    ];
    for genre in GENRES {
        wanted.push(Wanted::top(&format!("genre:{genre}"), "movie", genre));
    }
    for year in era_years(liked, seed) {
        wanted.push(Wanted::year(year));
    }
    wanted.extend(addon_wanted());
    wanted
}

/// Altul la fiecare încărcare; ora ajunge: nu trebuie să fie greu de ghicit.
fn new_seed() -> u64 {
    let since = SystemTime::now().duration_since(UNIX_EPOCH).unwrap_or_default();
    since.as_secs() / 7 + since.subsec_millis() as u64
}
