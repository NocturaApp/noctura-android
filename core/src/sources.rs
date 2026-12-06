//! Sursele unui film sau episod: întrebăm deodată toate add-on-urile instalate
//! care dau surse pentru el, apoi le ordonăm (`source_rank.rs`). Ce nu se poate
//! reda în aplicație (pagini web, YouTube) nu ajunge în listă.

use noctura_addons::Addon;
use noctura_core::version::Version;

use crate::addons_store::load;
use crate::net::{http, runtime};
use crate::source_of::source;
use crate::source_rank::ordered;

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
    /// Steagurile limbilor puse de add-on („🇬🇧”, „🇷🇺”).
    pub flags: Vec<String>,
    /// Doar dublaj într-o limbă pe care omul n-o vorbește (`source_lang.rs`).
    pub foreign: bool,
    /// Dolby Vision fără HDR: culori greșite în mpv (`noctura_core::pick_hdr`).
    pub dv_only: bool,
    /// Ce o deosebește de altele, pentru „Aleasă de tine” (`source_chosen.rs`).
    pub key: String,
    pub chosen: bool,
    /// Hash-ul torrentului unei surse HTTP care are și torrent (Internet Archive):
    /// progresul se scrie sub el, ca desktopul să recunoască filmul.
    pub info_hash: Option<String>,
}

/// `id` e id-ul IMDb al filmului sau al episodului (`tt…:sezon:episod`).
#[uniffi::export]
pub fn find_sources(kind: String, id: String) -> Vec<Source> {
    if crate::archive::is_archive(&id) {
        return crate::archive_title::archive_sources(&id);
    }
    let mut tasks = Vec::new();
    for addon in load() {
        if addon.manifest.serves("stream", &kind, &id) {
            let (kind, id) = (kind.clone(), id.clone());
            tasks.push(runtime().spawn(async move { ask(addon, kind, id).await }));
        }
    }
    let mut versions = Vec::new();
    for task in tasks {
        versions.extend(runtime().block_on(task).unwrap_or_default());
    }
    let mut sources = Vec::new();
    for candidate in ordered(&versions) {
        if let Some(source) = source(&candidate) {
            sources.push(source);
        }
    }
    if let Some(chosen) = crate::source_chosen::chosen_key(&id) {
        for source in &mut sources {
            source.chosen = crate::source_chosen::same(&chosen, &source.key);
        }
    }
    // Sortarea păstrează ordinea de mai sus; doar alegerea omului urcă prima.
    sources.sort_by_key(|source| !source.chosen);
    sources
}

async fn ask(addon: Addon, kind: String, id: String) -> Vec<Version> {
    let streams = match addon.streams(&http(), &kind, &id).await {
        Ok(streams) => streams,
        Err(error) => {
            eprintln!("noctura: {} n-a dat surse: {error:#}", addon.manifest.name);
            return Vec::new();
        }
    };
    let mut versions = Vec::new();
    for stream in streams {
        if let Some(play) = stream.play() {
            versions.push(Version { addon: addon.manifest.name.clone(), label: stream.label(), play });
        }
    }
    versions
}
