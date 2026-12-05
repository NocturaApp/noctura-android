//! Capitolele din fișierul filmului, pentru „Sari peste intro”, ca pe desktop
//! (`chapters.rs` acolo). Multe episoade au capitole numite „Intro”, „Opening”
//! sau „Recap”; cât poziția e într-unul, playerul arată butonul și sare la
//! începutul capitolului următor. Fără astfel de nume nu ghicim nimic. Tot de
//! aici aflăm când a început genericul de final, ca „Urmează” să apară de atunci.

use serde::Deserialize;

/// Un capitol, cum îl dă mpv în `chapter-list` (JSON).
#[derive(Deserialize)]
struct Chapter {
    #[serde(default)]
    title: String,
    time: f64,
}

/// Ce se poate sări acum: un intro sau un rezumat, și unde se termină.
#[derive(uniffi::Record)]
pub struct Skip {
    pub recap: bool,
    pub end: f64,
}

#[uniffi::export]
pub fn skippable_at(chapters_json: String, position: f64) -> Option<Skip> {
    let chapters: Vec<Chapter> = serde_json::from_str(&chapters_json).unwrap_or_default();
    let index = current(&chapters, position)?;
    let recap = match kind_of(&chapters[index].title)? {
        Kind::Intro => false,
        Kind::Recap => true,
    };
    // Ultimul capitol n-are sfârșit cunoscut: nu sărim până la finalul filmului.
    let end = chapters.get(index + 1)?.time;
    Some(Skip { recap, end })
}

/// Dacă a început genericul de final. Primul capitol nu se pune: acolo
/// „Credits” e genericul de început.
#[uniffi::export]
pub fn in_credits(chapters_json: String, position: f64) -> bool {
    let chapters: Vec<Chapter> = serde_json::from_str(&chapters_json).unwrap_or_default();
    match current(&chapters, position) {
        Some(index) if index > 0 => is_ending(&chapters[index].title),
        _ => false,
    }
}

fn current(chapters: &[Chapter], position: f64) -> Option<usize> {
    let mut found = None;
    for (index, chapter) in chapters.iter().enumerate() {
        if chapter.time <= position {
            found = Some(index);
        }
    }
    found
}

enum Kind {
    Intro,
    Recap,
}

/// După cuvintele din titlu, ca „Opening Credits” să conteze, dar „Development” nu.
fn kind_of(title: &str) -> Option<Kind> {
    for word in words(title) {
        match word.as_str() {
            "intro" | "opening" | "op" => return Some(Kind::Intro),
            "recap" | "previously" => return Some(Kind::Recap),
            _ => {}
        }
    }
    None
}

/// „End Credits”, „Ending”, „ED” (la anime), „Preview”; „Opening Credits” e intro.
fn is_ending(title: &str) -> bool {
    if kind_of(title).is_some() {
        return false;
    }
    words(title).iter().any(|word| matches!(word.as_str(), "credits" | "ending" | "outro" | "ed" | "preview"))
}

fn words(title: &str) -> Vec<String> {
    title.to_lowercase().split(|c: char| !c.is_alphanumeric()).map(String::from).collect()
}

#[cfg(test)]
mod tests {
    use super::*;

    const LIST: &str = r#"[{"title":"Recap","time":0},{"title":"Opening","time":40},{"title":"Episode","time":130},{"title":"End Credits","time":1300}]"#;

    #[test]
    fn finds_intro_and_recap() {
        assert!(skippable_at(LIST.into(), 10.).unwrap().recap);
        assert_eq!(skippable_at(LIST.into(), 50.).unwrap().end, 130.);
        assert!(skippable_at(LIST.into(), 200.).is_none());
    }

    #[test]
    fn finds_credits() {
        assert!(in_credits(LIST.into(), 1310.));
        assert!(!in_credits(LIST.into(), 200.));
        assert!(!in_credits("garbage".into(), 5.));
    }
}
