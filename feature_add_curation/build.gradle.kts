plugins {
    id("com.android.library")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.ksp)
    id("dagger.hilt.android.plugin")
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
    namespace = "com.phicdy.mycuration.feature.addcuration"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":domain"))
    implementation(project(":feature_util"))
    implementation(project(":repository"))
    implementation(project(":resource"))
    implementation(project(":tracker"))
    implementation(project(":util"))

    implementation(libs.appcompat)
    implementation(libs.core)
    implementation(libs.fragment)
    implementation(libs.bundles.lifecycle)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)
}
