//! Istoricul de vizionare al profilului ales, complet: fiecare film și fiecare
//! episod pornit, văzut sau nu, de pe telefon sau de pe calculator, cel mai nou
//! primul. „Continuă vizionarea” (`resume.rs`) e doar o bucată din el. Același
//! film pornit din două torrente apare o singură dată, cu vizionarea cea mai nouă.

use std::cmp::Reverse;

use crate::resume::{Resume, resume};
use crate::store::with_store;

#[uniffi::export]
pub fn watch_history() -> Vec<Resume> {
    with_store(|store| {
        let Some(uid) = store.profile.clone() else { return Vec::new() };
        let prefix = format!("{uid}/");
        let mut mine: Vec<_> = store.of_kind("progress").into_iter().filter(|item| item.key.starts_with(&prefix)).collect();
        mine.sort_by_key(|item| Reverse(item.changed_at));
        let mut seen = Vec::new();
        let mut list = Vec::new();
        for item in mine {
            let entry = resume(item);
            let which = (entry.play_id.clone(), entry.name.clone());
            if !seen.contains(&which) {
                seen.push(which);
                list.push(entry);
            }
        }
        list
    })
}
