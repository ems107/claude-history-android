import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

/**
 * The signing key never lives in this repository, and neither does
 * `keystore.properties`: both are read from a folder outside it, so a machine
 * without that folder can build debug APKs and nothing else -- which is the
 * right default, because a release signed with a different key cannot install
 * over an existing one. `scripts/release.ps1` looks in the same place.
 */
val secretsDir = rootProject.file(
    providers.environmentVariable("CLAUDE_HISTORY_ANDROID_SECRETS_DIR").orNull?.ifBlank { null }
        ?: "C:/Claude/secrets/claude-history-android"
)
val keystoreFile = secretsDir.resolve("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystoreFile.exists()) keystoreFile.inputStream().use { load(it) }
}
val hasReleaseKey = keystoreProperties.getProperty("storeFile") != null
if (!hasReleaseKey) {
    logger.warn("No release key in $keystoreFile: debug APKs get the debug key and cannot be upgraded into.")
}

android {
    namespace = "io.github.ems107.claudehistory"
    compileSdk = 37

    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "io.github.ems107.claudehistory"
        // The floor is the Urovo DT50 (Android 9), the ceiling a Galaxy S25.
        minSdk = 28
        targetSdk = 36
        versionCode = 10201
        versionName = "1.2.1"
    }

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
        }
        debug {
            // Signed with the release key when there is one, and that is not a
            // convenience: Android refuses to install over an app whose
            // signature differs, so a debug build carrying the debug key can
            // only be replaced by a release APK after UNINSTALLING it -- which
            // takes the configured servers and their passwords with it, because
            // the key that encrypted them lives and dies with the install.
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// Without the key AGP would happily produce an unsigned release APK, which
// installs nowhere. Better to stop and say where the key was looked for.
if (!hasReleaseKey) {
    val message = "No release key in $keystoreFile. Set CLAUDE_HISTORY_ANDROID_SECRETS_DIR to the folder that has keystore.properties."
    tasks.matching { it.name == "packageRelease" }.configureEach {
        doFirst { throw GradleException(message) }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.webkit)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)

    debugImplementation(libs.compose.ui.tooling)
}
