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
    namespace = "com.phicdy.mycuration.filterlist"
}

dependencies {
    implementation(project(":entity"))
    implementation(project(":feature_register_filter"))
    implementation(project(":repository"))
    implementation(project(":resource"))

    implementation(libs.recyclerview)
    implementation(libs.appcompat)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)

    testImplementation(libs.coroutines.test)
}
