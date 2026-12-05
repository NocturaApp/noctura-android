//! Ce primește Kotlin ca să deseneze postere și rânduri: un `Card` pe poster,
//! un `Row` cu titlu deasupra. Acasă și Căutarea folosesc aceleași două forme.

use noctura_addons::Preview;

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
    /// Ce nu încape pe Acasă, pentru pagina întregului rând (după `cards`).
    pub more: Vec<Card>,
}

pub fn card(preview: Preview) -> Card {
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
