//! Folderele aplicației, primite de la Kotlin la pornire (`set_folders`). Pe Android
//! nu le putem afla din Rust: fiecare aplicație are folderele ei, pe care doar
//! sistemul le știe (`Context.filesDir` și `Context.cacheDir`).

use std::path::PathBuf;
use std::sync::OnceLock;

struct Folders {
    data: PathBuf,
    cache: PathBuf,
}

static FOLDERS: OnceLock<Folders> = OnceLock::new();

/// `data_dir` păstrează add-on-urile; `cache_dir` filmele, pe care sistemul le
/// poate șterge când telefonul rămâne fără loc, fără să strice nimic.
#[uniffi::export]
pub fn set_folders(data_dir: String, cache_dir: String) {
    let _ = FOLDERS.set(Folders {
        data: PathBuf::from(data_dir),
        cache: PathBuf::from(cache_dir),
    });
}

/// Până la `set_folders` (în teste) folosim folderul temporar.
pub fn data() -> PathBuf {
    match FOLDERS.get() {
        Some(folders) => folders.data.clone(),
        None => std::env::temp_dir(),
    }
}

pub fn cache() -> PathBuf {
    match FOLDERS.get() {
        Some(folders) => folders.cache.clone(),
        None => std::env::temp_dir(),
    }
}
