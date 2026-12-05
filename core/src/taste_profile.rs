//! Profilul de gust: un scor pentru fiecare trăsătură (`Film::keys`), adunat din
//! notele profilului (`taste_note.rs`) și din ce a ales la configurare. Aceleași
//! reguli ca pe desktop (`profile.rs`, `note_weight.rs`): un film văzut până la
//! capăt trage mult, unul lăsat după câteva minute trage în jos, 👎 bate orice.
//! Totul se stinge în timp, ca profilul să urmeze gustul de acum.

use std::collections::HashMap;

use crate::film::Film;
use crate::note_weight::note_weight;
use crate::taste_note::Touched;
use crate::taste_start::StartTaste;

/// După atâtea zile un semnal contează pe jumătate.
pub const HALF_LIFE: f32 = 30.;
/// Cât cântărește un gen sau un deceniu ales la configurare.
const PICKED: f32 = 2.;

#[derive(Default)]
pub struct Profile {
    pub likes: HashMap<String, f32>,
}

impl Profile {
    pub fn like(&self, key: &str) -> f32 {
        self.likes.get(key).copied().unwrap_or(0.)
    }

    pub fn is_empty(&self) -> bool {
        self.likes.values().all(|like| *like <= 0.)
    }
}

pub fn profile(touched: &[Touched], start: &StartTaste, now: u64) -> Profile {
    let mut profile = Profile::default();
    for one in touched {
        let weight = note_weight(&one.note, now) * fade(now, one.note.last);
        let Some(film) = &one.film else { continue };
        for key in film.keys() {
            *profile.likes.entry(key.clone()).or_default() += weight * share_of(&key);
        }
    }
    for genre in &start.genres {
        *profile.likes.entry(format!("g:{}", genre.to_lowercase())).or_default() += PICKED;
    }
    for era in &start.eras {
        *profile.likes.entry(format!("y:{era}")).or_default() += PICKED;
    }
    profile
}

pub fn fade(now: u64, then: u64) -> f32 {
    let days = now.saturating_sub(then) as f32 / 86_400.;
    0.5_f32.powf(days / HALF_LIFE)
}

/// Regizorul și genul spun mult; un actor dintr-o distribuție lungă mai puțin.
fn share_of(key: &str) -> f32 {
    match key.split_once(':').map(|(kind, _)| kind) {
        Some("g") | Some("d") => 1.,
        Some("w") => 0.7,
        Some("c") => 0.6,
        Some("y") => 0.5,
        _ => 0.,
    }
}

/// Cât se potrivește un titlu cu profilul: suma trăsăturilor, împărțită la
/// rădăcina numărului lor, ca un film cu mulți actori să nu câștige doar prin asta.
pub fn taste_match(film: &Film, profile: &Profile) -> f32 {
    let keys = film.keys();
    if keys.is_empty() {
        return 0.;
    }
    let sum: f32 = keys.iter().map(|key| profile.like(key)).sum();
    sum / (keys.len() as f32).sqrt()
}
