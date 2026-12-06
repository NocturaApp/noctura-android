//! TMDB (themoviedb.org): titlul și descrierea unui film sau serial în limba
//! aplicației, după id-ul IMDb, cu aceeași cerere ca pe desktop
//! (`noctura_core::tmdb`, aceeași cheie, a proiectului, care poate doar citi).
//! Orice nu merge (fără rețea, cheie refuzată, titlu necunoscut) lasă pagina în
//! engleză: TMDB doar adaugă. Răspunsurile stau pe disc (`tmdb_cache.rs`).

use noctura_core::tmdb::Answer;

use crate::net::{http, runtime};

pub use noctura_core::tmdb::Local;

/// `None` la o eroare (se încearcă iar data viitoare); `Local` gol dacă TMDB nu-l știe.
pub fn find_local(imdb: &str, language: &str) -> Option<Local> {
    match runtime().block_on(noctura_core::tmdb::find_local(&http(), imdb, language)) {
        Ok(Answer::Text(local)) => Some(local),
        Ok(Answer::KeyRefused) => {
            eprintln!("noctura: TMDB nu mai primește cheia");
            None
        }
        Err(error) => {
            eprintln!("noctura: TMDB n-a răspuns pentru {imdb}: {error:#}");
            None
        }
    }
}
