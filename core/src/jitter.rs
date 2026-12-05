//! Un număr între 0 și 1 pentru fiecare titlu sau rând, același în timpul unei
//! încărcări a ecranului Acasă și altul la următoarea (`seed`), ca pe desktop
//! (`jitter.rs`). Amestecat peste scoruri, Acasă se schimbă la fiecare pornire
//! fără să-și piardă ordinea mare: ce se potrivește mult rămâne sus.

use std::collections::hash_map::DefaultHasher;
use std::hash::{Hash, Hasher};
use std::time::{SystemTime, UNIX_EPOCH};

pub fn jitter(seed: u64, text: &str) -> f32 {
    // `DefaultHasher::new()` dă același rezultat pentru aceleași date.
    let mut hasher = DefaultHasher::new();
    seed.hash(&mut hasher);
    text.hash(&mut hasher);
    (hasher.finish() % 10_000) as f32 / 10_000.
}

/// Ora încărcării ajunge: nu trebuie să fie greu de ghicit, doar diferit.
pub fn new_seed() -> u64 {
    let since = SystemTime::now().duration_since(UNIX_EPOCH).unwrap_or_default();
    since.as_secs() / 7 + since.subsec_millis() as u64
}
