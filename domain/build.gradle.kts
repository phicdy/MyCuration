plugins {
    id("com.android.library")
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
    namespace = "com.phicdy.mycuration.domain"
}

dependencies {
    implementation(project(":entity"))
    implementation(project(":repository"))
    implementation(project(":util"))

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.retrofit)
    implementation(libs.okhttp)

    implementation(libs.jsoup)

    implementation(libs.timber)

    implementation(libs.javax.inject)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)
}
