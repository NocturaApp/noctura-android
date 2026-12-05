//! Un titlu cu tot ce spune despre gust: genurile, actorii, regizorii, anul și
//! nota, ca `Film` de pe desktop (`film.rs` acolo). Vine fie dintr-un catalog
//! Cinemeta (care dă și distribuția), fie din nota unui titlu atins, unde
//! desktopul și telefonul îl scriu la fel (`thumbs.rs`). Ecranul primește doar
//! `Card`, cu cât îi trebuie posterului.

use noctura_addons::Meta;
use serde::Deserialize;

use crate::cards::Card;

/// Dintr-o distribuție lungă contează doar primii, cei din rolurile mari.
const CAST_MOST: usize = 4;

#[derive(Clone, Default, Deserialize)]
#[serde(default)]
pub struct Film {
    pub id: String,
    pub kind: String,
    #[serde(rename = "title")]
    pub name: String,
    pub poster: Option<String>,
    pub year: Option<u32>,
    pub rating: Option<f32>,
    pub genres: Vec<String>,
    pub cast: Vec<String>,
    pub directors: Vec<String>,
}

impl Film {
    pub fn from_meta(meta: Meta) -> Film {
        Film {
            year: meta.year(),
            rating: meta.imdb_rating.as_ref().and_then(|rating| rating.first()?.parse().ok()),
            genres: meta.genre_list(),
            cast: meta.cast_list(),
            directors: meta.directors(),
            id: meta.id,
            kind: meta.kind,
            name: meta.name,
            poster: meta.poster,
        }
    }

    pub fn card(&self) -> Card {
        Card {
            id: self.id.clone(),
            kind: self.kind.clone(),
            name: self.name.clone(),
            poster: self.poster.clone(),
            year: self.year,
            rating: self.rating,
            genres: self.genres.clone(),
        }
    }

    /// Trăsăturile după care se compară gusturile, cu aceleași chei ca pe desktop
    /// (`film_keys.rs`): `g:` gen, `c:` actor, `d:` regizor, `y:` deceniu, `w:`
    /// cuvânt din titlu (așa se recunoaște o serie, „Toy Story 2” și „Toy Story 3”).
    pub fn keys(&self) -> Vec<String> {
        let mut keys = Vec::new();
        for genre in &self.genres {
            keys.push(format!("g:{}", genre.to_lowercase()));
        }
        for name in self.cast.iter().take(CAST_MOST) {
            keys.push(format!("c:{}", name.to_lowercase()));
        }
        for name in &self.directors {
            keys.push(format!("d:{}", name.to_lowercase()));
        }
        if let Some(year) = self.year {
            keys.push(format!("y:{}", year / 10 * 10));
        }
        for word in title_words(&self.name) {
            keys.push(format!("w:{word}"));
        }
        keys
    }
}

/// Cuvintele care chiar spun ceva despre titlu: fără cele scurte și cele de umplutură.
fn title_words(title: &str) -> Vec<String> {
    let mut words = Vec::new();
    for word in title.to_lowercase().split(|c: char| !c.is_alphanumeric()) {
        let filler = matches!(word, "the" | "and" | "with" | "from" | "part" | "movie" | "film" | "season");
        if word.chars().count() >= 4 && !filler && !words.iter().any(|known| known == word) {
            words.push(word.to_string());
        }
    }
    words
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn keys_like_the_desktop() {
        let film = Film { name: "Toy Story 3".into(), year: Some(2010), genres: vec!["Animation".into()], ..Film::default() };
        assert_eq!(film.keys(), ["g:animation", "y:2010", "w:story"]);
    }
}
