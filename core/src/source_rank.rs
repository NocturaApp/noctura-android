//! Ordinea surselor pentru „Redă”, aceeași ca pe desktop: `noctura_core::pick`
//! unește același torrent dat de mai multe add-on-uri, scoate filmările din sală,
//! fișierele stricate și mărimile absurde, apoi dă fiecărei variante un scor
//! (calitatea dorită, seederii, felul copiei după scopul ales, limba, Dolby
//! Vision). Ce a scos stă la coadă, ca omul să le vadă totuși în „Altă sursă”.

use noctura_core::goal::Goal;
use noctura_core::lang::{Lang, from_code};
use noctura_core::pick::{Wanted, rank};
use noctura_core::pick_group::{Candidate, group, key};
use noctura_core::version::Version;

/// Pe telefon „Automată” e 1080p: pe un ecran mic arată ca 4K și vine mai repede.
const AUTO_QUALITY: u32 = 1080;

/// Întâi variantele bune, cea mai bună prima, apoi restul, în ordinea add-on-urilor.
pub fn ordered(versions: &[Version]) -> Vec<Candidate> {
    let mut list = rank(versions, &wanted());
    let mut seen: Vec<String> = Vec::new();
    for candidate in &list {
        seen.push(key(&candidate.version.play));
    }
    for candidate in group(versions) {
        let found = key(&candidate.version.play);
        if !seen.contains(&found) {
            seen.push(found);
            list.push(candidate);
        }
    }
    list
}

fn wanted() -> Wanted {
    let prefs = crate::prefs::get_prefs();
    let quality = match prefs.quality {
        0 => AUTO_QUALITY,
        chosen => chosen,
    };
    let goal = match prefs.goal {
        1 => Goal::Picture,
        _ => Goal::Streaming,
    };
    Wanted { quality, goal, lang: app_lang(), ..Wanted::default() }
}

/// Limba aplicației ca `Lang`; una necunoscută e engleza, ca pe desktop.
pub fn app_lang() -> Lang {
    from_code(&crate::source_lang::app_language()).unwrap_or_default()
}
