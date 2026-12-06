//! Alegerile din Setări care țin de telefon, nu de profil: calitatea căutată de
//! „Redă”, cum arată subtitrările, proxy-ul torentelor și cât
//! rămâne pe telefon după film. Stau în `prefs.json`
//! în folderul aplicației, ca restul datelor din miez.

use std::fs;
use std::path::PathBuf;

use serde::{Deserialize, Serialize};

use crate::subs_pro::SubPro;

#[derive(uniffi::Record, Serialize, Deserialize, Clone, Debug, PartialEq)]
#[serde(default)]
pub struct Prefs {
    /// Înălțimea căutată (2160, 1080, 720); 0 înseamnă „Automată” (1080p pe telefon).
    pub quality: u32,
    /// Codul limbii subtitrărilor pornite singure („ro”, „en”); gol = oprite.
    pub sub_lang: String,
    /// Mărimea literelor: 0 mică, 1 normală, 2 mare, 3 foarte mare.
    pub sub_size: u32,
    /// Bandă închisă sub text, ca pe Netflix, în loc de contur.
    pub sub_box: bool,
    /// Culoarea textului: 0 albă, 1 galbenă.
    pub sub_color: u32,
    /// Locul: 0 jos, 1 mai sus, ca să nu stea peste comenzi.
    pub sub_place: u32,
    /// Reglajele fine; când e pornit, celelalte nu mai contează (`subs_pro.rs`).
    pub sub_pro: SubPro,
    /// Cheia de Subs.ro a omului; goală = Subs.ro nu e întrebat (`opensubtitles.rs`).
    pub subsro_key: String,
    /// Proxy-ul SOCKS5 al torentelor (`socks5://nume:parolă@gazdă:port`); gol = direct.
    pub proxy: String,
    /// Ce rămâne pe telefon după film: 0 nimic, 1 până la `cache_limit`, 2 tot.
    pub cache: u32,
    /// Limita, în GB, pentru `cache` = 1.
    pub cache_limit: u32,
    /// Un film terminat mai trimite altora cel mult o oră (`cache_policy.rs`).
    pub seed: bool,
    /// Cataloagele, sursele și subtitrările merg și ele prin proxy (`net.rs`).
    pub catalogs_proxy: bool,
    /// Descoperirea locală (LSD): găsește oameni din rețeaua de acasă cu același film.
    pub lsd: bool,
    /// Ce caută „Redă”: 0 pornire rapidă (copii WEB), 1 cea mai bună imagine (`source_rank.rs`).
    pub goal: u32,
    /// Filmele libere de pe Internet Archive pe Acasă și în Căutare (`archive_search.rs`).
    pub archive: bool,
}

impl Default for Prefs {
    fn default() -> Prefs {
        Prefs {
            quality: 0,
            sub_lang: String::new(),
            sub_size: 1,
            sub_box: false,
            sub_color: 0,
            sub_place: 0,
            sub_pro: SubPro::default(),
            subsro_key: String::new(),
            proxy: String::new(),
            // Un telefon are mai puțin loc decât un calculator (acolo 20 GB), iar
            // seed-ul ar consuma baterie și date mobile; omul îl poate porni.
            cache: 1,
            cache_limit: 10,
            seed: false,
            catalogs_proxy: false,
            lsd: false,
            goal: 0,
            archive: true,
        }
    }
}

#[uniffi::export]
pub fn get_prefs() -> Prefs {
    let text = fs::read_to_string(file()).unwrap_or_default();
    serde_json::from_str(&text).unwrap_or_default()
}

#[uniffi::export]
pub fn set_prefs(prefs: Prefs) {
    if let Ok(text) = serde_json::to_string_pretty(&prefs) {
        if let Err(error) = fs::write(file(), text) {
            eprintln!("noctura: setările nu s-au salvat: {error}");
        }
    }
    // Motorul pornit află imediat noul mod al cache-ului.
    crate::cache_policy::apply(&prefs);
}

fn file() -> PathBuf {
    crate::folders::data().join("prefs.json")
}
