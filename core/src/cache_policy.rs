//! Ce rămâne pe telefon după un film, din Setări → Stocare, ca pe desktop
//! (`noctura_cache.rs` acolo): motorul de torrent face singur curățenia, după
//! regula primită aici, la ieșirea din player și la pornire. Fără regula asta
//! motorul ar folosi valorile lui de calculator: 20 GB și o oră de seed.

use std::time::Duration;

use noctura_torrent::{CacheMode, GB, Policy};

use crate::prefs::Prefs;

/// Cât trimite altora un film terminat, ca pe desktop.
const SEED_TIME: Duration = Duration::from_secs(60 * 60);

pub fn policy(prefs: &Prefs) -> Policy {
    let cache = match prefs.cache {
        0 => CacheMode::AfterWatch,
        2 => CacheMode::KeepAll,
        _ => CacheMode::Limit(prefs.cache_limit.max(1) as u64 * GB),
    };
    let seed_for = match prefs.seed {
        true => Some(SEED_TIME),
        false => None,
    };
    // Lista „Păstrează” a desktopului ține titluri din Internet Archive; pe
    // telefon nu există încă, deci nimic nu e ferit de curățenie.
    Policy { cache, keep: Vec::new(), seed_for }
}

/// Dă regula motorului pornit și face curățenia; fără motor nu e nimic de făcut,
/// iar `playback.rs` o dă la pornirea lui.
pub fn apply(prefs: &Prefs) {
    if let Some(running) = crate::playback::running().as_ref() {
        running.engine.set_policy(policy(prefs));
        running.engine.clean();
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn phone_defaults() {
        let policy = policy(&Prefs::default());
        assert_eq!(policy.cache, CacheMode::Limit(10 * GB));
        assert!(policy.seed_for.is_none());
        let after = policy_of(0);
        assert_eq!(after.cache, CacheMode::AfterWatch);
    }

    fn policy_of(cache: u32) -> Policy {
        policy(&Prefs { cache, ..Prefs::default() })
    }
}
