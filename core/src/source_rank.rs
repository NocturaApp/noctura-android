//! Ordinea surselor pentru „Redă”, mai simplă decât pe desktop: filmările din
//! sală la coadă, apoi calitatea potrivită unui telefon, apoi seederii. Pe un
//! ecran mic 1080p arată la fel ca 4K și vine de câteva ori mai repede.

use std::cmp::Reverse;

use crate::sources::Source;

/// Cât de bine se potrivește calitatea pe telefon; mai mult e mai bine.
fn quality_points(height: u32) -> u32 {
    match height {
        1080 => 4,
        720 => 3,
        2160.. => 2,
        // Necunoscută sau mai mică de 720p.
        _ => 1,
    }
}

pub fn rank(sources: &mut [Source]) {
    sources.sort_by_key(|source| {
        (
            source.cam,
            Reverse(quality_points(source.quality)),
            Reverse(source.seeders.unwrap_or(0)),
        )
    });
}
