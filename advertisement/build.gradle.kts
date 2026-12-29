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
    namespace = "com.phicdy.mycuration.advertisement"

}

dependencies {
    implementation(libs.recyclerview)
    implementation(libs.appcompat)
}
