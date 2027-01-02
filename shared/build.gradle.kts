import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room3)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose.compiler)
}

val sharedBuildConfigDir = layout.buildDirectory.dir("generated/sharedBuildConfig/kotlin")

val generateSharedBuildConfig = tasks.register("generateSharedBuildConfig") {
    val versionCode = providers.gradleProperty("quranapp.versionCode")
    val versionName = providers.gradleProperty("quranapp.versionName")
    val isReleaseBuild = providers.gradleProperty("quranapp.release")
        .map { it.equals("true", ignoreCase = true) }
        .orElse(false)

    inputs.property("versionCode", versionCode)
    inputs.property("versionName", versionName)
    inputs.property("isReleaseBuild", isReleaseBuild)

    outputs.dir(sharedBuildConfigDir)

    doLast {
        val dir = sharedBuildConfigDir.get().asFile.resolve("com/quranapp/android/shared")
        dir.mkdirs()
        dir.resolve("BuildConfig.kt").writeText(
            """
            package com.quranapp.android.shared

            object BuildConfig {
                @JvmField
                val VERSION_CODE: Int = ${versionCode.get()}

                @JvmField
                var VERSION_NAME: String = "${versionName.get()}"

                @JvmField
                var DEBUG: Boolean = false

                @JvmField
                var IS_TESTING_BUILD: Boolean = ${!isReleaseBuild.get()}
            }
            """.trimIndent() + "\n",
        )
    }
}

kotlin {
    // AGP 9 cannot combine com.android.library with androidTarget().
    // This is the Android-only target. Apple targets stay behind the Mac gate.
    android {
        namespace = "com.quranapp.android.shared"

        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }

        minSdk = 24

        withJava()

        enableCoreLibraryDesugaring = true

        androidResources {
            enable = true
        }

        optimization {
            consumerKeepRules.file("consumer-rules.pro")
        }

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }

        withHostTest { }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    if (System.getProperty("os.name").startsWith("Mac")) {
        iosArm64()
        iosSimulatorArm64()
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.multiplatform.runtime)
            api(libs.compose.multiplatform.foundation)
            api(libs.compose.multiplatform.material3)
            api(libs.compose.multiplatform.ui)
            api(libs.compose.components.resources)

            implementation(libs.kotlinxSerialization)
            implementation(libs.kotlinxDatetime)
            implementation(libs.ktor.client.core)
            implementation(libs.androidx.room3.common)
            implementation(libs.androidx.room3.runtime)
            implementation(libs.androidx.room3.paging)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.paging.common)
            implementation(libs.okio)
            implementation(libs.coil.core)
            implementation(libs.coil.compose)
            implementation(libs.lifecycle.viewmodel.core)
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.pagingCompose)
            implementation(libs.compose.navigation)
            implementation(libs.navigationevent.compose)
            implementation(libs.compose.multiplatform.ui.backhandler)
            api(libs.datastore.preferences.core)
            implementation(libs.datastore.core.okio)
            implementation(libs.apolloApi)
            implementation(libs.jsonSchemaValidator)
        }

        androidMain.dependencies {
            implementation(project.dependencies.platform(libs.compose.bom))

            api(libs.androidx.coreKtx)
            api(libs.androidx.appcompat)
            api(libs.androidx.activityKtx)
            api(libs.androidx.activityCompose)

            implementation(libs.compose.material3.windowSizeClass)
            implementation(libs.compose.material3.adaptive)
            implementation(libs.compose.runtime.livedata)
            implementation(libs.lifecycle.viewmodel)
            implementation(libs.lifecycle.runtime)
            implementation(libs.lifecycle.service)

            implementation(libs.accompanist.permissions)
            implementation(libs.coil.network.okhttp)

            implementation(libs.androidx.annotation)
            implementation(libs.androidx.browser)
            implementation(libs.androidx.fragmentKtx)

            implementation(libs.media3ExoPlayer)
            implementation(libs.media3Datasource)
            implementation(libs.media3Database)
            implementation(libs.media3Session)
            implementation(libs.media3UI)

            implementation(libs.material)
            implementation(libs.guava)

            implementation(libs.ktor.client.okhttp)

            implementation(libs.commons.lang)
            implementation(libs.commons.compress)
            api(libs.workManager)
            implementation(libs.dataStore)

            implementation(libs.paging)
            implementation(libs.play.services.auth)
        }

        named("androidHostTest") {
            dependencies {
                implementation("junit:junit:4.13.2")
            }
        }

        named("androidMain") {
            kotlin.srcDir(generateSharedBuildConfig)
        }

        val desktopMain by getting {
            kotlin.srcDir(generateSharedBuildConfig)
            dependencies {
                implementation(compose.desktop.common)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.ktor.client.okhttp)
                implementation(libs.coil.network.okhttp)
                implementation(libs.commons.lang)
                implementation(libs.commons.compress)
                implementation(libs.jlayer)
            }
        }
    }
}

tasks.configureEach {
    if (name == "kspAndroid" ||
        name == "kspKotlinDesktop" ||
        name.startsWith("compileAndroid") ||
        name.startsWith("compileKotlinDesktop")
    ) {
        dependsOn(generateSharedBuildConfig)
    }

    // Android ART's java.util.Locale.getLanguage() returns the legacy ISO 639-1 code "in"
    // for Indonesian, whereas Desktop/iOS return "id". Compose Multiplatform matches
    // LanguageQualifier by exact string equality, so mirror values-id -> values-in in the
    // prepared Compose resources output while keeping values-id/strings.xml as the single source.
    if (name == "prepareComposeResourcesTaskForCommonMain") {
        val preparedDir = layout.buildDirectory.dir(
            "generated/compose/resourceGenerator/preparedResources/commonMain/composeResources",
        )
        doLast {
            val baseDir = preparedDir.get().asFile
            val idDir = baseDir.resolve("values-id")
            val inDir = baseDir.resolve("values-in")
            if (idDir.isDirectory) {
                inDir.mkdirs()
                idDir.listFiles()?.forEach { file ->
                    if (file.isFile) {
                        file.copyTo(inDir.resolve(file.name), overwrite = true)
                    }
                }
            }
        }
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.quranapp.android.generated.resources"
}

dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
    add("kspDesktop", libs.androidx.room3.compiler)
    coreLibraryDesugaring(libs.desugaring)
    androidRuntimeClasspath(project.dependencies.platform(libs.compose.bom))
    androidRuntimeClasspath(libs.compose.ui.tooling)
}
