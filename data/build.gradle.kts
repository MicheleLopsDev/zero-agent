// Stanze e salvataggi: anche questo senza Android, così si prova sul PC.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":core"))
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.kotlin.test)
}

// La storia non è nel repository: chi ha la cartella la trova nel gioco, gli altri giocano senza.
sourceSets.main {
    resources.srcDir(rootProject.file("private"))
}

tasks.test {
    useJUnitPlatform()
}
