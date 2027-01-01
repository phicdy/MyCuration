plugins {
    id("com.android.library")
    alias(libs.plugins.google.ksp)
}

android {
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    namespace = "com.phicdy.mycuration.glide"
}

dependencies {
    implementation(libs.glide)
    ksp(libs.glide.compiler)
}
