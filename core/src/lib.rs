//! Miezul Rust al aplicației Noctura pentru Android. Kotlin desenează ecranele,
//! iar tot ce ține de add-on-uri, bibliotecă și torrent vine din crate-urile
//! aplicației de desktop, ca cele două să se poarte la fel.
//!
//! UniFFI face din funcțiile marcate `#[uniffi::export]` funcții Kotlin obișnuite.

mod certs;
mod home;
mod net;

pub use home::{Card, Row, home_rows};

// Codul de legătură cerut de UniFFI; singurul macro din crate.
uniffi::setup_scaffolding!();
