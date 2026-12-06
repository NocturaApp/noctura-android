//! Rândurile pe perioade, ca pe desktop (`era_rows.rs`): „Filme din anii '90”,
//! „Clasice” (tot ce e dinainte de 1970). Deceniul preferat iese mai des, dar la
//! fiecare încărcare se alege și altul, ca omul să dea și peste alte vremuri.
//! Cinemeta are un catalog pe ani, așa că cerem câțiva ani din fiecare deceniu ales.

use noctura_core::jitter::jitter;
use noctura_core::profile::Profile;

/// „Clasice” e tot ce e dinainte de anul acesta, adunat sub deceniul 1960.
const CLASSIC_BEFORE: u32 = 1970;
const DECADES: [u32; 7] = [1960, 1970, 1980, 1990, 2000, 2010, 2020];
const ROWS: usize = 2;
const YEARS_EACH: usize = 3;

/// Anii de cerut, pentru deceniile alese la încărcarea asta.
pub fn era_years(profile: &Profile, seed: u64) -> Vec<u32> {
    let mut decades: Vec<(f32, u32)> = Vec::new();
    for decade in DECADES {
        decades.push((era_like(profile, decade) + 2. * jitter(seed, &decade.to_string()), decade));
    }
    decades.sort_by(|a, b| b.0.total_cmp(&a.0));
    let mut years = Vec::new();
    for (_, decade) in decades.into_iter().take(ROWS) {
        years.extend(years_of(decade, seed));
    }
    years
}

/// Cât îi place deceniul, între 0 și 3 (și pentru greutatea rândului).
pub fn era_like(profile: &Profile, decade: u32) -> f32 {
    profile.like(&format!("y:{decade}")).clamp(0., 3.)
}

/// Câțiva ani diferiți din deceniu; „Clasicele” se iau din 1940–1969.
fn years_of(decade: u32, seed: u64) -> Vec<u32> {
    let (first, span) = if decade < CLASSIC_BEFORE { (1940, 30) } else { (decade, 10) };
    let mut years: Vec<u32> = (first..first + span).filter(|year| *year <= this_year()).collect();
    years.sort_by(|a, b| jitter(seed, &a.to_string()).total_cmp(&jitter(seed, &b.to_string())));
    years.truncate(YEARS_EACH);
    years
}

fn this_year() -> u32 {
    let secs = crate::taste_events::now_s();
    (1970 + secs / 31_556_952) as u32
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn two_decades_three_years_each() {
        let years = era_years(&Profile::default(), 42);
        assert_eq!(years.len(), 6);
        assert!(years.iter().all(|year| *year >= 1940));
    }
}
