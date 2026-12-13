import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.org.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.com.android.kotlin.multiplatform.library)
    alias(libs.plugins.org.jetbrains.kotlin.plugin.serialization)
}

kotlin {
    android {
        namespace = "dev.ridill.oar.shared"
        compileSdk = 37
        minSdk = 29

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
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
        }
    }
}
