//! Ordinea add-on-urilor comunității după popularitate, ca pe desktop
//! (`addon_popular.rs` acolo). Lista JSON de pe stremio-addons.net nu spune cât
//! de folosit e un add-on; pagina lor „Popular” îl arată doar ca ordinea
//! linkurilor `/addons/<nume>`. Dacă pagina își schimbă forma, nu găsim nimic
//! și rămâne ordinea listei.

use noctura_addons::Listed;

/// Numele din linkurile `href="/addons/torrentio"`, o dată fiecare, în ordine.
pub fn slugs(html: &str) -> Vec<String> {
    let mut found: Vec<String> = Vec::new();
    for piece in html.split("href=\"/addons/").skip(1) {
        let name = piece.split('"').next().unwrap_or_default();
        let plain = name.chars().all(|c| c.is_ascii_lowercase() || c.is_ascii_digit() || c == '-');
        if !name.is_empty() && plain && !found.iter().any(|known| known == name) {
            found.push(name.to_string());
        }
    }
    found
}

/// „MediaFusion | ElfHosted” devine „mediafusion-elfhosted”, ca pe site.
pub fn slug(name: &str) -> String {
    let mut out = String::new();
    for letter in name.to_lowercase().chars() {
        match letter.is_ascii_alphanumeric() {
            true => out.push(letter),
            false if !out.is_empty() && !out.ends_with('-') => out.push('-'),
            false => {}
        }
    }
    out.trim_end_matches('-').to_string()
}

/// Întâi cele populare, în ordinea de pe site; apoi restul, în ordinea listei.
pub fn by_popularity(list: Vec<Listed>, popular: &[String]) -> Vec<Listed> {
    let mut rest = list;
    let mut sorted = Vec::new();
    for wanted in popular {
        if let Some(index) = rest.iter().position(|l| slug(&l.manifest.name) == *wanted) {
            sorted.push(rest.remove(index));
        }
    }
    sorted.extend(rest);
    sorted
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn slugs_keep_page_order_once() {
        let html = r#"<a href="/addons/torrentio">x</a><a href="/addons/comet"></a><a href="/addons/torrentio">"#;
        assert_eq!(slugs(html), vec!["torrentio", "comet"]);
    }

    #[test]
    fn slug_like_the_site() {
        assert_eq!(slug("MediaFusion | ElfHosted"), "mediafusion-elfhosted");
    }
}
