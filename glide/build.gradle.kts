plugins {
    id("com.android.library")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.ksp)
}

android {
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures {
        compose = true
    }
    namespace = "com.phicdy.mycuration.glide"
}

dependencies {
    implementation(libs.glide)
    ksp(libs.glide.compiler)
}
