//! Generatorul de legături Kotlin, rulat pe Mac de `scripts/build-core.sh`.
//! Stă aici ca să aibă exact versiunea de UniFFI cu care e compilat miezul.

fn main() {
    uniffi::uniffi_bindgen_main()
}
