//! Pornirea filmului: motorul de torrent de pe desktop (`noctura-torrent`) cu
//! serverul lui HTTP local, din care libmpv citește filmul în timp ce vine.
//! Ca pe desktop, primele surse fac o cursă scurtă și câștigă cea care aduce
//! prima începutul filmului, ca „Redă” să nu rămână agățat de un torrent mort.
//! Cu proxy în Setări, motorul pleacă prin el (vezi `proxy.rs`).

use std::sync::{Mutex, MutexGuard};

use noctura_torrent::{Engine, Network, NoSpace, Pick, Route};

use crate::net::runtime;
use crate::sources::Source;

/// Câte surse intră în cursă; mai multe ar împărți banda telefonului degeaba.
const RACERS: usize = 3;

static ENGINE: Mutex<Option<Running>> = Mutex::new(None);

/// Motorul pornit și rețeaua lui: alt proxy sau LSD în Setări cere alt motor.
pub struct Running {
    pub network: Network,
    pub engine: Engine,
}

/// Ce primește playerul: adresa filmului sau codul mesajului pentru om, pe
/// care Kotlin îl traduce în limba telefonului (`CoreText.kt`).
#[derive(uniffi::Record)]
pub struct Started {
    pub url: Option<String>,
    /// Pentru progres, `playing_stats` și `stop_playing`; la o sursă HTTP directă
    /// doar dacă are și torrent (Internet Archive), altfel gol.
    pub info_hash: Option<String>,
    pub file_index: u32,
    pub error: Option<String>,
}

#[uniffi::export]
pub fn start_playing(sources: Vec<Source>, season: Option<u32>, episode: Option<u32>) -> Started {
    let Some(first) = sources.first() else {
        return failed("no_sources_found");
    };
    if !first.torrent {
        let file_index = first.file_idx.unwrap_or(0);
        return Started { url: Some(first.link.clone()), info_hash: first.info_hash.clone(), file_index, error: None };
    }
    // Printr-un proxy căzut torrentul n-ar pleca deloc; omul află de ce.
    let network = crate::proxy::network();
    if let Route::Socks5(url) = &network.route {
        if !crate::proxy::proxy_answers(url.clone()) {
            return failed("proxy_down");
        }
    }
    let mut racers = Vec::new();
    for source in sources.iter().filter(|source| source.torrent).take(RACERS) {
        racers.push((source.link.clone(), pick(source, season, episode)));
    }
    // Lacătul ține doar cât pornește cursa, ca cifrele din player să nu aștepte după ea.
    let race = {
        let mut running = running();
        make_ready(&mut running, &network);
        match running.as_ref() {
            Some(running) => running.engine.race(racers),
            None => return failed("engine_failed"),
        }
    };
    match runtime().block_on(race) {
        Ok(Ok(won)) => Started {
            url: Some(won.opened.url),
            info_hash: Some(won.opened.info_hash),
            file_index: won.opened.file_index as u32,
            error: None,
        },
        Ok(Err(error)) if error.downcast_ref::<NoSpace>().is_some() => {
            failed("no_space")
        }
        Ok(Err(error)) => {
            eprintln!("noctura: cursa n-a avut câștigător: {error:#}");
            failed("nothing_started")
        }
        Err(_) => failed("start_stopped"),
    }
}

/// Motorul, dacă a pornit; `None` înăuntru până la primul film.
pub fn running() -> MutexGuard<'static, Option<Running>> {
    ENGINE.lock().unwrap_or_else(|poisoned| poisoned.into_inner())
}

/// La ieșirea din player: torrentul trece pe pauză, cu ce s-a descărcat păstrat.
#[uniffi::export]
pub fn stop_playing(info_hash: String) {
    if let Some(running) = running().as_ref() {
        running.engine.release(&info_hash);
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

/// Pornit abia la primul film, ca aplicația să nu deschidă conexiuni degeaba, și
/// din nou când rețeaua din Setări s-a schimbat, ca torentele să nu plece pe cea veche.
fn make_ready(running: &mut Option<Running>, network: &Network) {
    if let Some(old) = running.take() {
        if old.network == *network {
            *running = Some(old);
            return;
        }
        old.engine.stop();
    }
    let folder = crate::folders::cache().join("films");
    match Engine::start(folder, network) {
        Ok(engine) => {
            // Regula din Setări, nu valorile de calculator ale motorului, și
            // curățenia rămasă de data trecută.
            engine.set_policy(crate::cache_policy::policy(&crate::prefs::get_prefs()));
            engine.clean();
            *running = Some(Running { network: network.clone(), engine });
        }
        Err(error) => eprintln!("noctura: motorul n-a pornit: {error:#}"),
    }
}

fn failed(message: &str) -> Started {
    Started { url: None, info_hash: None, file_index: 0, error: Some(message.to_string()) }
}
