//! Ordinea surselor pentru „Redă”, mai simplă decât pe desktop: întâi sursa
//! aleasă de om, apoi filmările din sală, dublajele străine și Dolby Vision fără
//! HDR la coadă, apoi calitatea potrivită unui telefon, apoi seederii. Pe un
//! ecran mic 1080p arată la fel ca 4K și vine de câteva ori mai repede.

use std::cmp::Reverse;

use crate::sources::Source;

/// Cât de bine se potrivește calitatea cu cea aleasă în Setări (`wanted`, 0 =
/// „Automată”, adică 1080p); mai mult e mai bine. Peste cea aleasă vine mai
/// greu și nu se vede mai bine, deci stă după treptele de sub ea.
fn quality_points(height: u32, wanted: u32) -> u32 {
    let wanted = if wanted == 0 { 1080 } else { wanted };
    if height == wanted {
        return 5;
    }
    match height {
        0 => 1,
        h if h < wanted && h >= 720 => 4,
        h if h > wanted => 3,
        // Sub 720p.
        _ => 2,
    }
}

pub fn rank(sources: &mut [Source]) {
    let wanted = crate::prefs::get_prefs().quality;
    sources.sort_by_key(|source| {
        (
            !source.chosen,
            source.cam,
            source.foreign,
            source.dv_only,
            Reverse(quality_points(source.quality, wanted)),
            Reverse(source.seeders.unwrap_or(0)),
        )
    });
}
