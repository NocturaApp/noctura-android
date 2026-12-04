#!/bin/sh
# Compilează miezul Rust pentru telefoane (arm64) și pentru emulatorul de pe un
# PC (x86_64), apoi generează legăturile Kotlin din biblioteca compilată.
# Îl pornește Gradle înaintea fiecărui build; merge și singur, din rădăcina repo-ului.
set -e
cd "$(dirname "$0")/.."

cd core
cargo ndk -t arm64-v8a -t x86_64 -o ../app/src/main/jniLibs build --release
# Legăturile se citesc din biblioteca de pe Mac: aceleași funcții, alt sistem.
cargo build --release --lib
cargo run --release --bin uniffi-bindgen -- generate \
    --library target/release/libnoctura_mobile.dylib \
    --language kotlin --no-format --out-dir ../app/src/main/java
