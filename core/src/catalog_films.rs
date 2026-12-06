//! Un catalog al unui add-on ca listă de `Film`, cu distribuție și regizori.
//! `Addon::catalog` din noctura-addons dă doar ce încape pe un poster; pentru
//! recomandări (`noctura_core::recommend`) ne trebuie și actorii, pe care Cinemeta îi scrie
//! în fiecare titlu din catalog. O eroare dă o listă goală: un rând lipsă e mai bun
//! decât un ecran Acasă stricat.

use noctura_addons::{Meta, base_of, resource_url};
use serde::Deserialize;

use crate::film::{Film, film_of};
use crate::net::http;

#[derive(Deserialize)]
struct Metas {
    #[serde(default)]
    metas: Vec<Meta>,
}

/// `link` e manifestul add-on-ului; `extra` e ca `genre=Action` sau `skip=100`.
pub async fn catalog_films(link: String, kind: String, id: String, extra: Vec<(String, String)>) -> Vec<Film> {
    match try_catalog_films(link, kind, id, extra).await {
        Ok(films) => films,
        Err(error) => {
            eprintln!("noctura: un catalog n-a venit: {error:#}");
            Vec::new()
        }
    }
}

/// Ca `catalog_films`, dar spune și dacă add-on-ul a răspuns (pentru Căutare).
pub async fn try_catalog_films(link: String, kind: String, id: String, extra: Vec<(String, String)>) -> anyhow::Result<Vec<Film>> {
    let url = resource_url(&base_of(&link), "catalog", &kind, &id, &extra);
    let body = http().get(&url).send().await?.error_for_status()?.text().await?;
    let found: Metas = serde_json::from_str(&body)?;
    let mut films = Vec::new();
    for meta in found.metas {
        let mut film = film_of(meta);
        // Unele add-on-uri nu scriu tipul în fiecare titlu; e al catalogului.
        if film.kind.is_empty() {
            film.kind = kind.clone();
        }
        films.push(film);
    }
    Ok(films)
}
