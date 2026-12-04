//! Miezul Rust al aplicației Noctura pentru Android. Kotlin desenează ecranele,
//! iar tot ce ține de add-on-uri, bibliotecă și torrent vine din crate-urile
//! aplicației de desktop, ca cele două să se poarte la fel.
//!
//! UniFFI face din funcțiile marcate `#[uniffi::export]` funcții Kotlin obișnuite.

mod cards;
mod certs;
mod cinemeta;
mod details;
mod home;
mod net;
mod rows;
mod search;

pub use cards::{Card, Row};
pub use details::{Details, Episode, title_details};
pub use home::home_rows;
pub use search::search;

// Codul de legătură cerut de UniFFI; singurul macro din crate.
uniffi::setup_scaffolding!();
