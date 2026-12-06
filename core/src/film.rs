//! Un titlu cu tot ce spune despre gust (genuri, actori, regizori, an, notă):
//! `Film` din `noctura_core`, același ca pe desktop, deci și notele scrise de
//! unul se citesc pe celălalt. Aici doar cum îl facem dintr-un catalog Cinemeta
//! și cum îl dăm ecranului, ca `Card`, cu cât îi trebuie posterului.

use noctura_addons::Meta;

use crate::cards::Card;

pub use noctura_core::film::Film;

pub fn film_of(meta: Meta) -> Film {
    Film {
        year: meta.year(),
        rating: meta.imdb_rating.as_ref().and_then(|rating| rating.first()?.parse().ok()),
        genres: meta.genre_list(),
        cast: meta.cast_list(),
        directors: meta.directors(),
        id: meta.id,
        kind: meta.kind,
        title: meta.name,
        poster: meta.poster,
        studios: Vec::new(),
    }
}

pub fn card_of(film: &Film) -> Card {
    Card {
        id: film.id.clone(),
        kind: film.kind.clone(),
        name: film.title.clone(),
        poster: film.poster.clone(),
        year: film.year,
        rating: film.rating,
        genres: film.genres.clone(),
    }
}
