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
    namespace = "com.phicdy.mycuration.feature_curated_article_list"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":feature_article_list"))
    implementation(project(":feature_util"))
    implementation(project(":resource"))
    implementation(project(":repository"))
    implementation(project(":tracker"))
    implementation(project(":advertisement"))

    implementation(libs.appcompat)
    implementation(libs.core)
    implementation(libs.lifecycle.runtime)

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)
}
