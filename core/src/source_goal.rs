//! Ce caută „Redă” după calitate, ales la configurare, ca pe desktop (`goal.rs` și
//! `pick_picture.rs` acolo): pentru streaming câștigă copiile WEB, ușoare, care
//! pornesc repede; pentru cea mai bună imagine, Blu-ray-ul, REMUX-ul și HDR-ul,
//! mai mari, dar cu mai multe detalii. Mai mult e mai bine.

use crate::source_text::words;

/// `goal`: 0 streaming (implicit), 1 cea mai bună imagine.
pub fn goal_points(label: &str, goal: u32) -> u32 {
    let found = words(label);
    let has = |word: &str| found.iter().any(|w| w == word);
    let web = has("web") || has("webdl") || has("webrip") || has("web-dl");
    let disc = has("bluray") || has("bdrip") || has("brrip") || has("bdremux");
    let remux = has("remux") || has("bdremux");
    let hdr = has("hdr") || has("hdr10") || has("hdr10plus") || has("dv");
    match goal {
        1 => remux as u32 * 2 + disc as u32 + hdr as u32,
        _ => match (web, remux) {
            (true, _) => 2,
            (false, true) => 0,
            (false, false) => 1,
        },
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn each_goal_prefers_its_copies() {
        let web = "Film.2020.1080p.WEB-DL.x264";
        let remux = "Film.2020.1080p.BluRay.REMUX.HDR";
        assert!(goal_points(web, 0) > goal_points(remux, 0));
        assert!(goal_points(remux, 1) > goal_points(web, 1));
    }
}
