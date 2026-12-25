// Stanze e salvataggi: anche questo senza Android, così si prova sul PC.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvmToolchain(21)
    // Per Android e PC.
    jvm()
    wasmJs {
        browser()
        // Il collegamento con JavaScript è ancora sperimentale in Kotlin/Wasm.
        compilerOptions { optIn.add("kotlin.js.ExperimentalWasmJsInterop") }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core"))
            implementation(libs.kotlinx.serialization.json)
        }
        // La storia non è nel repository: chi ha la cartella la trova nel gioco, gli altri giocano senza.
        jvmMain {
            resources.srcDir(rootProject.file("private"))
        }
        wasmJsMain.dependencies {
            implementation(libs.kotlinx.browser)
            implementation(libs.kotlinx.coroutines.core)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
