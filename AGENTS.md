# Notes for coding agents

Noctura for Android: Kotlin and Jetpack Compose for the screens, a Rust core
(`core/`) for add-ons, library and torrent. `PLAN.md` holds the plan; the desktop
app and its design live in [NocturaApp/noctura](https://github.com/NocturaApp/noctura).

## Layout

- `core/` — the Rust crate `noctura-mobile`. It takes `noctura-addons` (later
  `noctura-library`, `noctura-torrent`) from NocturaApp/noctura through git and
  exports functions to Kotlin with UniFFI.
- `app/` — the Android app (package `app.noctura`). One small file per screen or piece.
- `scripts/build-core.sh` — builds the core with `cargo ndk` and generates the Kotlin
  bindings into `app/src/main/java/uniffi/`. Gradle runs it before every build.

## Setup (macOS)

```sh
brew install openjdk@17 gradle
brew install --cask android-commandlinetools
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0" "ndk;27.2.12479018" "emulator" "system-images;android-35;google_apis;arm64-v8a"
rustup target add aarch64-linux-android x86_64-linux-android
cargo install cargo-ndk
```

## Commands

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@17
export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
./gradlew assembleDebug                  # app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug                   # onto the running emulator or phone
(cd core && cargo test)
```

## Code style (keep it simple)

- Code a person can read top to bottom. Small files and functions (about 50 lines).
- Every file starts with a short header comment: what it does and why.
- Plain loops and `when`/`match` instead of long chains. No macros, generics or
  lifetimes in Rust unless really needed (UniFFI's own macros are the exception).
- Comments explain why, not what. Comments and UI text are written in Romanian.
- Colours come from the desktop's `crates/app/src/theme.rs`; keep `Theme.kt` in step.
- Commit messages in English.
