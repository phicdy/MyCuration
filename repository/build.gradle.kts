plugins {
    id("com.android.library")
    id("dagger.hilt.android.plugin")
    id("app.cash.sqldelight")
}

sqldelight {
    databases {
        create("Database") {
            packageName = "com.phicdy.mycuration.repository"
        }
    }
}

android {
    namespace = "com.phicdy.mycuration.repository"

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":entity"))
    implementation(project(":di_common"))
    implementation(project(":util"))

    implementation(libs.annotation)

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.retrofit)

    implementation(libs.timber)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)

    implementation(libs.sqldelight)
    implementation(libs.sqldelight.coroutines)

    implementation(libs.sqlite)

    testImplementation(libs.coroutines.test)
    testImplementation(libs.sqldelight.sqlite.driver)
}
