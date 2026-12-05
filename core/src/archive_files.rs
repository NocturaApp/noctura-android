//! Fișierele video ale unui titlu de pe Internet Archive, din lista `files` a
//! metadatelor. Ca pe desktop (`archive_video.rs`, `archive_chapters.rs`): doar
//! fișierele urcate de om („original”), nu copiile făcute de archive.org, iar
//! dintre ele cel mai mare e filmul. Un titlu cu mai multe fișiere numerotate
//! („E04 - Battling the Sea Beast.mp4”) e un serial de cinema, cu capitole.

use noctura_torrent::{episode_in_name, episode_title};
use serde_json::Value;

const VIDEO: [&str; 8] = ["mp4", "m4v", "mkv", "webm", "mov", "avi", "ogv", "mpeg"];

pub struct ArchiveFile {
    pub name: String,
    pub size: u64,
    /// Durata, când archive.org a măsurat-o.
    pub seconds: f64,
    /// Locul în lista `files`: deosebește în progres capitolele aceluiași titlu.
    pub index: u32,
}

pub fn videos(files: &Value) -> Vec<ArchiveFile> {
    let mut list = Vec::new();
    for (index, file) in files.as_array().into_iter().flatten().enumerate() {
        let name = file["name"].as_str().unwrap_or_default();
        let extension = name.rsplit('.').next().unwrap_or_default().to_lowercase();
        if file["source"] != "original" || !VIDEO.contains(&extension.as_str()) {
            continue;
        }
        let size = file["size"].as_str().and_then(|size| size.parse().ok()).unwrap_or(0);
        let seconds = file["length"].as_str().and_then(|length| length.parse().ok()).unwrap_or(0.);
        list.push(ArchiveFile { name: name.to_string(), size, seconds, index: index as u32 });
    }
    list
}

/// Fișierul care se redă pentru un film: cel mai mare.
pub fn main_video(videos: &[ArchiveFile]) -> Option<&ArchiveFile> {
    videos.iter().max_by_key(|file| file.size)
}

/// Capitolele, în ordine, cu numărul și titlul lor; goale la un film. Un capitol
/// urcat în două formate apare o singură dată (primul, de obicei MP4-ul).
pub fn chapters(videos: &[ArchiveFile]) -> Vec<(u32, String, &ArchiveFile)> {
    let mut list: Vec<(u32, String, &ArchiveFile)> = Vec::new();
    for file in videos {
        let Some(found) = episode_in_name(&file.name) else { continue };
        if list.iter().any(|(number, _, _)| *number == found.episode) {
            continue;
        }
        let title = episode_title(&file.name).unwrap_or_else(|| file.name.clone());
        list.push((found.episode, title, file));
    }
    list.sort_by_key(|(number, _, _)| *number);
    // Un singur fișier numerotat e un film cu numele ciudat, nu un serial.
    if list.len() < 2 {
        list.clear();
    }
    list
}
