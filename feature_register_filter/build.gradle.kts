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
    namespace = "com.phicdy.feature_register_filter"
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":entity"))
    implementation(project(":feature_util"))
    implementation(project(":repository"))
    implementation(project(":resource"))
    implementation(project(":tracker"))
    implementation(project(":util"))

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.appcompat)
    implementation(libs.core)
    implementation(libs.bundles.lifecycle)
    implementation(libs.material)

    implementation(libs.coil.compose)
    // Coil finds it at runtime to load images from the network
    runtimeOnly(libs.coil.network.okhttp)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)

    testImplementation(libs.coroutines.test)
}
