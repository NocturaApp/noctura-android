//! Rândurile de pe Acasă: filmele și serialele populare de la Cinemeta, apoi
//! câteva genuri. Pe desktop Acasă amestecă mai multe surse și ce ți-a plăcut;
//! aici pornim cu partea care nu cere nimic de la om, ca să avem ce arăta din
//! prima secundă.

use noctura_addons::{Addon, Catalog, Manifest, Preview};

const CINEMETA: &str = "https://v3-cinemeta.strem.io/manifest.json";

/// Titlul rândului, tipul (`movie` sau `series`) și genul, dacă e cazul.
/// Genurile sunt scrise cum le cere Cinemeta, în engleză.
const ROWS: [(&str, &str, &str); 6] = [
    ("Filme populare", "movie", ""),
    ("Seriale populare", "series", ""),
    ("Acțiune", "movie", "Action"),
    ("Comedie", "movie", "Comedy"),
    ("SF", "movie", "Sci-Fi"),
    ("Animație", "movie", "Animation"),
];

/// Un poster de pe ecran: cât trebuie ca să-l desenăm și să-l deschidem.
#[derive(uniffi::Record)]
pub struct Card {
    pub id: String,
    pub kind: String,
    pub name: String,
    pub poster: Option<String>,
    pub year: Option<u32>,
    pub rating: Option<f32>,
    pub genres: Vec<String>,
}

#[derive(uniffi::Record)]
pub struct Row {
    pub title: String,
    pub cards: Vec<Card>,
}

/// Toate rândurile, cerute deodată. Un rând care nu vine (rețea, add-on căzut)
/// lipsește, în loc să strice tot ecranul; lista goală înseamnă „fără rețea”.
#[uniffi::export]
pub fn home_rows() -> Vec<Row> {
    let runtime = crate::net::runtime();
    let mut tasks = Vec::new();
    for (title, kind, genre) in ROWS {
        tasks.push((title, runtime.spawn(fetch_row(kind, genre))));
    }
    let mut rows = Vec::new();
    for (title, task) in tasks {
        let cards = runtime.block_on(task).unwrap_or_default();
        if !cards.is_empty() {
            rows.push(Row {
                title: title.to_string(),
                cards,
            });
        }
    }
    rows
}

async fn fetch_row(kind: &'static str, genre: &'static str) -> Vec<Card> {
    let catalog = Catalog {
        kind: kind.to_string(),
        id: "top".to_string(),
        ..Catalog::default()
    };
    let mut extra = Vec::new();
    if !genre.is_empty() {
        extra.push(("genre".to_string(), genre.to_string()));
    }
    match cinemeta().catalog(crate::net::http(), &catalog, &extra).await {
        Ok(previews) => previews.into_iter().map(card).collect(),
        Err(error) => {
            eprintln!("noctura: rândul {kind}/{genre} n-a venit: {error:#}");
            Vec::new()
        }
    }
}

/// Cinemeta fără cererea de manifest: îl știm, ca pe desktop (`cinemeta.rs`).
fn cinemeta() -> Addon {
    Addon {
        link: CINEMETA.to_string(),
        manifest: Manifest::default(),
    }
}

fn card(preview: Preview) -> Card {
    Card {
        year: preview.year(),
        rating: preview.rating(),
        genres: preview.genre_list(),
        id: preview.id,
        kind: preview.kind,
        name: preview.name,
        poster: preview.poster,
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn a_card_keeps_what_the_poster_needs() {
        let preview = Preview {
            id: "tt0013442".to_string(),
            kind: "movie".to_string(),
            name: "Nosferatu".to_string(),
            poster: Some("https://example.com/p.jpg".to_string()),
            ..Preview::default()
        };
        let card = card(preview);
        assert_eq!(card.name, "Nosferatu");
        assert_eq!(card.poster.as_deref(), Some("https://example.com/p.jpg"));
        assert_eq!(card.year, None);
    }
}
