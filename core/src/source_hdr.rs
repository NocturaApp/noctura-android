//! Dolby Vision fără HDR, citit din textul sursei, ca pe desktop (`pick_hdr.rs`).
//! Sursele „DV” fără „HDR” sunt de obicei profilul 5, pe care mpv nu-l poate
//! desena fără strat HDR: filmul iese verde și mov. „Redă” le pune la coadă.

use crate::source_text::words;

pub fn dolby_vision_only(label: &str) -> bool {
    let found = words(label);
    let has = |word: &str| found.iter().any(|w| w == word);
    let vision = has("dv") || has("dovi") || (has("dolby") && has("vision"));
    let hdr = has("hdr") || has("hdr10") || has("hdr10plus") || has("hlg");
    vision && !hdr
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn dolby_vision_alone_is_flagged() {
        assert!(dolby_vision_only("Film 2160p DV WEB-DL"));
        assert!(!dolby_vision_only("Film 2160p DV HDR10 WEB-DL"));
        assert!(!dolby_vision_only("Film 1080p"));
    }
}
