//! Pagina și sursa unui titlu de pe Internet Archive, în aceleași forme ca un
//! titlu Cinemeta (`Details`, `Source`), ca ecranele să nu știe de unde vine. Un
//! serial de cinema are capitolele ca episoade ale sezonului 1, cu imaginea
//! fiecăruia, ca pe desktop. Sursa e fișierul de pe archive.org, redat prin HTTP.

use noctura_core::archive_title::tidy;

use crate::archive::{SOURCE_NAME, chapter_of, file_url, ident, thumb_url, title_id};
use crate::archive_meta::{archive_meta, file_facts, torrent_hash};
use crate::details::{Details, Episode};
use crate::sources::Source;

pub fn archive_details(id: &str) -> Option<Details> {
    let ident = ident(id);
    let meta = archive_meta(ident)?.meta;
    let mut episodes = Vec::new();
    for chapter in &meta.episodes {
        episodes.push(Episode {
            id: format!("{}:1:{}", title_id(ident), chapter.number),
            season: 1,
            number: chapter.number,
            title: chapter.title.clone(),
            overview: None,
            thumbnail: chapter.thumbnail.clone(),
            released: None,
        });
    }
    let (name, year) = tidy(&meta.title, meta.year);
    Some(Details {
        id: title_id(ident),
        kind: if episodes.is_empty() { "movie" } else { "series" }.to_string(),
        name,
        poster: Some(thumb_url(ident)),
        background: None,
        logo: None,
        description: Some(meta.about).filter(|about| !about.is_empty()),
        year,
        minutes: if episodes.is_empty() { meta.minutes } else { None },
        rating: None,
        genres: Vec::new(),
        cast: Vec::new(),
        directors: Vec::new(),
        episodes,
    })
}

/// Fișierul filmului sau al capitolului cerut, ca singura sursă a titlului.
pub fn archive_sources(id: &str) -> Vec<Source> {
    let ident = ident(id);
    let Some(found) = archive_meta(ident) else { return Vec::new() };
    let name = match chapter_of(id) {
        Some(wanted) => found.meta.episodes.iter().find(|chapter| chapter.number == wanted).and_then(|chapter| chapter.file.clone()),
        None => found.meta.video.map(|video| video.name),
    };
    let Some(name) = name else { return Vec::new() };
    let (index, bytes) = file_facts(&found.files, &name);
    let size = size_text(bytes);
    let link = file_url(ident, &name);
    vec![Source {
        addon: SOURCE_NAME.to_string(),
        label: format!("{name} · {size}"),
        quality: noctura_core::pick_text::quality(&name).unwrap_or(0),
        seeders: None,
        size: Some(size),
        cam: false,
        key: link.clone(),
        link,
        torrent: false,
        file_idx: Some(index),
        filename: Some(name),
        flags: Vec::new(),
        foreign: false,
        dv_only: false,
        chosen: false,
        info_hash: torrent_hash(&found.files),
    }]
}

/// Ca mărimile scrise de add-on-uri („1.4 GB”, „650 MB”).
fn size_text(bytes: u64) -> String {
    let mb = bytes as f64 / 1_000_000.;
    if mb >= 1000. { format!("{:.1} GB", mb / 1000.) } else { format!("{mb:.0} MB") }
}
