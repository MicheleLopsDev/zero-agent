// Le regole del gioco: Kotlin puro, senza Android.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvmToolchain(21)
    // Per Android e PC.
    jvm()
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies {
            // Solo per dire quali classi si salvano.
            api(libs.kotlinx.serialization.core)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
