//! Cât spune fiecare notă (`taste_note.rs`) despre gust, cu regulile desktopului
//! (`note_weight.rs` acolo), și când un titlu nu mai are ce căuta printre
//! recomandări. Separat de `taste_profile.rs`, ca regulile să încapă pe o pagină.

use crate::taste_note::Note;

/// Oprit în primele minute e „lăsat” abia după atâtea zile fără întoarcere;
/// până atunci poate doar a pus pauză.
const GRACE_DAYS: u64 = 7;

/// Cât spune o notă despre gust; negativă când omul a renunțat la titlu.
pub fn note_weight(note: &Note, now: u64) -> f32 {
    let mut weight = 0.25 * note.opened.min(4) as f32;
    if note.listed {
        weight += 1.5;
    }
    if note.unlisted {
        weight -= 0.5;
    }
    if note.liked {
        weight += 3.;
    }
    if note.disliked {
        weight -= 4.;
    }
    if note.plays > 0 {
        let left = now.saturating_sub(note.last) > GRACE_DAYS * 86_400;
        weight += match note.reached {
            reached if reached >= 0.9 => 3.,
            reached if reached >= 0.5 => 2.,
            reached if reached >= 0.1 => 1.,
            _ if note.seconds > 0. && left => -1.5,
            _ if note.seconds > 0. => 0.5,
            _ => 1.,
        };
        // Pornit din nou: i-a plăcut.
        weight += 0.5 * (note.plays - 1).min(3) as f32;
    }
    weight
}

/// Pornit deja sau respins cu 👎: nu mai e o recomandare.
pub fn done(note: Option<&Note>) -> bool {
    note.is_some_and(|note| note.plays > 0 || note.disliked)
}

/// `done`, sau pus deja în „Lista mea” ori apreciat: omul îl știe deja.
pub fn known(note: Option<&Note>) -> bool {
    done(note) || note.is_some_and(|note| note.listed || note.liked)
}
