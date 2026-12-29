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
    testOptions {
        // The RSS parser needs the XmlPullParser of Android, so its tests run with Robolectric
        unitTests.all {
            it.extensions.configure<JacocoTaskExtension> {
                // Robolectric loads the classes without a location, which JaCoCo skips by default
                isIncludeNoLocationClasses = true
                excludes = listOf("jdk.internal.*")
            }
        }
    }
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

    testImplementation(libs.coroutines.test)
    testImplementation(libs.mockwebserver)
    testImplementation(libs.androidx.test)
    // AndroidJUnit4 runs the tests with Robolectric on the JVM, so only the runtime needs it
    testRuntimeOnly(libs.robolectric)
}
