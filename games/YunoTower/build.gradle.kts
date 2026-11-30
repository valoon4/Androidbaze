plugins {
    id("com.android.application") version "8.7.3"
}
android {
    namespace = "com.valoon4.yunotower"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.valoon4.yunotower"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "0.0.2"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
