//! „Sari peste intro” și genericul de final, cu aceleași reguli ca pe desktop
//! (`noctura_core::chapters`): playerul dă lista de capitole a lui mpv ca JSON,
//! iar aici o trecem prin regulile comune și dăm Kotlin-ului un răspuns simplu.

use noctura_core::chapters::{Skippable, parse};

/// Ce se poate sări acum: un intro sau un rezumat, și unde se termină.
#[derive(uniffi::Record)]
pub struct Skip {
    pub recap: bool,
    pub end: f64,
}

#[uniffi::export]
pub fn skippable_at(chapters_json: String, position: f64) -> Option<Skip> {
    let (kind, end) = noctura_core::chapters::skippable_at(&parse(&chapters_json), position)?;
    Some(Skip { recap: kind == Skippable::Recap, end })
}

/// Dacă a început genericul de final, ca „Urmează” să apară de atunci.
#[uniffi::export]
pub fn in_credits(chapters_json: String, position: f64) -> bool {
    noctura_core::chapters::in_credits(&parse(&chapters_json), position)
}

#[cfg(test)]
mod tests {
    use super::*;

    const LIST: &str = r#"[{"title":"Recap","time":0},{"title":"Opening","time":40},{"title":"Episode","time":130},{"title":"End Credits","time":1300}]"#;

    #[test]
    fn answers_kotlin_in_its_own_shape() {
        assert!(skippable_at(LIST.into(), 10.).unwrap().recap);
        assert_eq!(skippable_at(LIST.into(), 50.).unwrap().end, 130.);
        assert!(in_credits(LIST.into(), 1310.));
        assert!(!in_credits("garbage".into(), 5.));
    }
}
