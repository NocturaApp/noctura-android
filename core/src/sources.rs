//! Sursele unui film sau episod: întrebăm deodată toate add-on-urile instalate
//! care dau surse pentru el, apoi le ordonăm (`source_rank.rs`). Ce nu se poate
//! reda în aplicație (pagini web, YouTube) nu ajunge în listă.

use noctura_addons::{Addon, Play, Stream};

use crate::addons_store::load;
use crate::net::{http, runtime};
use crate::source_text::{is_cam, quality, seeders, size};

#[derive(uniffi::Record, Clone)]
pub struct Source {
    pub addon: String,
    /// Tot textul sursei, pe un rând, pentru lista de surse.
    pub label: String,
    /// Înălțimea imaginii; 0 când nu scrie nicăieri.
    pub quality: u32,
    pub seeders: Option<u32>,
    pub size: Option<String>,
    pub cam: bool,
    /// Magnet pentru torrent sau adresa unui fișier pe care playerul o citește direct.
    pub link: String,
    pub torrent: bool,
    pub file_idx: Option<u32>,
    pub filename: Option<String>,
}

/// `id` e id-ul IMDb al filmului sau al episodului (`tt…:sezon:episod`).
#[uniffi::export]
pub fn find_sources(kind: String, id: String) -> Vec<Source> {
    let mut tasks = Vec::new();
    for addon in load() {
        if addon.manifest.serves("stream", &kind, &id) {
            let (kind, id) = (kind.clone(), id.clone());
            tasks.push(runtime().spawn(async move { ask(addon, kind, id).await }));
        }
    }
    let mut sources = Vec::new();
    for task in tasks {
        sources.extend(runtime().block_on(task).unwrap_or_default());
    }
    crate::source_rank::rank(&mut sources);
    sources
}

async fn ask(addon: Addon, kind: String, id: String) -> Vec<Source> {
    let streams = match addon.streams(http(), &kind, &id).await {
        Ok(streams) => streams,
        Err(error) => {
            eprintln!("noctura: {} n-a dat surse: {error:#}", addon.manifest.name);
            return Vec::new();
        }
    };
    let mut sources = Vec::new();
    for stream in streams {
        if let Some(source) = source(&addon.manifest.name, &stream) {
            sources.push(source);
        }
    }
    sources
}

fn source(addon: &str, stream: &Stream) -> Option<Source> {
    let label = stream.label();
    let (link, torrent, file_idx, filename) = match stream.play()? {
        Play::Torrent { magnet, file_idx, filename } => (magnet, true, file_idx, filename),
        Play::Url(url) => (url, false, None, None),
        Play::External(_) => return None,
    };
    Some(Source {
        addon: addon.to_string(),
        quality: quality(&label).unwrap_or(0),
        seeders: seeders(&label),
        size: size(&label),
        cam: is_cam(&label),
        label,
        link,
        torrent,
        file_idx: file_idx.map(|index| index as u32),
        filename,
    })
}
