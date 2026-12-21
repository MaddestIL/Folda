plugins {
    id("com.android.library")
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.folda.core.designsystem"
    compileSdk = 36

    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
}

dependencies {
    implementation(libs.compose.foundation)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    constraints {
        implementation(libs.activity.compose)
        implementation(libs.lifecycle.runtime.compose)
    }
}
