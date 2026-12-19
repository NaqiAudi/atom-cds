plugins {
    id("com.android.application") version "8.5.2"
    id("org.jetbrains.kotlin.android") version "1.9.24"
}

android {
    namespace = "cds"
    compileSdk = 34

    defaultConfig {
        applicationId = "my.atomeggshop.cds"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "0.1-inspector"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
