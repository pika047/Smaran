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

    signingConfigs {
        // One shared debug key in the repo, instead of a new random one on every CI run, so
        // test APKs install over each other and match the Android OAuth client in Google Cloud.
        // It is a public test key: never use it for a release build.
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
    implementation(project(":feature:backup"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
}
