//! Miezul Rust al aplicației Noctura pentru Android. Kotlin desenează ecranele,
//! iar tot ce ține de add-on-uri, bibliotecă și torrent vine din crate-urile
//! aplicației de desktop, ca cele două să se poarte la fel.
//!
//! UniFFI face din funcțiile marcate `#[uniffi::export]` funcții Kotlin obișnuite.

mod addons_adult;
mod archive;
mod archive_files;
mod archive_home;
mod archive_meta;
mod archive_search;
mod archive_text;
mod archive_title;
mod addons_info;
mod addons_off;
mod addons_order;
mod addons_popular;
mod addons_store;
mod browse;
mod browse_addons;
mod cache_policy;
mod cards;
mod catalog_films;
mod chapters;
mod certs;
mod cinemeta;
mod details;
mod downloads;
mod episodes_seen;
mod film;
mod folders;
mod history;
mod home;
mod home_addons;
mod home_because;
mod home_catalogs;
mod home_eras;
mod home_order;
mod home_people;
mod home_taste;
mod jitter;
mod kids;
mod kids_search;
mod my_list;
mod net;
mod note_weight;
mod playback;
mod playback_stats;
mod prefs;
mod profiles;
mod profiles_edit;
mod profiles_merge;
mod profiles_move;
mod progress;
mod proxy;
mod resume;
mod rows;
mod search;
mod search_recent;
mod similar;
mod server_link;
mod source_chosen;
mod source_goal;
mod source_hdr;
mod source_lang;
mod source_rank;
mod source_text;
mod sources;
mod storage;
mod taste_events;
mod taste_note;
mod taste_profile;
mod taste_start;
mod opensubtitles;
mod subs_pro;
mod subsro;
mod subtitles;
mod store;
mod sync_round;
mod thumbs;
mod tmdb;
mod tmdb_cache;

pub use cards::{Card, Row};
pub use details::{Details, Episode, title_details};
pub use home::home_rows;
pub use search::search;
pub use sources::Source;

// Codul de legătură cerut de UniFFI; singurul macro din crate.
uniffi::setup_scaffolding!();
