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
        buildConfig = true
        compose = true
    }
    namespace = "com.phicdy.mycuration.feedsearch"
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":entity"))
    implementation(project(":feature_util"))
    implementation(project(":feature_feed_url_hook"))
    implementation(project(":repository"))
    implementation(project(":resource"))
    implementation(project(":tracker"))
    implementation(project(":util"))

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.appcompat)
    implementation(libs.core)
    implementation(libs.bundles.lifecycle)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)

    testImplementation(libs.coroutines.test)
}
