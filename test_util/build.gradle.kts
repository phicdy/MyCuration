plugins {
    id("com.android.library")
}

android {
    namespace = "com.phicdy.test.util"
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(libs.coroutines.test)
    implementation(libs.junit)
    implementation(project(":core"))
}
