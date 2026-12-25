// La versione PC: solo la finestra, la tastiera e il pacchetto. Il gioco è in :ui.
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":ui"))
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.jamepad)
}

// Con -Pprova si crea la versione di prova: lo stesso gioco, con nome e salvataggi a parte.
val isTrial = providers.gradleProperty("prova").isPresent

compose.desktop.application {
    jvmArgs("-Dzeroagent.prova=$isTrial")
    mainClass = "io.github.michelelopsdev.zeroagent.MainKt"
    // Il Java di Android Studio non sa creare i pacchetti: si usa quello scaricato da Gradle.
    javaHome = javaToolchains.launcherFor(java.toolchain).get().metadata.installationPath.asFile.path
    nativeDistributions {
        targetFormats(TargetFormat.AppImage)
        packageName = if (isTrial) "Zero Agent prova" else "Zero Agent"
        packageVersion = libs.versions.app.version.get().substringBefore("-")
        modules("jdk.unsupported")
        windows.iconFile = file("icon.ico")
    }
}

// Lo zip per itch.io: si scompatta e si avvia, senza installare nulla. Vale per il sistema su cui si compila.
tasks.register<Zip>("zipForPlayers") {
    group = "distribution"
    from(tasks.named("createDistributable"))
    from(rootProject.files("LICENSE", "CREDITI.md")) { into(if (isTrial) "Zero Agent prova" else "Zero Agent") }
    archiveFileName = "zero-agent-pc${if (isTrial) "-prova" else ""}-${libs.versions.app.version.get()}.zip"
    destinationDirectory = layout.buildDirectory.dir("zip")
}
