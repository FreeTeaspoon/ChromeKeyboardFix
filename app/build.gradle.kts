plugins {
    id("com.android.application")
}

android {
    namespace = "dev.freeteaspoon.chromekeyboardfix"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.freeteaspoon.chromekeyboardfix"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Personal-use module: sign with the local debug key so reinstalls stay consistent.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    compileOnly("de.robv.android.xposed:api:82")
}
