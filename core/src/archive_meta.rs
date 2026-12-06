//! Metadatele unui titlu de pe Internet Archive (`archive.org/metadata/{id}`),
//! citite de `noctura_core::archive_meta`, la fel ca pe desktop: titlul, anul,
//! descrierea, durata, fișierul video și capitolele unui serial de cinema. Lista
//! de fișiere rămâne și aici: din ea luăm mărimea, locul fișierului și hash-ul
//! torrentului, pe care progresul le folosește ca pe desktop.

use noctura_core::archive::metadata_url;
use noctura_core::archive_meta::parse;
use noctura_core::title_meta::Meta;
use serde_json::Value;

use crate::net::{http, runtime};

pub struct ArchiveMeta {
    pub meta: Meta,
    pub files: Vec<Value>,
}

/// `None` când archive.org nu răspunde sau titlul nu are niciun video.
pub fn archive_meta(ident: &str) -> Option<ArchiveMeta> {
    let body = match runtime().block_on(fetch(ident)) {
        Ok(body) => body,
        Err(error) => {
            eprintln!("noctura: archive.org n-a dat {ident}: {error:#}");
            return None;
        }
    };
    let meta = parse(&body, None).ok()?;
    meta.video.as_ref()?;
    let root: Value = serde_json::from_str(&body).ok()?;
    let files = root["files"].as_array().cloned().unwrap_or_default();
    Some(ArchiveMeta { meta, files })
}

async fn fetch(ident: &str) -> anyhow::Result<String> {
    let response = http().get(metadata_url(ident)).send().await?.error_for_status()?;
    Ok(response.text().await?)
}

/// Locul fișierului în listă și mărimea lui: locul deosebește în progres
/// capitolele aceluiași titlu.
pub fn file_facts(files: &[Value], name: &str) -> (u32, u64) {
    for (index, file) in files.iter().enumerate() {
        if file["name"].as_str() == Some(name) {
            let size = file["size"].as_str().and_then(|size| size.parse().ok()).unwrap_or(0);
            return (index as u32, size);
        }
    }
    (0, 0)
}

/// Hash-ul torrentului făcut de archive.org: progresul se scrie sub el, ca pe
/// desktop, unde același titlu se redă din torrent.
pub fn torrent_hash(files: &[Value]) -> Option<String> {
    for file in files {
        if let Some(hash) = file["btih"].as_str() {
            return Some(hash.to_lowercase());
        }
    }
    None
}
