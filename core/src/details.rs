//! Pagina unui titlu: fundalul, descrierea, distribuția și, la seriale,
//! episoadele pe sezoane. Totul vine din `meta/` de la Cinemeta.

use noctura_addons::{Meta, Video};

use crate::cinemeta;
use crate::net::runtime;

#[derive(uniffi::Record)]
pub struct Details {
    pub id: String,
    pub kind: String,
    pub name: String,
    pub poster: Option<String>,
    pub background: Option<String>,
    pub logo: Option<String>,
    pub description: Option<String>,
    pub year: Option<u32>,
    pub minutes: Option<u32>,
    pub rating: Option<f32>,
    pub genres: Vec<String>,
    pub cast: Vec<String>,
    pub directors: Vec<String>,
    /// Gol la filme. La seriale, în ordinea sezoanelor, fără „specialele” din
    /// sezonul 0, pe care Netflix nu le arată nici el în listă.
    pub episodes: Vec<Episode>,
}

#[derive(uniffi::Record)]
pub struct Episode {
    /// Id-ul cerut la `stream/`: `tt…:sezon:episod`.
    pub id: String,
    pub season: u32,
    pub number: u32,
    pub title: String,
    pub overview: Option<String>,
    pub thumbnail: Option<String>,
    /// Doar data („2008-01-20”), fără oră.
    pub released: Option<String>,
}

/// `None` când Cinemeta nu răspunde; ecranul arată atunci „Încearcă din nou”.
#[uniffi::export]
pub fn title_details(kind: String, id: String) -> Option<Details> {
    let meta = runtime().block_on(cinemeta::meta(&kind, &id))?;
    Some(details(meta))
}

fn details(meta: Meta) -> Details {
    let mut episodes = Vec::new();
    for video in &meta.videos {
        if let Some(episode) = episode(video) {
            episodes.push(episode);
        }
    }
    episodes.sort_by_key(|episode| (episode.season, episode.number));
    let rating = match &meta.imdb_rating {
        Some(rating) => rating.first().and_then(|text| text.parse().ok()),
        None => None,
    };
    Details {
        year: meta.year(),
        minutes: meta.minutes(),
        genres: meta.genre_list(),
        cast: meta.cast_list(),
        directors: meta.directors(),
        rating,
        episodes,
        id: meta.id,
        kind: meta.kind,
        name: meta.name,
        poster: meta.poster,
        background: meta.background,
        logo: meta.logo,
        description: meta.description,
    }
}

fn episode(video: &Video) -> Option<Episode> {
    let season = video.season_no()?;
    let number = video.episode_no()?;
    if season == 0 {
        return None;
    }
    let mut released = video.released.clone();
    if let Some(date) = &mut released {
        date.truncate(10);
    }
    Some(Episode {
        id: video.id.clone(),
        season,
        number,
        title: video.label(),
        overview: video.overview.clone(),
        thumbnail: video.thumbnail.clone(),
        released,
    })
}

#[cfg(test)]
mod tests {
    use super::*;

    fn video(season: &str, number: &str) -> Video {
        let json = format!(r#"{{"id":"tt1:{season}:{number}","season":{season},"episode":{number},"name":"E","released":"2008-01-20T02:00:00.000Z"}}"#);
        serde_json::from_str(&json).unwrap()
    }

    #[test]
    fn episodes_skip_specials_and_come_in_order() {
        let meta = Meta {
            videos: vec![video("2", "1"), video("0", "1"), video("1", "2"), video("1", "1")],
            ..Meta::default()
        };
        let details = details(meta);
        let order: Vec<(u32, u32)> = details.episodes.iter().map(|e| (e.season, e.number)).collect();
        assert_eq!(order, vec![(1, 1), (1, 2), (2, 1)]);
        assert_eq!(details.episodes[0].released.as_deref(), Some("2008-01-20"));
    }
}
