//! O sincronizare cu Noctura Server: citim din jurnalul serverului tot ce s-a
//! schimbat de la ultima dată, apoi trimitem ce s-a schimbat pe telefon.
//! Serverul păstrează pentru fiecare cheie versiunea cea mai nouă. Prima
//! sincronizare după legare potrivește întâi profilurile după nume, ca cele
//! de pe telefon să nu apară dublate pe toate dispozitivele.

use serde::Deserialize;
use serde_json::json;

use crate::net::{http, runtime};
use crate::store::{Item, with_store};

/// Serverul primește cel mult 1000 odată; trimitem câte 500, ca desktopul.
const CHUNK: usize = 500;

#[derive(Deserialize)]
struct Page {
    items: Vec<Item>,
    next: i64,
    more: bool,
}

enum Failure {
    Offline,
    Removed,
}

/// `None` când a mers (sau telefonul nu e legat); altfel mesajul pentru om.
#[uniffi::export]
pub fn sync_now() -> Option<String> {
    let (address, token, since) = with_store(|store| (store.address.clone(), store.token.clone(), store.since));
    let (Some(address), Some(token)) = (address, token) else {
        return None;
    };
    let (items, next) = match runtime().block_on(pull(&address, &token, since)) {
        Ok(page) => page,
        Err(failure) => return Some(explain(failure)),
    };
    with_store(|store| {
        for item in items {
            store.take(item);
        }
        store.since = next;
    });
    if since == 0 {
        crate::profiles_merge::merge_after_link();
    }
    let outbox = with_store(|store| store.outbox.clone());
    if let Err(failure) = runtime().block_on(push(&address, &token, &outbox)) {
        return Some(explain(failure));
    }
    // Ce s-a adăugat cât trimiteam rămâne în coadă pentru data viitoare.
    with_store(|store| drop(store.outbox.drain(..outbox.len().min(store.outbox.len()))));
    None
}

async fn pull(address: &str, token: &str, since: i64) -> Result<(Vec<Item>, i64), Failure> {
    let mut items = Vec::new();
    let mut next = since;
    loop {
        let asked = http().get(format!("{address}/api/sync?since={next}")).bearer_auth(token).send().await;
        let page: Page = check(asked)?.json().await.map_err(|_| Failure::Offline)?;
        items.extend(page.items);
        next = page.next;
        if !page.more {
            return Ok((items, next));
        }
    }
}

async fn push(address: &str, token: &str, outbox: &[Item]) -> Result<(), Failure> {
    for chunk in outbox.chunks(CHUNK) {
        let sent = http().post(format!("{address}/api/sync")).bearer_auth(token).json(&json!({ "items": chunk })).send().await;
        check(sent)?;
    }
    Ok(())
}

fn check(sent: reqwest::Result<reqwest::Response>) -> Result<reqwest::Response, Failure> {
    let response = sent.map_err(|_| Failure::Offline)?;
    match response.status().as_u16() {
        401 => Err(Failure::Removed),
        code if code >= 400 => Err(Failure::Offline),
        _ => Ok(response),
    }
}

fn explain(failure: Failure) -> String {
    match failure {
        Failure::Offline => "Serverul Noctura nu răspunde.".to_string(),
        Failure::Removed => {
            // Telefonul a fost scos din lista serverului: trebuie legat din nou.
            with_store(|store| store.token = None);
            "Telefonul nu mai e legat de server. Leagă-l din nou cu un cod.".to_string()
        }
    }
}
