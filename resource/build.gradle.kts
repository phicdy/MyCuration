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
    namespace = "com.phicdy.mycuration.resource"
}

dependencies {
    implementation(libs.material)
}
