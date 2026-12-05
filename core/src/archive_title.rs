//! Pagina și sursa unui titlu de pe Internet Archive, în aceleași forme ca un
//! titlu Cinemeta (`Details`, `Source`), ca ecranele să nu știe de unde vine. Un
//! serial de cinema are capitolele ca episoade ale sezonului 1. Sursa e fișierul
//! de pe archive.org, redat direct prin HTTP.

use crate::archive::{NAME, chapter_of, file_url, ident, thumb_url, title_id};
use crate::archive_files::{ArchiveFile, chapters, main_video};
use crate::archive_meta::archive_meta;
use crate::details::{Details, Episode};
use crate::sources::Source;

pub fn archive_details(id: &str) -> Option<Details> {
    let ident = ident(id);
    let meta = archive_meta(ident)?;
    let mut episodes = Vec::new();
    for (number, title, _) in chapters(&meta.videos) {
        let id = format!("{}:1:{number}", title_id(ident));
        episodes.push(Episode { id, season: 1, number, title, overview: None, thumbnail: None, released: None });
    }
    let minutes = main_video(&meta.videos).map(|file| (file.seconds / 60.).round() as u32).filter(|m| *m > 0);
    Some(Details {
        id: title_id(ident),
        kind: if episodes.is_empty() { "movie" } else { "series" }.to_string(),
        name: meta.name,
        poster: Some(thumb_url(ident)),
        background: None,
        logo: None,
        description: meta.description,
        year: meta.year,
        minutes: if episodes.is_empty() { minutes } else { None },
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
    let Some(meta) = archive_meta(ident) else { return Vec::new() };
    let file = match chapter_of(id) {
        Some(wanted) => chapters(&meta.videos).into_iter().find(|(number, _, _)| *number == wanted).map(|(_, _, file)| file),
        None => main_video(&meta.videos),
    };
    match file {
        Some(file) => vec![source(ident, file, meta.btih)],
        None => Vec::new(),
    }
}

fn source(ident: &str, file: &ArchiveFile, btih: Option<String>) -> Source {
    let size = size_text(file.size);
    let link = file_url(ident, &file.name);
    Source {
        addon: NAME.to_string(),
        label: format!("{} · {}", file.name, size),
        quality: crate::source_text::quality(&file.name).unwrap_or(0),
        seeders: None,
        size: Some(size),
        cam: false,
        key: link.clone(),
        link,
        torrent: false,
        file_idx: Some(file.index),
        filename: Some(file.name.clone()),
        flags: Vec::new(),
        foreign: false,
        dv_only: false,
        chosen: false,
        info_hash: btih,
    }
}

/// Ca mărimile scrise de add-on-uri („1.4 GB”, „650 MB”).
fn size_text(bytes: u64) -> String {
    let mb = bytes as f64 / 1_000_000.;
    if mb >= 1000. { format!("{:.1} GB", mb / 1000.) } else { format!("{mb:.0} MB") }
}
