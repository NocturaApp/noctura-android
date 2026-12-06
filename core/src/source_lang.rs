//! Limba aplicației, dată de Android la pornire, și steagurile din textul unei
//! surse (Torrentio: „🇷🇺”), arătate în „Altă sursă” ca omul să aleagă singur.
//! Dacă o sursă are doar sunet străin decide `noctura_core::pick_audio`, ca pe
//! desktop (`source_rank.rs`).

use std::sync::Mutex;

/// Limba aplicației, dată de Android la pornire (`set_app_language`).
static LANG: Mutex<String> = Mutex::new(String::new());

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

fn is_regional(c: char) -> bool {
    ('\u{1F1E6}'..='\u{1F1FF}').contains(&c)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn reads_flags_once_in_order() {
        assert_eq!(flags("Film 🇬🇧 / 🇷🇺 1080p"), vec!["🇬🇧", "🇷🇺"]);
    }
}
