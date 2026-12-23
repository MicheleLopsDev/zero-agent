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

    androidResources {
        // Fa comparire le cinque lingue nelle impostazioni dell'app, da Android 13.
        generateLocaleConfig = true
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
    implementation(project(":core"))
    implementation(project(":data"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.foundation)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.datastore.preferences)
    testImplementation(libs.kotlin.test.junit)
}
