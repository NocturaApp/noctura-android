//! Textele din metadatele Internet Archive aduse la forma în care le arătăm, ca pe
//! desktop (`archive_text.rs`, `archive_title.rs`): descrierea fără HTML, titlul
//! fără anul lipit de el („Nekromantik(1987) ENGLISH” → „Nekromantik”) și anul
//! din „1936” sau „1936-05-12”.

use serde_json::Value;

/// Un câmp care poate fi text, listă de texte (luăm primul) sau număr.
pub fn text(value: &Value) -> Option<String> {
    let found = match value {
        Value::String(text) => text.trim().to_string(),
        Value::Array(list) => return list.first().and_then(text),
        Value::Number(number) => number.to_string(),
        _ => return None,
    };
    if found.is_empty() { None } else { Some(found) }
}

pub fn year_of(value: &Value) -> Option<u32> {
    let found = text(value)?;
    let digits: String = found.chars().take(4).collect();
    digits.parse().ok().filter(|year| (1880..2100).contains(year))
}

/// Numele de dinaintea anului din paranteze și anul acela, dacă e unul.
pub fn tidy_title(title: &str) -> (String, Option<u32>) {
    if let Some(open) = title.find('(') {
        let inside: String = title[open + 1..].chars().take(4).collect();
        let name = title[..open].trim();
        if let Ok(year) = inside.parse::<u32>() {
            if !name.is_empty() && (1880..2100).contains(&year) {
                return (name.to_string(), Some(year));
            }
        }
    }
    (title.trim().to_string(), None)
}

/// Fără etichete; `<br>` și `</p>` devin rânduri noi, câteva entități se citesc.
pub fn strip_html(html: &str) -> String {
    let html = html.replace("<br>", "\n").replace("<br />", "\n").replace("</p>", "\n");
    let mut plain = String::new();
    let mut inside = false;
    for c in html.chars() {
        match c {
            '<' => inside = true,
            '>' => inside = false,
            _ if !inside => plain.push(c),
            _ => {}
        }
    }
    let plain = plain.replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").replace("&nbsp;", " ");
    plain.replace("&lt;", "<").replace("&gt;", ">").trim().to_string()
}

#[cfg(test)]
mod tests {
    use super::*;
    use serde_json::json;

    #[test]
    fn archive_texts() {
        assert_eq!(tidy_title("Nekromantik(1987) ENGLISH HARD SUB"), ("Nekromantik".into(), Some(1987)));
        assert_eq!(year_of(&json!(["1936-05-12"])), Some(1936));
        assert_eq!(strip_html("<span style=\"x\">A &amp; B</span><br>C"), "A & B\nC");
    }
}
