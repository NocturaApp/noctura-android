//! Pornirea filmului: motorul de torrent de pe desktop (`noctura-torrent`) cu
//! serverul lui HTTP local, din care libmpv citește filmul în timp ce vine.
//! Ca pe desktop, primele surse fac o cursă scurtă și câștigă cea care aduce
//! prima începutul filmului, ca „Redă” să nu rămână agățat de un torrent mort.

use std::sync::OnceLock;

use noctura_torrent::{Engine, Network, NoSpace, Pick};

use crate::net::runtime;
use crate::sources::Source;

/// Câte surse intră în cursă; mai multe ar împărți banda telefonului degeaba.
const RACERS: usize = 3;

static ENGINE: OnceLock<Engine> = OnceLock::new();

/// Ce primește playerul: adresa filmului sau mesajul pentru om.
#[derive(uniffi::Record)]
pub struct Started {
    pub url: Option<String>,
    /// Pentru `playing_stats` și `stop_playing`; gol la o sursă HTTP directă.
    pub info_hash: Option<String>,
    pub file_index: u32,
    pub error: Option<String>,
}

#[uniffi::export]
pub fn start_playing(sources: Vec<Source>, season: Option<u32>, episode: Option<u32>) -> Started {
    let Some(first) = sources.first() else {
        return failed("Nu am găsit nicio sursă pentru acest titlu.");
    };
    if !first.torrent {
        return Started { url: Some(first.link.clone()), info_hash: None, file_index: 0, error: None };
    }
    let Some(engine) = engine() else {
        return failed("Motorul de torrent nu a pornit.");
    };
    let mut racers = Vec::new();
    for source in sources.iter().filter(|source| source.torrent).take(RACERS) {
        racers.push((source.link.clone(), pick(source, season, episode)));
    }
    match runtime().block_on(engine.race(racers)) {
        Ok(Ok(won)) => Started {
            url: Some(won.opened.url),
            info_hash: Some(won.opened.info_hash),
            file_index: won.opened.file_index as u32,
            error: None,
        },
        Ok(Err(error)) if error.downcast_ref::<NoSpace>().is_some() => {
            failed("Nu mai e loc pe telefon pentru acest film.")
        }
        Ok(Err(error)) => {
            eprintln!("noctura: cursa n-a avut câștigător: {error:#}");
            failed("Nicio sursă nu a pornit. Încearcă din nou sau alege altă sursă.")
        }
        Err(_) => failed("Pornirea filmului a fost oprită."),
    }
}

pub fn engine_if_started() -> Option<&'static Engine> {
    ENGINE.get()
}

/// La ieșirea din player: torrentul trece pe pauză, cu ce s-a descărcat păstrat.
#[uniffi::export]
pub fn stop_playing(info_hash: String) {
    if let Some(engine) = ENGINE.get() {
        engine.release(&info_hash);
    }
}

fn pick(source: &Source, season: Option<u32>, episode: Option<u32>) -> Pick {
    if let Some(index) = source.file_idx {
        return Pick::Index(index as usize);
    }
    match (season, episode) {
        (Some(season), Some(episode)) => Pick::Episode { season, episode },
        _ => Pick::Largest(None),
    }
}

/// Pornit abia la primul film, ca aplicația să nu deschidă conexiuni degeaba.
fn engine() -> Option<&'static Engine> {
    if ENGINE.get().is_none() {
        let folder = crate::folders::cache().join("films");
        match Engine::start(folder, &Network::direct()) {
            Ok(engine) => {
                let _ = ENGINE.set(engine);
            }
            Err(error) => eprintln!("noctura: motorul n-a pornit: {error:#}"),
        }
    }
    ENGINE.get()
}

fn failed(message: &str) -> Started {
    Started { url: None, info_hash: None, file_index: 0, error: Some(message.to_string()) }
}
