plugins {
    id("com.android.application")
}

android {
    namespace = "com.saturn.vibecoding.horizon.emulator"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.saturn.vibecoding.horizon.emulator"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "0.1-core-preview"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
}
