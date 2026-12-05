//! Filmele libere și din domeniul public de pe Internet Archive, ca pe desktop
//! (`archive.rs` acolo). Pe telefon un titlu de acolo are id-ul `ia:{identificator}`
//! (la capitolele unui serial `ia:{identificator}:1:{capitol}`), ca restul
//! aplicației să-l poată deosebi de titlurile Cinemeta (`tt…`) fără alt câmp.
//! Filmul se redă direct prin HTTP de pe archive.org: fără torrent, fără seed,
//! deci fără baterie și date trimise altora.

/// Sursa în istoric și la sincronizare, scrisă la fel ca pe desktop.
pub const SOURCE: &str = "archive-org";
/// Nume propriu: nu se traduce.
pub const NAME: &str = "Internet Archive";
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

pub fn metadata_url(ident: &str) -> String {
    format!("https://archive.org/metadata/{ident}")
}

/// Miniatura pe care o arată și site-ul.
pub fn thumb_url(ident: &str) -> String {
    format!("https://archive.org/services/img/{ident}")
}

/// Numele pot avea spații sau „/” (subfoldere), deci fiecare bucată se codifică separat.
pub fn file_url(ident: &str, name: &str) -> String {
    let mut url = format!("https://archive.org/download/{}", urlencoding_part(ident));
    for part in name.split('/') {
        url.push('/');
        url.push_str(&urlencoding_part(part));
    }
    url
}

fn urlencoding_part(text: &str) -> String {
    url::form_urlencoded::byte_serialize(text.as_bytes()).collect::<String>().replace('+', "%20")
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
