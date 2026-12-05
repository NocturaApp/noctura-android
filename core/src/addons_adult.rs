//! Add-on-urile pentru adulți nu apar în lista din care omul alege. Unele se
//! declară singure (`behaviorHints.adult`, pe care manifestul nostru nu-l
//! citește), altele nu; de aceea ne uităm după cuvinte în tot manifestul:
//! nume, descriere, cataloage și genurile lor. Ascundem și add-on-urile
//! obișnuite care au un catalog „18+”, ca lista să fie curată pentru oricine.
//! „Adult” singur nu ajunge: există genul „Adult Animation”.

use noctura_addons::Manifest;

const WORDS: &[&str] = &[
    "porn", "xxx", "nsfw", "hentai", "18+", "milf", "onlyfans", "xvideos", "xhamster",
    "eporner", "spankbang", "stripchat", "camgirl", "cam4",
];

pub fn adult(manifest: &Manifest) -> bool {
    let text = serde_json::to_string(manifest).unwrap_or_default().to_lowercase();
    WORDS.iter().any(|word| text.contains(word))
}

#[cfg(test)]
mod tests {
    use super::*;

    fn manifest(json: &str) -> Manifest {
        serde_json::from_str(json).unwrap()
    }

    #[test]
    fn finds_adult_catalogs() {
        let tube = manifest(r#"{"name":"Tube","catalogs":[{"type":"movie","id":"a","name":"XVideos"}]}"#);
        let genre = manifest(r#"{"name":"TV","catalogs":[{"type":"tv","id":"a","extra":[{"name":"genre","options":["News","Adult (18+)"]}]}]}"#);
        assert!(adult(&tube));
        assert!(adult(&genre));
    }

    #[test]
    fn keeps_adult_animation() {
        let ok = manifest(r#"{"name":"Stravo","catalogs":[{"type":"series","id":"a","name":"Adult Animation"}]}"#);
        assert!(!adult(&ok));
    }
}
