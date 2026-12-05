//! Subtitrările unui film de la add-on-urile care dau subtitrări: cele instalate
//! și OpenSubtitles, care vine cu Noctura (ca pe desktop). Playerul le arată în
//! meniul „Sunet și subtitrări” și o pornește singur pe cea din limba din Setări.

use noctura_addons::Addon;

use crate::opensubtitles::subtitle_addons;
use crate::net::{http, runtime};

#[derive(uniffi::Record, Clone)]
pub struct SubtitleFile {
    pub url: String,
    /// Codul limbii pe două litere când îl știm („ro”), altfel cum l-a dat add-on-ul.
    pub lang: String,
    pub addon: String,
}

/// Câte subtitrări păstrăm pe limbă: primele sunt de obicei cele mai bune.
const PER_LANG: usize = 3;

#[uniffi::export]
pub fn find_subtitles(kind: String, id: String) -> Vec<SubtitleFile> {
    let mut tasks = Vec::new();
    for addon in subtitle_addons() {
        if addon.manifest.serves("subtitles", &kind, &id) {
            let (kind, id) = (kind.clone(), id.clone());
            tasks.push(runtime().spawn(async move { ask(addon, kind, id).await }));
        }
    }
    let mut found: Vec<SubtitleFile> = Vec::new();
    for task in tasks {
        for file in runtime().block_on(task).unwrap_or_default() {
            if found.iter().filter(|old| old.lang == file.lang).count() < PER_LANG {
                found.push(file);
            }
        }
    }
    found
}

async fn ask(addon: Addon, kind: String, id: String) -> Vec<SubtitleFile> {
    let list = match addon.subtitles(&http(), &kind, &id).await {
        Ok(list) => list,
        Err(error) => {
            eprintln!("noctura: {} n-a dat subtitrări: {error:#}", addon.manifest.name);
            return Vec::new();
        }
    };
    let mut files = Vec::new();
    for subtitle in list {
        files.push(SubtitleFile { url: subtitle.url, lang: two_letters(&subtitle.lang), addon: addon.manifest.name.clone() });
    }
    files
}

/// OpenSubtitles dă coduri ISO 639-2 („rum”, „ger”); telefonul știe numele
/// limbilor după codurile pe două litere.
pub fn two_letters(code: &str) -> String {
    let short = match code {
        "rum" | "ron" => "ro", "eng" => "en", "ger" | "deu" => "de", "fre" | "fra" => "fr",
        "spa" => "es", "ita" => "it", "por" => "pt", "pob" => "pt-BR", "rus" => "ru",
        "chi" | "zho" => "zh", "jpn" => "ja", "kor" => "ko", "ara" => "ar", "hin" => "hi",
        "ben" => "bn", "urd" => "ur", "ind" => "id", "tur" => "tr", "pol" => "pl", "hun" => "hu",
        "dut" | "nld" => "nl", "gre" | "ell" => "el", "cze" | "ces" => "cs", "swe" => "sv",
        "dan" => "da", "fin" => "fi", "nor" => "no", "ukr" => "uk", "bul" => "bg", "heb" => "he",
        "scc" | "srp" => "sr", "hrv" => "hr", "slo" | "slk" => "sk", "slv" => "sl", "per" | "fas" => "fa",
        "vie" => "vi", "tha" => "th", "may" | "msa" => "ms",
        other => other,
    };
    short.to_string()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn opensubtitles_codes_become_two_letters() {
        assert_eq!(two_letters("rum"), "ro");
        assert_eq!(two_letters("pob"), "pt-BR");
        assert_eq!(two_letters("xx"), "xx");
    }
}
