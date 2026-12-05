//! Clientul HTTP și runtime-ul tokio, create o singură dată pe aplicație.
//! Kotlin cheamă funcțiile noastre pe un fir de fundal și așteaptă răspunsul,
//! deci un runtime ascuns aici e mai simplu decât funcții `async` în Kotlin.

use std::sync::OnceLock;
use std::time::Duration;

use tokio::runtime::Runtime;

static RUNTIME: OnceLock<Runtime> = OnceLock::new();
static HTTP: OnceLock<reqwest::Client> = OnceLock::new();

pub fn runtime() -> &'static Runtime {
    RUNTIME.get_or_init(|| Runtime::new().expect("runtime tokio"))
}

/// Pe date mobile o cerere poate rămâne agățată; după 20 de secunde renunțăm,
/// ca ecranul să arate ce a venit în loc să aștepte la nesfârșit.
pub fn http() -> &'static reqwest::Client {
    HTTP.get_or_init(|| builder().build().unwrap_or_default())
}

/// Un client pe drumul torentelor (prin proxy, dacă e ales), ca adresa IP din
/// Setări să fie cea pe care o văd ceilalți din torrent. Nou la fiecare cerere:
/// proxy-ul se poate schimba oricând din Setări.
pub fn http_like_torrents() -> anyhow::Result<reqwest::Client> {
    let routed = noctura_torrent::route_http(builder(), &crate::proxy::network())?;
    Ok(routed.build()?)
}

fn builder() -> reqwest::ClientBuilder {
    let mut builder = reqwest::Client::builder().timeout(Duration::from_secs(20));
    if cfg!(target_os = "android") {
        builder = builder.tls_certs_only(crate::certs::system_roots());
    }
    builder
}
