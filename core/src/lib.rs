//! Miezul Rust al aplicației Noctura pentru Android. Kotlin desenează ecranele,
//! iar tot ce ține de add-on-uri, bibliotecă și torrent vine din crate-urile
//! aplicației de desktop, ca cele două să se poarte la fel.
//!
//! UniFFI face din funcțiile marcate `#[uniffi::export]` funcții Kotlin obișnuite.

mod addons_popular;
mod addons_store;
mod cards;
mod certs;
mod cinemeta;
mod details;
mod folders;
mod history;
mod home;
mod my_list;
mod net;
mod playback;
mod playback_stats;
mod profiles;
mod profiles_merge;
mod progress;
mod resume;
mod rows;
mod search;
mod server_link;
mod source_rank;
mod source_text;
mod sources;
mod store;
mod sync_round;

pub use cards::{Card, Row};
pub use details::{Details, Episode, title_details};
pub use home::home_rows;
pub use search::search;
pub use sources::Source;

// Codul de legătură cerut de UniFFI; singurul macro din crate.
uniffi::setup_scaffolding!();
