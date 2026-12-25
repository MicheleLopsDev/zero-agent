// La versione Android: solo l'avvio, l'icona e il manifest. Il gioco è in :ui.
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// La chiave definitiva sta fuori dal repository (docs/30-uscita.md). Senza, si firma con quella di debug: va bene solo per provare.
val keystore = rootProject.file("keystore.properties").takeIf { it.exists() }
    ?.let { file -> Properties().apply { file.inputStream().use(::load) } }

android {
    namespace = "io.github.michelelopsdev.zeroagent"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "io.github.michelelopsdev.zeroagent"
        minSdk = 26
        targetSdk = 37
        versionCode = 15
        versionName = libs.versions.app.version.get()
    }

    signingConfigs {
        if (keystore != null) create("definitiva") {
            storeFile = rootProject.file(keystore.getProperty("storeFile"))
            storePassword = keystore.getProperty("storePassword")
            keyAlias = keystore.getProperty("keyAlias")
            keyPassword = keystore.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("definitiva") ?: signingConfigs.getByName("debug")
            manifestPlaceholders["appName"] = "Zero Agent"
        }
        // La versione di prova: lo stesso gioco, che si installa accanto a quello definitivo e ha i suoi salvataggi.
        create("prova") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".prova"
            versionNameSuffix = "-prova"
            manifestPlaceholders["appName"] = "Zero Agent (prova)"
        }
        debug {
            applicationIdSuffix = ".debug"
            manifestPlaceholders["appName"] = "Zero Agent (debug)"
        }
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":ui"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.datastore.preferences)
}
