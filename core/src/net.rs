//! Clientul HTTP și runtime-ul tokio, create o singură dată pe aplicație.
//! Kotlin cheamă funcțiile noastre pe un fir de fundal și așteaptă răspunsul,
//! deci un runtime ascuns aici e mai simplu decât funcții `async` în Kotlin.

use std::sync::{Mutex, OnceLock};
use std::time::Duration;

use tokio::runtime::Runtime;

static RUNTIME: OnceLock<Runtime> = OnceLock::new();
static DIRECT: OnceLock<reqwest::Client> = OnceLock::new();
/// Clientul prin proxy și adresa proxy-ului pentru care a fost făcut.
static ROUTED: Mutex<Option<(String, reqwest::Client)>> = Mutex::new(None);

pub fn runtime() -> &'static Runtime {
    RUNTIME.get_or_init(|| Runtime::new().expect("runtime tokio"))
}

/// Clientul pentru cataloage, surse și subtitrări: direct sau, dacă omul a ales
/// asta în Setări, prin proxy, ca pe desktop, unde orice cerere merge pe drumul
/// ales. Un `Client` copiat e ieftin: împarte aceleași conexiuni.
pub fn http() -> reqwest::Client {
    let prefs = crate::prefs::get_prefs();
    let proxy = prefs.proxy.trim();
    if !prefs.catalogs_proxy || proxy.is_empty() {
        return direct().clone();
    }
    let mut routed = ROUTED.lock().unwrap_or_else(|poisoned| poisoned.into_inner());
    if let Some((made_for, client)) = routed.as_ref() {
        if made_for == proxy {
            return client.clone();
        }
    }
    match http_like_torrents() {
        Ok(client) => {
            *routed = Some((proxy.to_string(), client.clone()));
            client
        }
        Err(error) => {
            eprintln!("noctura: clientul prin proxy n-a pornit, merg direct: {error:#}");
            direct().clone()
        }
    }
}

/// Mereu direct: Noctura Server stă în rețeaua de acasă, unde proxy-ul n-ajunge.
/// Pe date mobile o cerere poate rămâne agățată; după 20 de secunde renunțăm,
/// ca ecranul să arate ce a venit în loc să aștepte la nesfârșit.
pub fn direct() -> &'static reqwest::Client {
    DIRECT.get_or_init(|| builder().build().unwrap_or_default())
}

/// Un client pe drumul torentelor (prin proxy, dacă e ales), ca adresa IP din
/// Setări să fie cea pe care o văd ceilalți din torrent. Nou la fiecare cerere:
/// proxy-ul se poate schimba oricând din Setări.
pub fn http_like_torrents() -> anyhow::Result<reqwest::Client> {
    let routed = noctura_torrent::route_http(builder(), &crate::proxy::network())?;
    Ok(routed.build()?)
}

/// Ca `http()`, dar ca builder, pentru clienții făcuți de alte crate-uri
/// (căutarea din `noctura-indexers`).
pub fn http_builder() -> anyhow::Result<reqwest::ClientBuilder> {
    let prefs = crate::prefs::get_prefs();
    if !prefs.catalogs_proxy || prefs.proxy.trim().is_empty() {
        return Ok(builder());
    }
    noctura_torrent::route_http(builder(), &crate::proxy::network())
}

fn builder() -> reqwest::ClientBuilder {
    let mut builder = reqwest::Client::builder().timeout(Duration::from_secs(20));
    if cfg!(target_os = "android") {
        builder = builder.tls_certs_only(crate::certs::system_roots());
    }
    builder
}
