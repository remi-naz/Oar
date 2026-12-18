import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.org.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.com.android.kotlin.multiplatform.library)
    alias(libs.plugins.org.jetbrains.kotlin.plugin.serialization)
    alias(libs.plugins.com.google.devtools.ksp)
    alias(libs.plugins.androidx.room)
    alias(libs.plugins.org.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    android {
        namespace = "dev.ridill.oar.shared"
        // Matches app: Compose UI (pulled in by Compose Resources) needs API 37.1
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 29

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }

        // Android resources for Robolectric: Compose Resources strings are Android assets
        withHostTest {
            isIncludeAndroidResources = true
        }

        // Packages the Compose Resources (strings) as Android assets
        androidResources {
            enable = true
        }
    }

    // A static framework for the iOS host app; linking it proves every iOS actual and binding exists
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
        // Argon2id for backup encryption, from the vendored reference C sources (Phase 17)
        target.compilations.getByName("main").cinterops.create("argon2") {
            definitionFile.set(project.file("src/nativeInterop/cinterop/argon2.def"))
            includeDirs(
                project.file("src/nativeInterop/argon2/include"),
                project.file("src/nativeInterop/argon2/src"),
            )
        }
    }

    compilerOptions {
        // Same opt-ins as app, for the moved ViewModels and UI
        optIn.addAll(
            "androidx.compose.animation.ExperimentalAnimationApi",
            "androidx.compose.ui.ExperimentalComposeUiApi",
            "androidx.compose.foundation.ExperimentalFoundationApi",
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.compose.foundation.layout.ExperimentalLayoutApi",
            "kotlinx.coroutines.ExperimentalCoroutinesApi",
            "kotlinx.coroutines.FlowPreview",
            "androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi",
            "androidx.compose.ui.text.ExperimentalTextApi",
            "androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi",
            "kotlinx.serialization.ExperimentalSerializationApi",
        )
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.org.jetbrains.kotlinx.coroutines.core)
            implementation(libs.org.jetbrains.kotlinx.serialization.json)
            implementation(libs.org.jetbrains.kotlinx.datetime)
            implementation(project.dependencies.platform(libs.io.insert.koin.bom))
            implementation(libs.io.insert.koin.core)
            implementation(libs.androidx.paging.common)
            implementation(libs.co.touchlab.kermit)
            implementation(libs.com.notkamui.keval)

            // Strings: UiText holds StringResource, so app sees the type and the Res accessors
            api(libs.org.jetbrains.compose.components.resources)
            // The Compose compiler, which the resources plugin requires, needs the runtime
            implementation(libs.org.jetbrains.compose.runtime)

            // Compose UI, ViewModels and navigation (Phase 13)
            implementation(libs.org.jetbrains.compose.foundation)
            implementation(libs.org.jetbrains.compose.animation)
            implementation(libs.org.jetbrains.compose.ui)
            implementation(libs.org.jetbrains.compose.ui.tooling.preview)
            implementation(libs.org.jetbrains.compose.material3)
            implementation(libs.org.jetbrains.compose.material3.windowSize)
            implementation(libs.org.jetbrains.androidx.lifecycle.viewmodel.compose)
            implementation(libs.org.jetbrains.androidx.lifecycle.runtime.compose)
            implementation(libs.org.jetbrains.androidx.lifecycle.viewmodel.navigation3)
            implementation(libs.androidx.navigation3.runtime)
            implementation(libs.org.jetbrains.androidx.navigation3.ui)
            implementation(libs.androidx.paging.compose)
            implementation(libs.io.insert.koin.compose.viewmodel)
            implementation(libs.io.coil.kt.coil3.compose.multiplatform)
            implementation(libs.io.github.alexzhirkevich.compottie)

            // Room and DataStore (common artifacts)
            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.room.paging)
            implementation(libs.androidx.sqlite.core)
            implementation(libs.androidx.datastore.preferences.core)

            // Google Drive REST client for backups (Phase 17); the engine comes from each platform
            implementation(libs.io.ktor.client.core)
        }
        iosMain.dependencies {
            // Room's driver on iOS: the same SQLite build and FTS4 support on every iOS version
            implementation(libs.androidx.sqlite.bundled)
            // AES-256-GCM for backups through CryptoKit (Phase 17)
            implementation(libs.dev.whyoleg.cryptography.core)
            implementation(libs.dev.whyoleg.cryptography.provider.cryptokit)
            // The Drive client's engine, JSON and logging on iOS, as app has them on Android (Phase 17)
            implementation(libs.io.ktor.client.darwin)
            implementation(libs.io.ktor.client.contentNegotiation)
            implementation(libs.io.ktor.serialization.kotlinxJson)
            implementation(libs.io.ktor.client.logging)
        }
        androidMain.dependencies {
            // WindowCompat for the status bar appearance
            implementation(libs.androidx.core.ktx)
        }
        commonTest.dependencies {
            implementation(libs.org.jetbrains.kotlin.test)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.org.jetbrains.kotlinx.coroutines.test)
            implementation(libs.io.ktor.client.mock)
            implementation(libs.io.ktor.client.contentNegotiation)
            implementation(libs.io.ktor.serialization.kotlinxJson)
        }
        // Host tests run on the desktop JVM, which needs the JVM artifact's desktop native library
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.sqlite.bundled.jvm)
            // PlatformTest: Robolectric gives common tests a Context on the host JVM
            implementation(libs.robolectric)
            implementation(libs.androidx.junit)
        }
    }
}

// The Android artifact only carries Android native libraries; the JVM one replaces it in host tests
configurations.named("androidHostTestRuntimeClasspath") {
    exclude(group = "androidx.sqlite", module = "sqlite-bundled-android")
}

dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "dev.ridill.oar.shared.resources"
    generateResClass = always
}

room {
    schemaDirectory("$projectDir/schemas")
}
