//! Torentele pornite de când e deschisă aplicația, pentru Setări → Stocare, ca
//! meniul de descărcări de pe desktop (`menu_downloads.rs` acolo): numele, cât
//! s-a descărcat, vitezele și ce face fiecare. Un seed se poate opri de aici.

use noctura_torrent::Doing;

#[derive(uniffi::Record)]
pub struct DownloadRow {
    pub info_hash: String,
    pub name: String,
    /// Între 0 și 1.
    pub done: f64,
    /// În MiB pe secundă.
    pub down: f64,
    pub up: f64,
    /// „playing”, „seeding”, „paused” sau „busy”; Kotlin îl traduce.
    pub doing: String,
}

#[uniffi::export]
pub fn downloads() -> Vec<DownloadRow> {
    let running = crate::playback::running();
    let Some(running) = running.as_ref() else { return Vec::new() };
    let mut rows = Vec::new();
    for one in running.engine.downloads() {
        let doing = match one.doing {
            Doing::Playing => "playing",
            Doing::Seeding => "seeding",
            Doing::Paused => "paused",
            Doing::Busy => "busy",
        };
        rows.push(DownloadRow {
            info_hash: one.info_hash,
            name: one.name,
            done: one.done,
            down: one.download_mib,
            up: one.upload_mib,
            doing: doing.to_string(),
        });
    }
    rows
}

/// Oprește un torrent care nu e în player: îl pune pe pauză și face curățenia.
#[uniffi::export]
pub fn stop_download(info_hash: String) {
    if let Some(running) = crate::playback::running().as_ref() {
        running.engine.stop_download(&info_hash);
    }
}
