plugins {
    id("com.android.library")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.parcelize)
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
    namespace = "com.phicdy.mycuration.articlelist"
    testOptions {
        // Compose Preview Screenshot Testing with AGP test suites.
        // Sources live in src/screenshotTest/kotlin.
        screenshotTests.create("screenshotTest") {
            engineVersion = libs.versions.screenshot.get()
            targetVariants.add("debug")
            dependencies {
                implementation.add(project.dependencies.platform(libs.compose.bom))
                implementation.add(libs.compose.ui.tooling)
                implementation.add(libs.screenshot.validation.api)
            }
        }
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":entity"))
    implementation(project(":feature_util"))
    implementation(project(":resource"))
    implementation(project(":repository"))
    implementation(project(":tracker"))
    implementation(project(":advertisement"))
    implementation(project(":action_article_list"))

    implementation(libs.appcompat)
    implementation(libs.core)
    implementation(libs.recyclerview)
    implementation(libs.lifecycle.runtime)
    implementation(libs.browser)
    implementation(libs.compose.material3)
    implementation(libs.compose.material3.adaptive)
    implementation(libs.compose.material3.adaptive.layout)
    implementation(libs.compose.material3.adaptive.navigation)

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)

    implementation(libs.coil.compose)
    // Coil finds it at runtime to load images from the network
    runtimeOnly(libs.coil.network.okhttp)

    testImplementation(libs.coroutines.test)
}
