// Stanze e salvataggi: anche questo senza Android, così si prova sul PC.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":core"))
}
