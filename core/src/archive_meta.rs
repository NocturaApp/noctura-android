//! Metadatele unui titlu de pe Internet Archive (`archive.org/metadata/{id}`):
//! titlul, anul, descrierea, durata, hash-ul torrentului și fișierele video. Ca pe
//! desktop (`archive_meta.rs`), răspunsul se citește câmp cu câmp, fiindcă
//! archive.org dă același câmp uneori ca text, alteori ca listă sau ca număr.

use serde_json::Value;

use crate::archive::metadata_url;
use crate::archive_files::{ArchiveFile, videos};
use crate::archive_text::{strip_html, text, tidy_title, year_of};
use crate::net::{http, runtime};

pub struct ArchiveMeta {
    pub name: String,
    pub year: Option<u32>,
    pub description: Option<String>,
    /// Hash-ul torrentului făcut de archive.org: progresul se scrie sub el, ca pe
    /// desktop, unde același titlu se redă din torrent.
    pub btih: Option<String>,
    pub videos: Vec<ArchiveFile>,
}

/// `None` când archive.org nu răspunde sau titlul nu are niciun video.
pub fn archive_meta(ident: &str) -> Option<ArchiveMeta> {
    let body = runtime().block_on(fetch(ident));
    match body {
        Ok(body) => parse(&body),
        Err(error) => {
            eprintln!("noctura: archive.org n-a dat {ident}: {error:#}");
            None
        }
    }
}

async fn fetch(ident: &str) -> anyhow::Result<Value> {
    let response = http().get(metadata_url(ident)).send().await?.error_for_status()?;
    Ok(response.json().await?)
}

pub fn parse(body: &Value) -> Option<ArchiveMeta> {
    let meta = &body["metadata"];
    let videos = videos(&body["files"]);
    if videos.is_empty() {
        return None;
    }
    let (name, year_in_name) = tidy_title(&text(&meta["title"]).unwrap_or_default());
    let year = year_of(&meta["year"]).or_else(|| year_of(&meta["date"])).or(year_in_name);
    Some(ArchiveMeta {
        name,
        year,
        description: text(&meta["description"]).map(|html| strip_html(&html)),
        btih: torrent_hash(&body["files"]),
        videos,
    })
}

fn torrent_hash(files: &Value) -> Option<String> {
    for file in files.as_array().into_iter().flatten() {
        if let Some(hash) = file["btih"].as_str() {
            return Some(hash.to_lowercase());
        }
    }
    None
}
