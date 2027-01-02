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

        val isMacOs = System.getProperty("os.name").startsWith("Mac", ignoreCase = true)
        if (isMacOs) {
            jvmArgs(
                "-Xdock:name=Smooth Quran",
                "-Xdock:icon=${project.file("icons/app_icon.icns").absolutePath}",
                "-Dapple.awt.application.name=Smooth Quran",
                "-Dapple.laf.useScreenMenuBar=true",
                "-Dapple.awt.application.appearance=system",
            )
        }

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            modules(
                "java.instrument",
                "java.logging",
                "java.management",
                "java.naming",
                "java.sql",
                "jdk.crypto.ec",
                "jdk.unsupported",
            )
            packageName = "Smooth Quran"
            packageVersion = "1.0.0"
            description = "Smooth Quran — Guided Recitation"

            macOS {
                bundleID = "com.pratamalabs.smoothquran.desktop"
                iconFile.set(project.file("icons/app_icon.icns"))
            }

            linux {
                iconFile.set(project.file("src/main/resources/app_icon.png"))
            }
        }
    }
}
