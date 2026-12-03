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
        versionCode = 24
        versionName = "0.0.24"
    }
    // CI uses an explicit, cached development-only key; local builds use the normal debug key.
    val ciDebugKey = System.getenv("YUNO_DEBUG_KEY")
    if (!ciDebugKey.isNullOrBlank()) {
        signingConfigs.getByName("debug") {
            storeFile = file(ciDebugKey)
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
