// La versione per il browser: solo la pagina, i comandi, l'audio e lo zip. Il gioco è in :ui.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    // Il collegamento con JavaScript è ancora sperimentale in Kotlin/Wasm.
    compilerOptions { optIn.add("kotlin.js.ExperimentalWasmJsInterop") }
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets.wasmJsMain {
        // Nel browser i file si scaricano: stanze e storia vanno accanto alla pagina.
        resources.srcDirs(rootProject.file("data/src/commonMain/resources"), rootProject.file("private"))
        dependencies {
            implementation(project(":data"))
            implementation(project(":ui"))
            implementation(libs.kotlinx.browser)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}

// Lo zip per itch.io, da segnare come giocabile nel browser. Si crea su qualunque sistema.
tasks.register<Zip>("zipForPlayers") {
    group = "distribution"
    from(tasks.named("wasmJsBrowserDistribution")) { exclude("**/*.map") }
    from(rootProject.files("LICENSE", "CREDITI.md"))
    archiveFileName = "zero-agent-browser-${libs.versions.app.version.get()}.zip"
    destinationDirectory = layout.buildDirectory.dir("zip")
}
