//! Certificatele cu care verificăm site-urile pe Android. reqwest întreabă
//! sistemul prin `rustls-platform-verifier`, care pe Android are nevoie de o
//! legătură JNI și de o bibliotecă Kotlin în plus; fără ele orice cerere HTTPS
//! cade. Citim în schimb direct certificatele telefonului: aceleași pe care le
//! folosește și Chrome, actualizate odată cu sistemul.

use std::fs;

use reqwest::Certificate;

/// Android 14 ține certificatele în modulul Conscrypt, care se actualizează din
/// Play Store; versiunile mai vechi doar în /system.
const FOLDERS: [&str; 2] = [
    "/apex/com.android.conscrypt/cacerts",
    "/system/etc/security/cacerts",
];

/// Certificatele din primul folder care există; lista goală dacă niciunul.
pub fn system_roots() -> Vec<Certificate> {
    let mut roots = Vec::new();
    for folder in FOLDERS {
        let Ok(entries) = fs::read_dir(folder) else {
            continue;
        };
        for entry in entries.flatten() {
            let Ok(pem) = fs::read(entry.path()) else {
                continue;
            };
            if let Ok(cert) = Certificate::from_pem(&pem) {
                roots.push(cert);
            }
        }
        if !roots.is_empty() {
            break;
        }
    }
    roots
}
