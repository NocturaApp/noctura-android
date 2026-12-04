//! Legarea telefonului de Noctura Server cu un cod de pe calculator, ca pe
//! desktop: omul scrie adresa serverului și codul, serverul dă o cheie pe care
//! o trimitem la fiecare sincronizare. Serverul răspunde doar în rețeaua de
//! acasă (sau prin Tailscale), pe portul 8787.

use serde::Deserialize;
use serde_json::json;

use crate::net::{http, runtime};
use crate::store::with_store;

const PORT: u16 = 8787;

#[derive(Deserialize)]
struct Paired {
    token: String,
}

/// `None` când a mers; altfel mesajul pentru om.
#[uniffi::export]
pub fn link_server(address: String, code: String, device: String) -> Option<String> {
    let address = full_address(&address);
    let body = json!({ "code": code, "name": device });
    // Cererea se face în runtime: reqwest pornește ceasul pentru timeout chiar la `send()`.
    let sent = runtime().block_on(async { http().post(format!("{address}/api/pair")).json(&body).send().await });
    let response = match sent {
        Ok(response) => response,
        Err(_) => return Some("Serverul nu răspunde. Verifică adresa și că telefonul e în rețeaua de acasă.".to_string()),
    };
    if response.status().as_u16() == 403 {
        return Some("Codul nu e bun sau a expirat. Cere unul nou din Noctura de pe calculator.".to_string());
    }
    let Ok(paired) = runtime().block_on(response.json::<Paired>()) else {
        return Some("Adresa nu pare să fie un server Noctura.".to_string());
    };
    with_store(|store| {
        store.address = Some(address);
        store.token = Some(paired.token);
        store.since = 0;
    });
    // Prima sincronizare (de la zero) potrivește și profilurile după nume.
    crate::sync_round::sync_now()
}

/// Adresa serverului dacă telefonul e legat.
#[uniffi::export]
pub fn linked_server() -> Option<String> {
    with_store(|store| if store.token.is_some() { store.address.clone() } else { None })
}

/// Profilurile și progresul rămân pe telefon; doar nu se mai sincronizează.
#[uniffi::export]
pub fn unlink_server() {
    with_store(|store| store.token = None);
}

/// „192.168.1.5” devine „http://192.168.1.5:8787”, ca pe desktop.
fn full_address(typed: &str) -> String {
    let mut address = typed.trim().trim_end_matches('/').to_string();
    if !address.starts_with("http://") && !address.starts_with("https://") {
        address = format!("http://{address}");
    }
    let host = address.split("://").nth(1).unwrap_or("");
    if !host.contains(':') {
        address = format!("{address}:{PORT}");
    }
    address
}

#[cfg(test)]
mod tests {
    use super::full_address;

    #[test]
    fn adds_scheme_and_port() {
        assert_eq!(full_address(" 192.168.1.5 "), "http://192.168.1.5:8787");
        assert_eq!(full_address("http://nas:9000/"), "http://nas:9000");
    }
}
