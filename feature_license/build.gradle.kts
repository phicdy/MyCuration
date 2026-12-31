plugins {
    id("com.android.library")
    alias(libs.plugins.compose.compiler)
}

android {
    buildFeatures {
        compose = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    namespace = "com.phicdy.mycuration.license"
}

dependencies {
    implementation(project(":feature_util"))
    implementation(project(":resource"))

    implementation(libs.appcompat)
    implementation(libs.core)
}
