//! Tot ce se sincronizează cu Noctura Server (profiluri, progres), ținut pe
//! telefon în `sync.json`, în aceeași formă ca pe server: tip, cheie, conținut
//! și ora schimbării. Serverul nu înțelege conținutul; doar îl păstrează pe cel
//! mai nou, deci nici noi nu avem nevoie de mai mult.

use std::collections::BTreeMap;
use std::fs;
use std::path::PathBuf;
use std::sync::Mutex;
use std::time::{SystemTime, UNIX_EPOCH};

use serde::{Deserialize, Serialize};
use serde_json::Value;

#[derive(Serialize, Deserialize, Clone)]
pub struct Item {
    pub kind: String,
    pub key: String,
    pub body: Value,
    /// Milisecunde; câștigă schimbarea cea mai nouă, de pe orice dispozitiv.
    pub changed_at: i64,
}

#[derive(Serialize, Deserialize, Default)]
pub struct Store {
    pub address: Option<String>,
    pub token: Option<String>,
    /// Până unde am citit jurnalul serverului.
    pub since: i64,
    /// Ultima versiune a fiecărui lucru, după „tip/cheie”.
    pub items: BTreeMap<String, Item>,
    /// Schimbările făcute pe telefon care n-au ajuns încă la server.
    pub outbox: Vec<Item>,
    /// Profilul ales pe acest telefon; nu se sincronizează.
    pub profile: Option<String>,
    /// La legare omul a ales „Doar profilurile serverului” (`profiles_merge.rs`).
    #[serde(default)]
    pub only_server: bool,
}

/// Kotlin cheamă din mai multe fire deodată; fișierul se citește și se scrie
/// pe rând, ca o schimbare să nu o șteargă pe alta.
static LOCK: Mutex<()> = Mutex::new(());

pub fn with_store<T>(change: impl FnOnce(&mut Store) -> T) -> T {
    let _turn = LOCK.lock().unwrap_or_else(|poisoned| poisoned.into_inner());
    let mut store = load();
    let result = change(&mut store);
    save(&store);
    result
}

impl Store {
    /// O schimbare făcută aici pleacă la server la următoarea sincronizare.
    pub fn put(&mut self, kind: &str, key: &str, body: Value) {
        let item = Item { kind: kind.to_string(), key: key.to_string(), body, changed_at: now_ms() };
        self.items.insert(format!("{kind}/{key}"), item.clone());
        self.outbox.push(item);
    }

    /// O schimbare venită de la server o luăm doar dacă e mai nouă decât a noastră.
    pub fn take(&mut self, item: Item) {
        let id = format!("{}/{}", item.kind, item.key);
        if let Some(old) = self.items.get(&id) {
            if old.changed_at >= item.changed_at {
                return;
            }
        }
        self.items.insert(id, item);
    }

    pub fn of_kind(&self, kind: &str) -> Vec<&Item> {
        self.items.values().filter(|item| item.kind == kind).collect()
    }
}

pub fn now_ms() -> i64 {
    let since = SystemTime::now().duration_since(UNIX_EPOCH).unwrap_or_default();
    since.as_millis() as i64
}

fn load() -> Store {
    let text = fs::read_to_string(file()).unwrap_or_default();
    serde_json::from_str(&text).unwrap_or_default()
}

fn save(store: &Store) {
    let text = serde_json::to_string(store).unwrap_or_default();
    if let Err(error) = fs::write(file(), text) {
        eprintln!("noctura: sync.json nu s-a salvat: {error}");
    }
}

fn file() -> PathBuf {
    crate::folders::data().join("sync.json")
}
