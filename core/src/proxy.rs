//! Proxy-ul SOCKS5 al torentelor, ca „Prin proxy SOCKS5” de pe desktop. Omul îl
//! scrie în Setări → Confidențialitate (de exemplu cel de la PIA, fără aplicația
//! lor de VPN), iar motorul trimite prin el peers, trackerele și sursele web.
//! Înainte de film verificăm că răspunde: printr-un proxy căzut filmul doar ar
//! aștepta, fără să spună de ce.

use std::time::Duration;

use noctura_torrent::{Network, Route};
use tokio::net::TcpStream;
use url::Url;

/// Un proxy care nu răspunde în atât e considerat oprit, ca pe desktop.
const TIMEOUT: Duration = Duration::from_secs(3);

/// Adresa are forma `socks5://[nume:parolă@]gazdă:port`?
#[uniffi::export]
pub fn proxy_valid(url: String) -> bool {
    host_port(&url).is_some()
}

/// Proxy-ul primește o conexiune TCP? Ca `proxy_up` din `health.rs` pe desktop.
#[uniffi::export]
pub fn proxy_answers(url: String) -> bool {
    let Some((host, port)) = host_port(&url) else {
        return false;
    };
    // Ceasul lui tokio merge doar înăuntrul runtime-ului, deci totul stă în `async`.
    let connect = async { tokio::time::timeout(TIMEOUT, TcpStream::connect((host, port))).await };
    matches!(crate::net::runtime().block_on(connect), Ok(Ok(_)))
}

/// Drumul torentelor după Setări: prin proxy dacă e scris unul, altfel direct.
pub fn network() -> Network {
    let prefs = crate::prefs::get_prefs();
    let proxy = prefs.proxy.trim().to_string();
    let mut network = Network::direct();
    network.lsd = prefs.lsd;
    if !proxy.is_empty() {
        network.route = Route::Socks5(proxy);
    }
    network
}

/// Doar schemele pe care librqbit le acceptă; portul trebuie scris, nu ghicit.
fn host_port(url: &str) -> Option<(String, u16)> {
    let url = Url::parse(url.trim()).ok()?;
    if url.scheme() != "socks5" && url.scheme() != "socks5h" {
        return None;
    }
    Some((url.host_str()?.to_string(), url.port()?))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn reads_the_pia_form() {
        let pia = "socks5://x1234567:secret@proxy-nl.privateinternetaccess.com:1080";
        let expected = ("proxy-nl.privateinternetaccess.com".to_string(), 1080);
        assert_eq!(host_port(pia), Some(expected));
        assert!(proxy_valid("socks5h://127.0.0.1:1080".to_string()));
    }

    #[test]
    fn refuses_what_librqbit_would_refuse() {
        assert!(!proxy_valid("proxy-nl.privateinternetaccess.com:1080".to_string()));
        assert!(!proxy_valid("http://127.0.0.1:1080".to_string()));
        assert!(!proxy_valid("socks5://127.0.0.1".to_string()));
        assert!(!proxy_valid(String::new()));
    }

    #[test]
    fn answers_only_when_something_listens() {
        let listener = std::net::TcpListener::bind("127.0.0.1:0").unwrap();
        let port = listener.local_addr().unwrap().port();
        assert!(proxy_answers(format!("socks5://127.0.0.1:{port}")));
        drop(listener);
        assert!(!proxy_answers(format!("socks5://127.0.0.1:{port}")));
    }
}
