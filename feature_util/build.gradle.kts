plugins {
    id("com.android.library")
    alias(libs.plugins.compose.compiler)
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
    namespace = "com.phicdy.mycuration.feature.util"

}

dependencies {
    implementation(project(":repository"))
    implementation(project(":resource"))
    implementation(libs.appcompat)
    implementation(libs.core)
}
