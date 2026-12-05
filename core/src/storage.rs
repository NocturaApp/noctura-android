//! Cât loc ocupă filmele descărcate și golirea lor, pentru Setări → Stocare. Ca
//! pe desktop, istoricul și progresul rămân: la „Redă” filmul se descarcă din nou.

use std::fs;
use std::os::unix::fs::MetadataExt;
use std::path::Path;

/// Cât ocupă de fapt pe disc folderul cu filme, în octeți. Torrentele își fac
/// fișierele la mărimea întreagă de la început, dar golite, deci numărăm
/// blocurile scrise, nu mărimea anunțată.
#[uniffi::export]
pub fn films_size() -> u64 {
    size_of(&crate::folders::cache().join("films"))
}

/// Șterge filmele de pe telefon. Dacă motorul a pornit deja, golirea o face el:
/// scoate întâi torrentele puse pe pauză, altfel ar crede că mai are bucățile.
#[uniffi::export]
pub fn clear_films() {
    let cleared = crate::playback::running().as_ref().map(|running| running.engine.clear());
    if let Some(cleared) = cleared {
        let _ = crate::net::runtime().block_on(cleared);
        return;
    }
    let folder = crate::folders::cache().join("films");
    let Ok(entries) = fs::read_dir(&folder) else { return };
    for entry in entries.flatten() {
        let path = entry.path();
        let gone = if path.is_dir() { fs::remove_dir_all(&path) } else { fs::remove_file(&path) };
        if let Err(error) = gone {
            eprintln!("noctura: {} nu s-a șters: {error}", path.display());
        }
    }
}

fn size_of(path: &Path) -> u64 {
    let Ok(meta) = fs::symlink_metadata(path) else { return 0 };
    if !meta.is_dir() {
        return meta.blocks() * 512;
    }
    let mut total = 0;
    for entry in fs::read_dir(path).into_iter().flatten().flatten() {
        total += size_of(&entry.path());
    }
    total
}

/// Adresa IP pe care o văd sursele și ceilalți din torrent, ca pe desktop
/// (`ip_check.rs` acolo): cu proxy, a proxy-ului. `None` fără rețea.
#[uniffi::export]
pub fn public_ip() -> Option<String> {
    let ask = async {
        let client = crate::net::http_like_torrents()?;
        anyhow::Ok(client.get("https://api.ipify.org").send().await?.text().await?)
    };
    match crate::net::runtime().block_on(ask) {
        Ok(text) => Some(text.trim().to_string()),
        Err(error) => {
            eprintln!("noctura: adresa IP n-a venit: {error:#}");
            None
        }
    }
}
