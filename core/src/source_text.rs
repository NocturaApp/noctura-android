//! Ce aflăm citind textul unei surse („1080p · 👤 25 · 💾 1.51 GB”): calitatea,
//! seederii, mărimea și dacă e o filmare din sală. Copiat din desktop
//! (`crates/app/src/pick_text.rs` și `pick_filter.rs`); când alegerea surselor se
//! mută într-un crate comun (PLAN.md, „Întrebări deschise”), fișierul dispare.

/// Cuvinte care înseamnă o filmare din sală sau o copie de proastă calitate.
const CAM_WORDS: [&str; 10] = [
    "cam", "camrip", "hdcam", "ts", "hdts", "telesync", "tc", "hdtc", "telecine", "pdvd",
];

pub fn words(text: &str) -> Vec<String> {
    let mut list = Vec::new();
    for word in text.to_lowercase().split(|c: char| !c.is_alphanumeric()) {
        if !word.is_empty() {
            list.push(word.to_string());
        }
    }
    list
}

/// Înălțimea imaginii („1080p” → 1080, „4K” → 2160); prima găsită contează.
pub fn quality(text: &str) -> Option<u32> {
    for word in words(text) {
        match word.as_str() {
            "4k" | "uhd" => return Some(2160),
            "fhd" => return Some(1080),
            _ => {}
        }
        let digits = word.strip_suffix('p').or(word.strip_suffix('i'));
        if let Some(digits) = digits
            && let Ok(height) = digits.parse::<u32>()
            && (240..=4320).contains(&height)
        {
            return Some(height);
        }
    }
    None
}

/// Seederii raportați: „👤 25”, „👤25” sau „Seeders: 25”.
pub fn seeders(text: &str) -> Option<u32> {
    let lower = text.to_lowercase();
    for marker in ["👤", "seeders", "seeds"] {
        let Some(start) = lower.find(marker) else {
            continue;
        };
        let rest = lower[start + marker.len()..].trim_start_matches([' ', ':']);
        let digits: String = rest.chars().take_while(|c| c.is_ascii_digit()).collect();
        if let Ok(count) = digits.parse::<u32>() {
            return Some(count);
        }
    }
    None
}

/// Mărimea așa cum e scrisă („1.51 GB”), ca s-o arătăm omului.
pub fn size(text: &str) -> Option<String> {
    let parts: Vec<&str> = text.split_whitespace().collect();
    for (index, part) in parts.iter().enumerate() {
        let next = parts.get(index + 1).copied().unwrap_or("");
        let unit = next.to_lowercase();
        let is_unit = matches!(unit.as_str(), "gb" | "gib" | "mb" | "mib" | "tb" | "tib");
        if is_unit && part.replace(',', ".").parse::<f64>().is_ok() {
            return Some(format!("{part} {next}"));
        }
    }
    None
}

/// O filmare din sală; „film.ts” e doar un fișier MPEG-TS, deci terminația nu contează.
pub fn is_cam(text: &str) -> bool {
    let mut cleaned = String::new();
    for part in text.split_whitespace() {
        let lower = part.to_lowercase();
        cleaned.push_str(lower.strip_suffix(".ts").unwrap_or(&lower));
        cleaned.push(' ');
    }
    for word in words(&cleaned) {
        if CAM_WORDS.contains(&word.as_str()) {
            return true;
        }
    }
    false
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn reads_a_torrentio_line() {
        let text = "Torrentio 1080p · Film.2023.1080p.WEB-DL 👤 25 💾 1.51 GB ⚙️ ThePirateBay";
        assert_eq!(quality(text), Some(1080));
        assert_eq!(seeders(text), Some(25));
        assert_eq!(size(text).as_deref(), Some("1.51 GB"));
        assert!(!is_cam(text));
        assert!(is_cam("Film 2024 HDCAM x264"));
        assert!(!is_cam("Film.2024.1080p.ts"));
    }
}
