//! Filmele libere și din domeniul public de pe Internet Archive, ca pe desktop
//! (`archive.rs` acolo). Pe telefon un titlu de acolo are id-ul `ia:{identificator}`
//! (la capitolele unui serial `ia:{identificator}:1:{capitol}`), ca restul
//! aplicației să-l poată deosebi de titlurile Cinemeta (`tt…`) fără alt câmp.
//! Filmul se redă direct prin HTTP de pe archive.org: fără torrent, fără seed,
//! deci fără baterie și date trimise altora.

// Adresele archive.org și numele sursei (în istoric și la sincronizare), aceleași
// ca pe desktop; aici e doar forma id-urilor de pe telefon.
pub use noctura_core::archive::{SOURCE, SOURCE_NAME, file_url, thumb_url};

const PREFIX: &str = "ia:";

pub fn is_archive(id: &str) -> bool {
    id.starts_with(PREFIX)
}

/// `ia:Sintel` și `ia:Sintel:1:4` dau amândouă `Sintel`.
pub fn ident(id: &str) -> &str {
    let rest = id.strip_prefix(PREFIX).unwrap_or(id);
    rest.split(':').next().unwrap_or(rest)
}

pub fn title_id(ident: &str) -> String {
    format!("{PREFIX}{ident}")
}

/// Capitolul cerut din `ia:x:1:4`; `None` pentru un film.
pub fn chapter_of(id: &str) -> Option<u32> {
    let parts: Vec<&str> = id.split(':').collect();
    match parts.as_slice() {
        ["ia", _, _, chapter] => chapter.parse().ok(),
        _ => None,
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn ids_and_links() {
        assert_eq!(ident("ia:Sintel:1:4"), "Sintel");
        assert_eq!(chapter_of("ia:Sintel:1:4"), Some(4));
        assert_eq!(chapter_of("ia:Sintel"), None);
        assert_eq!(file_url("a b", "x/E01 - Ray.mp4"), "https://archive.org/download/a%20b/x/E01%20-%20Ray.mp4");
    }
}
