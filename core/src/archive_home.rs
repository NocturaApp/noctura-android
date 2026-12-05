//! Rândurile Internet Archive de pe Acasă, ca pe desktop (`indexers/home/rows.json`):
//! filmele libere Blender, comedii clasice, film noir, filme mute și desene
//! animate vechi. Titlul fiecăruia e un cod tradus în Kotlin (`CoreText.kt`).
//! Greutatea mică le ține sub rândurile alese după gustul omului.

use tokio::task::JoinHandle;

use crate::archive_search::{archive_films, archive_wanted};
use crate::film::Film;
use crate::home_order::Shelf;
use crate::net::runtime;

const BLENDER: &str = "identifier:(Sintel OR BigBuckBunny_124 OR Tears-of-Steel OR CosmosLaundromatFirstCycle \
    OR ElephantsDream OR spring_blenderopenmovie OR sprite-fright OR charge-blender-open-movie-1608p)";

const ROWS: [(&str, &str); 5] = [
    ("archive_blender", BLENDER),
    ("archive_comedy", "collection:feature_films AND subject:comedy"),
    ("archive_noir", "collection:Film_Noir"),
    ("archive_silent", "collection:silent_films"),
    ("archive_cartoons", "collection:classic_cartoons"),
];
const WEIGHT: f32 = 0.4;

pub type Asked = Vec<(&'static str, JoinHandle<anyhow::Result<Vec<Film>>>)>;

/// Pornite înainte de cataloage, ca să vină în paralel cu ele.
pub fn ask_archive() -> Asked {
    let mut asked = Vec::new();
    if !archive_wanted() {
        return asked;
    }
    for (title, query) in ROWS {
        asked.push((title, runtime().spawn(archive_films(query.to_string()))));
    }
    asked
}

pub fn archive_shelves(asked: Asked) -> Vec<Shelf> {
    let mut shelves = Vec::new();
    for (title, task) in asked {
        match runtime().block_on(task) {
            Ok(Ok(films)) => shelves.push(Shelf { title: title.to_string(), films, weight: WEIGHT }),
            Ok(Err(error)) => eprintln!("noctura: rândul {title} n-a venit: {error:#}"),
            Err(_) => {}
        }
    }
    shelves
}
