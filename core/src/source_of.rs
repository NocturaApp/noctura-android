//! O variantă aleasă de `noctura_core::pick`, în forma pe care o arată „Altă
//! sursă” (`Source`): calitatea, seederii, mărimea, steagurile și ce o pune la
//! coadă (filmare din sală, doar dublaj străin, Dolby Vision fără HDR).

use noctura_addons::Play;
use noctura_core::pick_audio::foreign_only;
use noctura_core::pick_filter::is_cam;
use noctura_core::pick_group::{Candidate, key};
use noctura_core::pick_hdr::dolby_vision_only;
use noctura_core::pick_text::{quality, seeders};

use crate::source_lang::flags;
use crate::source_rank::app_lang;
use crate::source_text::size;
use crate::sources::Source;

/// Ce arată „Altă sursă” despre o variantă; textele tuturor add-on-urilor care
/// au dat-o spun împreună calitatea, seederii și limba.
pub fn source(candidate: &Candidate) -> Option<Source> {
    let version = &candidate.version;
    let labels = &candidate.labels;
    let (link, torrent, file_idx, filename) = match version.play.clone() {
        Play::Torrent { magnet, file_idx, filename } => (magnet, true, file_idx, filename),
        Play::Url(url) => (url, false, None, None),
        Play::External(_) => return None,
    };
    let all = labels.join(" ");
    Some(Source {
        addon: candidate.addons.join(", "),
        quality: labels.iter().find_map(|label| quality(label)).unwrap_or(0),
        seeders: labels.iter().filter_map(|label| seeders(label)).max(),
        size: labels.iter().find_map(|label| size(label)),
        cam: labels.iter().any(|label| is_cam(label)),
        flags: flags(&all),
        foreign: foreign_only(labels, app_lang()),
        dv_only: dolby_vision_only(labels),
        key: key(&version.play),
        chosen: false,
        label: version.label.clone(),
        link,
        torrent,
        file_idx: file_idx.map(|index| index as u32),
        filename,
        info_hash: None,
    })
}
