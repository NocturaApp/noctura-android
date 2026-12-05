//! TMDB (themoviedb.org): titlul și descrierea unui film sau serial în limba
//! aplicației, după id-ul IMDb, ca pe desktop (`tmdb.rs`, aceeași cheie, a
//! proiectului, care poate doar citi). Cinemeta le dă doar în engleză. Orice nu
//! merge (fără rețea, cheie refuzată, titlu necunoscut) lasă pagina în engleză:
//! TMDB doar adaugă. Răspunsurile stau pe disc (`tmdb_cache.rs`), câte o dată pe limbă.

use std::time::Duration;

use serde::{Deserialize, Serialize};

use crate::net::{http, runtime};

const KEY: &str = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiI2MmY3YzNkNGNiMWJlZTllNDUxYTA0NTA3MjM2OTBiYSIsIm5iZiI6MTc5NTg3NTcwNS40NDcsInN1YiI6IjZiMGFlMzc5OGI5ODhiZGUyNTYxNWUwNiIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.H6O76mn77iL2yCD6Zo71XPZdNMHBz3LmsZCcLHnbnnQ";
/// Pagina titlului așteaptă după TMDB, deci nu-l lăsăm să o țină mult.
const WAIT: Duration = Duration::from_secs(6);

/// Titlul și descrierea într-o limbă; un câmp gol înseamnă că TMDB nu le are.
#[derive(Clone, Default, Serialize, Deserialize)]
pub struct Local {
    pub title: String,
    pub about: String,
}

/// Filmele au `title`, serialele `name`.
#[derive(Default, Deserialize)]
#[serde(default)]
struct Found {
    movie_results: Vec<Entry>,
    tv_results: Vec<Entry>,
}

#[derive(Default, Deserialize)]
#[serde(default)]
struct Entry {
    title: String,
    name: String,
    overview: String,
}

/// `None` la o eroare (se încearcă iar data viitoare); `Local` gol dacă TMDB nu-l știe.
pub fn find_local(imdb: &str, language: &str) -> Option<Local> {
    let url = format!("https://api.themoviedb.org/3/find/{imdb}?external_source=imdb_id&language={language}");
    let asked = async { http().get(url).bearer_auth(KEY).timeout(WAIT).send().await?.error_for_status()?.json::<Found>().await };
    let found = match runtime().block_on(asked) {
        Ok(found) => found,
        Err(error) => {
            eprintln!("noctura: TMDB n-a răspuns pentru {imdb}: {error:#}");
            return None;
        }
    };
    let Some(entry) = found.movie_results.into_iter().chain(found.tv_results).next() else { return Some(Local::default()) };
    let title = if entry.title.is_empty() { entry.name } else { entry.title };
    Some(Local { title, about: entry.overview })
}
