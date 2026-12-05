//! Cifrele de pe ecranul de pornire și din player: câți peers dau filmul, cât
//! de repede vine și cât s-a descărcat, ca omul să vadă că se întâmplă ceva.

use crate::playback::running;

#[derive(uniffi::Record)]
pub struct Progress {
    pub peers: u32,
    pub mib_per_s: f64,
    /// Cât s-a descărcat din film, între 0 și 1.
    pub done: f64,
}

#[uniffi::export]
pub fn playing_stats(info_hash: String, file_index: u32) -> Option<Progress> {
    let running = running();
    let stats = running.as_ref()?.engine.stats(&info_hash, file_index as usize)?;
    Some(Progress { peers: stats.peers, mib_per_s: stats.download_mib, done: stats.done })
}
