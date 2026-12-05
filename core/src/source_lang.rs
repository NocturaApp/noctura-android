//! Limba sunetului unei surse, ca pe desktop (`pick_audio.rs`, `lang_audio.rs`):
//! „Redă” nu pornește un film doar cu dublaj rusesc pentru cineva care vorbește
//! română. O recunoaștem după steagurile puse de add-on (Torrentio: „🇷🇺”) sau
//! după un titlu cu litere chirilice, când nimic nu arată engleza sau limba omului.
//! Steagurile se arată și în „Altă sursă”, ca omul să aleagă singur.

use std::sync::Mutex;

/// Limba aplicației, dată de Android la pornire (`set_app_language`).
static LANG: Mutex<String> = Mutex::new(String::new());

/// Cuvinte care arată că fișierul are și sunetul în engleză.
const ENGLISH_WORDS: [&str; 5] = ["eng", "english", "multi", "dual", "original"];

#[uniffi::export]
pub fn set_app_language(code: String) {
    *LANG.lock().unwrap_or_else(|poisoned| poisoned.into_inner()) = code;
}

pub fn app_language() -> String {
    LANG.lock().unwrap_or_else(|poisoned| poisoned.into_inner()).clone()
}

/// Steagurile din text, în ordine, fiecare o singură dată.
pub fn flags(label: &str) -> Vec<String> {
    let letters: Vec<char> = label.chars().collect();
    let mut found: Vec<String> = Vec::new();
    for pair in letters.windows(2) {
        if is_regional(pair[0]) && is_regional(pair[1]) {
            let flag: String = pair.iter().collect();
            if !found.contains(&flag) {
                found.push(flag);
            }
        }
    }
    found
}

/// Sursa are sunet doar într-o limbă pe care omul n-a ales-o și care nu e engleza.
pub fn foreign_only(label: &str) -> bool {
    let lang = app_language();
    let understood = lang_flags("en").iter().chain(lang_flags(&lang)).any(|flag| label.contains(flag));
    let english = crate::source_text::words(label).iter().any(|word| ENGLISH_WORDS.contains(&word.as_str()));
    if understood || english {
        return false;
    }
    // Pentru cine a ales rusa, literele chirilice nu înseamnă o limbă străină.
    let cyrillic = lang != "ru" && label.chars().any(|c| ('\u{0400}'..='\u{04FF}').contains(&c));
    !flags(label).is_empty() || cyrillic
}

fn is_regional(c: char) -> bool {
    ('\u{1F1E6}'..='\u{1F1FF}').contains(&c)
}

/// Steagurile care înseamnă limba aceasta în textul unei surse.
fn lang_flags(lang: &str) -> &'static [&'static str] {
    match lang {
        "ro" => &["🇷🇴", "🇲🇩"],
        "en" => &["🇬🇧", "🇺🇸"],
        "zh" => &["🇨🇳", "🇹🇼"],
        "hi" => &["🇮🇳"],
        "es" => &["🇪🇸", "🇲🇽"],
        "ar" => &["🇸🇦"],
        "fr" => &["🇫🇷"],
        "bn" => &["🇧🇩"],
        "pt" => &["🇵🇹", "🇧🇷"],
        "ru" => &["🇷🇺"],
        "id" => &["🇮🇩"],
        "ur" => &["🇵🇰"],
        "de" => &["🇩🇪"],
        "ja" => &["🇯🇵"],
        _ => &[],
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn reads_flags_and_dubs() {
        assert_eq!(flags("Film 🇬🇧 / 🇷🇺 1080p"), vec!["🇬🇧", "🇷🇺"]);
        set_app_language("ro".into());
        assert!(foreign_only("Film 1080p 🇷🇺"));
        assert!(!foreign_only("Film 1080p 🇬🇧 / 🇷🇺"));
        assert!(!foreign_only("Film MULTI 🇷🇺"));
        assert!(foreign_only("Фильм 1080p"));
        assert!(!foreign_only("Film.2023.1080p.WEB-DL"));
    }
}
