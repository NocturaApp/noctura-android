//! Căutarea în Internet Archive, cu definiția și cititorul desktopului
//! (`indexers/archive-org.json` și crate-ul `noctura-indexers`, refolosit, nu
//! copiat). Dă filme ca oricare altele, cu id-ul `ia:…`, pentru Căutare și pentru
//! rândurile de pe Acasă (`archive_home.rs`).

use anyhow::Result;
use noctura_indexers::{Definition, Searcher, SearchResult};

use crate::archive::{thumb_url, title_id};
use crate::archive_text::tidy_title;
use crate::film::Film;

const DEFINITION: &str = include_str!("../indexers/archive-org.json");

/// Prima pagină de rezultate; `query` poate fi și o interogare archive.org
/// („collection:silent_films”), cum o scriu rândurile de pe Acasă.
pub async fn archive_films(query: String) -> Result<Vec<Film>> {
    let definition = Definition::parse(DEFINITION, "archive-org.json")?;
    let searcher = Searcher::with_builder(crate::net::http_builder()?)?;
    let found = searcher.search(&definition, &query, 1).await?;
    Ok(found.iter().filter_map(film).collect())
}

/// Ce scrie omul în Căutare, căutat doar în titlu și cu toate cuvintele: altfel
/// archive.org caută și în descrieri, iar sortarea după descărcări aducea pentru
/// „flash gordon” întâi „Tarzan's Revenge”. (Desktopul are încă problema.)
pub fn in_title(query: &str) -> String {
    let words: Vec<&str> = query.split_whitespace().collect();
    format!("title:({})", words.join(" AND "))
}

fn film(result: &SearchResult) -> Option<Film> {
    let ident = result.id.as_ref()?;
    let (name, year_in_name) = tidy_title(&result.title);
    Some(Film {
        id: title_id(ident),
        kind: "movie".to_string(),
        name,
        poster: Some(thumb_url(ident)),
        year: result.year.or(year_in_name),
        ..Film::default()
    })
}

/// Pornit din Setări (implicit da) și niciodată la un profil „Copii”: archive.org
/// nu spune genurile după care alegem ce e potrivit pentru ei.
pub fn archive_wanted() -> bool {
    crate::prefs::get_prefs().archive && !crate::kids::is_kids()
}


#[cfg(test)]
mod tests {
    #[test]
    fn every_word_is_wanted_in_the_title() {
        assert_eq!(super::in_title(" flash  gordon "), "title:(flash AND gordon)");
    }
}
