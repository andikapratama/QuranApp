import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose.compiler)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.lifecycle.viewmodel.core)
    implementation(libs.lifecycle.viewmodel.compose)
}

compose.desktop {
    application {
        mainClass = "com.quranapp.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Quran Guided"
            packageVersion = "1.0.0"
            description = "Quran Guided Reading Mode"

            macOS {
                bundleID = "com.quranapp.guided.desktop"
            }
        }
    }
}
