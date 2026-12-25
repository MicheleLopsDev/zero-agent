// Tutto il gioco che si vede, comune ad Android, PC e browser.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    jvmToolchain(21)
    jvm()
    wasmJs { browser() }
    android {
        namespace = "io.github.michelelopsdev.zeroagent.ui"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 26
        // Senza, testi e immagini non entrano nell'APK.
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core"))
            implementation(project(":data"))
            api(libs.compose.foundation)
            implementation(libs.compose.resources)
            api(libs.androidx.datastore.preferences.core)
            api(libs.lifecycle.viewmodel)
            implementation(libs.lifecycle.runtime.compose)
        }
        jvmMain.dependencies {
            implementation(libs.jorbis)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

compose.resources {
    packageOfResClass = "io.github.michelelopsdev.zeroagent.resources"
}

// I test girano solo su Java: nel browser non ce ne sono, quindi il loro controllo non serve.
tasks.matching { it.name == "checkComposeUiTestConfigurationForWasmJs" }.configureEach { enabled = false }
