// Purpose: Configures the Pocket Bot Android application module.
// Responsibility: Sets app identity, SDK levels, Java compatibility, and build types.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
dependencies {
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}

android {
    namespace = "com.kingdynasty.pocketbot"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.kingdynasty.pocketbot"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}
