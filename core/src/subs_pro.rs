//! „Modul Pro” al subtitrărilor, ca pe desktop (`subs_pro.rs` acolo): fontul,
//! mărimea exactă, culorile cu transparență, conturul, umbra, caseta și
//! înălțimea, fiecare reglabil. Când e pornit, înlocuiește alegerile simple din
//! Setări. Se ține în `prefs.json`; playerul îl dă lui mpv (`SubsStyle.kt`).

use serde::{Deserialize, Serialize};

#[derive(uniffi::Record, Serialize, Deserialize, Clone, Debug, PartialEq)]
#[serde(default)]
pub struct SubPro {
    pub on: bool,
    /// Numele familiei de fonturi; gol înseamnă fontul obișnuit.
    pub font: String,
    pub bold: bool,
    pub italic: bool,
    /// Culorile sunt RGB (0xRRGGBB); transparența e separată, în procente.
    pub text: u32,
    pub text_opacity: f32,
    pub outline: u32,
    pub outline_size: f32,
    pub shadow: u32,
    pub shadow_size: f32,
    pub boxed: bool,
    pub back: u32,
    pub back_opacity: f32,
    /// Mărimea, în procente din cea obișnuită.
    pub size: f32,
    /// Cât de sus stă textul, în procente din înălțimea imaginii (0 = jos de tot).
    pub lift: f32,
}

/// Cum arată mpv de la sine: alb, contur negru subțire, fără umbră, jos.
impl Default for SubPro {
    fn default() -> Self {
        SubPro {
            on: false,
            font: String::new(),
            bold: false,
            italic: false,
            text: 0xFFFFFF,
            text_opacity: 100.,
            outline: 0x000000,
            outline_size: 2.,
            shadow: 0x000000,
            shadow_size: 0.,
            boxed: false,
            back: 0x000000,
            back_opacity: 75.,
            size: 100.,
            lift: 0.,
        }
    }
}

/// Valorile de la început, pentru „Resetează” din Setări.
#[uniffi::export]
pub fn sub_pro_default() -> SubPro {
    SubPro::default()
}
