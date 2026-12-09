plugins {
    alias(libs.plugins.smaran.android.feature)
}

android {
    namespace = "com.smaran.feature.backup"
}

dependencies {
    implementation(project(":core:drive"))
}
