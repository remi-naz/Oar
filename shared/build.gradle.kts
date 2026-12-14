import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.org.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.com.android.kotlin.multiplatform.library)
    alias(libs.plugins.org.jetbrains.kotlin.plugin.serialization)
    alias(libs.plugins.com.google.devtools.ksp)
    alias(libs.plugins.androidx.room)
}

kotlin {
    android {
        namespace = "dev.ridill.oar.shared"
        compileSdk = 37
        minSdk = 29

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }

        withHostTest {}
    }

    // Compile-only for now: building for iOS proves commonMain uses no JVM-only API
    iosArm64()
    iosSimulatorArm64()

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

            // Room and DataStore (common artifacts)
            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.room.paging)
            implementation(libs.androidx.sqlite.core)
            implementation(libs.androidx.datastore.preferences.core)
        }
        commonTest.dependencies {
            implementation(libs.org.jetbrains.kotlin.test)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.org.jetbrains.kotlinx.coroutines.test)
        }
        // Host tests run on the desktop JVM, which needs the JVM artifact's desktop native library
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.sqlite.bundled.jvm)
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

room {
    schemaDirectory("$projectDir/schemas")
}
