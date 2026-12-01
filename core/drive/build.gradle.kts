plugins {
    alias(libs.plugins.smaran.android.library)
    alias(libs.plugins.smaran.android.hilt)
}

android {
    namespace = "com.smaran.core.drive"
}

dependencies {
    api(project(":core:domain"))
    implementation(libs.play.services.auth)
}
