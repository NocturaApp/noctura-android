//! Mărimea unei surse așa cum o scrie add-on-ul („1.51 GB”), ca s-o arătăm omului
//! în „Altă sursă”. Restul textului (calitatea, seederii, filmările din sală) îl
//! citește `noctura_core::pick_text`, la fel ca pe desktop.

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

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn reads_a_torrentio_size() {
        let text = "Torrentio 1080p · Film.2023.1080p.WEB-DL 👤 25 💾 1.51 GB ⚙️ ThePirateBay";
        assert_eq!(size(text).as_deref(), Some("1.51 GB"));
    }
}
