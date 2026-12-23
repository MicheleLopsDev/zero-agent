// La versione Android: solo l'avvio, l'icona e il manifest. Il gioco è in :ui.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "io.github.michelelopsdev.zeroagent"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "io.github.michelelopsdev.zeroagent"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = libs.versions.app.version.get()
    }

    buildTypes {
        release {
            // Provvisoria: serve solo a installare la release sul telefono. Google Play non accetta la chiave di debug.
            signingConfig = signingConfigs.getByName("debug")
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
