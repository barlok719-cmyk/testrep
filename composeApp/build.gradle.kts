import java.util.Base64
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    if (System.getProperty("os.name").orEmpty().contains("Mac", ignoreCase = true)) {
        listOf(
            iosX64(),
            iosArm64(),
            iosSimulatorArm64(),
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "ComposeApp"
                isStatic = true
            }
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            implementation("androidx.core:core-ktx:1.15.0")
            implementation("io.coil-kt:coil-compose:2.7.0")
            implementation("io.coil-kt:coil-gif:2.7.0")
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

val debugKeystoreFile = file("keystore/zombiq-debug.jks")
if (!debugKeystoreFile.exists()) {
    val b64 = file("keystore/zombiq-debug.jks.b64")
    if (b64.exists()) {
        debugKeystoreFile.parentFile?.mkdirs()
        debugKeystoreFile.writeBytes(
            Base64.getDecoder().decode(
                b64.readText().filter { !it.isWhitespace() }
            )
        )
    }
}

android {
    namespace = "icq.classic.remake"
    compileSdk = 35

    defaultConfig {
        applicationId = "icq.classic.remake"
        minSdk = 26
        targetSdk = 35
        versionCode = 3
        versionName = "0.1.2"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    signingConfigs {
        create("debugShared") {
            storeFile = file("keystore/zombiq-debug.jks")
            storePassword = "zombiqdebug"
            keyAlias = "zombiq"
            keyPassword = "zombiqdebug"
        }
    }
    buildFeatures {
        compose = true
    }
    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debugShared")
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "icq.resources"
}
