plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.taha.smartalarm"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.taha.smartalarm"
        minSdk = 23
        targetSdk = 33
        versionCode = 1
        versionName = "1.0"
    }
}
