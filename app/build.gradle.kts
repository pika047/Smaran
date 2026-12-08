plugins {
    alias(libs.plugins.smaran.android.application)
    alias(libs.plugins.smaran.android.compose)
    alias(libs.plugins.smaran.android.hilt)
}

android {
    namespace = "com.smaran.app"

    defaultConfig {
        applicationId = "com.smaran.app"
        versionCode = 1
        versionName = "0.1.0"
    }

    // A fixed debug key, so every CI debug build can update the app in place without
    // wiping its data. Debug-only and deliberately public; release builds must use a
    // separate private key that is never committed.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

dependencies {
    implementation(project(":core:ui"))
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":core:security"))
    implementation(project(":core:reminders"))
    implementation(project(":core:calendar"))
    implementation(project(":feature:today"))
    implementation(project(":feature:notes"))
    implementation(project(":feature:upcoming"))
    implementation(project(":feature:occasions"))
    implementation(project(":feature:notebook"))
    implementation(project(":feature:settings"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
}
