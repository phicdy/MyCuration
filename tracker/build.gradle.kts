plugins {
    id("com.android.library")
}

android {
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures {
        buildConfig = true
    }
    namespace = "com.phicdy.mycuration.tracker"

}

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation("com.google.firebase:firebase-analytics")
}
