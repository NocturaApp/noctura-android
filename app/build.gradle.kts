// Aplicația Android: Kotlin și Jetpack Compose pentru ecrane, miezul Rust
// (`core/`) pentru add-on-uri, bibliotecă și torrent.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "app.noctura"
    compileSdk = 35
    // NDK-ul cu care `cargo ndk` compilează miezul; același pe orice calculator.
    ndkVersion = "27.2.12479018"

    defaultConfig {
        applicationId = "app.noctura"
        minSdk = 26
        targetSdk = 35
        // Release-ul din GitHub dă versiunea (release.yml): „0.2.0” dintr-un tag,
        // „0.2.0.57” pentru o versiune de test. Un build de pe calculator rămâne 0.1.0.
        versionName = System.getenv("NOCTURA_VERSION") ?: "0.1.0"
        versionCode = versionCodeOf(versionName ?: "0.1.0")
        // Telefoanele (arm64) și emulatorul de pe calculator (x86_64); libmpv
        // vine și pentru procesoare vechi pe 32 de biți, pe care le lăsăm afară.
        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }

    // Cheia de semnare stă doar în secretele GitHub (docs/RELEASE.md); fără ea,
    // un build de release de pe calculator iese nesemnat.
    val keystore = System.getenv("NOCTURA_KEYSTORE")
    signingConfigs {
        create("release") {
            if (keystore != null) {
                storeFile = file(keystore)
                storePassword = System.getenv("NOCTURA_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("NOCTURA_KEY_ALIAS")
                keyPassword = System.getenv("NOCTURA_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        release {
            if (keystore != null) signingConfig = signingConfigs.getByName("release")
        }
    }

    buildFeatures {
        compose = true
    }

    // Lista de limbi din strings.xml ajunge în setările telefonului (Android 13+),
    // ca omul să poată alege altă limbă doar pentru Noctura.
    androidResources {
        generateLocaleConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

/// Fiecare versiune nouă are un număr mai mare, cum cere Android, și o versiune
/// de test stă între stabile: 0.2.0 → 2000000, 0.2.0.57 → 2000057, 0.2.1 → 2010000.
fun versionCodeOf(name: String): Int {
    val parts = name.split(".").map { it.toIntOrNull() ?: 0 } + listOf(0, 0, 0, 0)
    return (parts[0] * 10000 + parts[1] * 100 + parts[2]) * 10000 + parts[3]
}

// Miezul Rust se recompilează înaintea fiecărui build; cargo sare peste el
// când nu s-a schimbat nimic, deci costă doar câteva secunde.
val buildCore by tasks.registering(Exec::class) {
    workingDir = rootDir
    commandLine("sh", "scripts/build-core.sh")
    environment("ANDROID_NDK_HOME", android.ndkDirectory.absolutePath)
}

tasks.named("preBuild") {
    dependsOn(buildCore)
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    // Pictogramele din bara de jos și „înapoi”, aceleași ca pe orice telefon Android.
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    // Posterele, încărcate și ținute în cache.
    implementation("io.coil-kt.coil3:coil-compose:3.0.4")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.0.4")
    // Avatarele profilurilor sunt SVG-urile de pe desktop.
    implementation("io.coil-kt.coil3:coil-svg:3.0.4")
    // „Continuă vizionarea” se citește din nou când omul revine din player.
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    // Legăturile UniFFI cheamă biblioteca Rust prin JNA.
    implementation("net.java.dev.jna:jna:5.15.0@aar")
    // Playerul: libmpv construit pentru Android, același mpv ca pe desktop.
    // 1.x cere Android SDK 36+ la compilare; trecem la ea odată cu AGP-ul nou.
    implementation("dev.jdtech.mpv:libmpv:0.5.1")
}
