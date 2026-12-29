import com.android.build.api.artifact.SingleArtifact
import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.google.ksp)
    id("com.google.firebase.crashlytics")
    id("dagger.hilt.android.plugin")
    id("com.google.gms.google-services")
}

// Fixed debug keystore provided by CI so debug APKs can be installed over each other.
// When these are absent (local builds), the default debug keystore is used.
val debugKeystorePath = providers.environmentVariable("DEBUG_KEYSTORE_PATH").orNull
val debugKeystorePassword = providers.environmentVariable("DEBUG_KEYSTORE_PASSWORD").orNull
val debugKeyAlias = providers.environmentVariable("DEBUG_KEY_ALIAS").orNull
val debugKeyPassword = providers.environmentVariable("DEBUG_KEY_PASSWORD").orNull
val useFixedDebugKeystore = listOf(debugKeystorePath, debugKeystorePassword, debugKeyAlias, debugKeyPassword)
    .none { it.isNullOrEmpty() }

// CI builds the debug APK for phones only, so it limits native libraries to these ABIs
// (comma separated, e.g. "arm64-v8a"). Local builds keep every ABI for emulators.
val debugAbiFilters = providers.environmentVariable("DEBUG_ABI_FILTERS").orNull

android {
    defaultConfig {
        applicationId = "com.phicdy.mycuration"
        multiDexEnabled = true

        testApplicationId = "com.phicdy.mycuration.test"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            keyAlias = property("RELEASE_KEY_ALIAS").toString()
            storeFile = file(property("RELEASE_STORE_FILE_PATH").toString())
            keyPassword = property("RELEASE_KEY_PASSWORD").toString()
            storePassword = property("RELEASE_STORE_PASSWORD").toString()
        }
        if (useFixedDebugKeystore) {
            create("fixedDebug") {
                storeFile = file(debugKeystorePath!!)
                storePassword = debugKeystorePassword
                keyAlias = debugKeyAlias
                keyPassword = debugKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            if (useFixedDebugKeystore) {
                signingConfig = signingConfigs.getByName("fixedDebug")
            }
            if (!debugAbiFilters.isNullOrEmpty()) {
                ndk {
                    abiFilters += debugAbiFilters.split(",").map { it.trim() }
                }
            }
            configure<CrashlyticsExtension> {
                mappingFileUploadEnabled = false
            }
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.txt")
            signingConfig = signingConfigs.getByName("release")

            configure<CrashlyticsExtension> {
                mappingFileUploadEnabled = false
            }
        }
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }

    buildFeatures {
        buildConfig = true
    }

    testOptions {
        animationsDisabled = true
        managedDevices {
            localDevices {
                // Run with ./gradlew :app:pixel6Api30DebugAndroidTest
                create("pixel6Api30") {
                    device = "Pixel 6"
                    sdkVersion = 30
                    // Automated Test Device image, optimized for instrumented tests
                    systemImageSource = "aosp-atd"
                    // Match the x86_64 emulator used before instead of the 32-bit default
                    require64Bit = true
                    testedAbi = "x86_64"
                }
            }
        }
    }
    packaging {
        resources {
            excludes += listOf("META-INF/AL2.0", "META-INF/LGPL2.1")
        }
    }


    namespace = "com.phicdy.mycuration"
    lint {
        abortOnError = true
        disable += listOf("MissingTranslation", "RtlHardcoded")
        lintConfig = file("lint.xml")
    }
}

dependencies {
    androidTestImplementation(libs.uiautomator)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test)
    androidTestImplementation(libs.spoon)
    androidTestImplementation(libs.mockwebserver)
    androidTestImplementation(libs.espresso)
    androidTestImplementation(libs.assertj)
    androidTestImplementation(libs.coroutines.test)
    androidTestImplementation(project(":test_util"))

    val composeBom = platform(libs.compose.bom)
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    implementation(project(":core"))
    implementation(project(":di_common"))
    implementation(project(":domain"))
    implementation(project(":entity"))
    implementation(project(":feature_add_curation"))
    implementation(project(":feature_article_list"))
    implementation(project(":feature_curated_article_list"))
    implementation(project(":feature_curation_list"))
    implementation(project(":feature_feed_search"))
    implementation(project(":feature_feed_url_hook"))
    implementation(project(":feature_filter_list"))
    implementation(project(":feature_license"))
    implementation(project(":feature_register_filter"))
    implementation(project(":feature_rss_list"))
    implementation(project(":feature_setting"))
    implementation(project(":feature_top"))
    implementation(project(":repository"))
    implementation(project(":resource"))
    implementation(project(":util"))
    implementation(project(":tracker"))
    implementation(project(":advertisement"))
    implementation(project(":admob"))
    implementation(libs.appcompat)
    implementation(libs.work)
    implementation(libs.material)
    implementation(libs.core.splashscreen)
    implementation(libs.preference)

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    debugImplementation(libs.flipper)
    debugImplementation(libs.soloader)
    releaseImplementation(libs.flipper.noop)

    implementation(platform(libs.firebase.bom))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-crashlytics")

    implementation(libs.retrofit)
    implementation(libs.okhttp)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)

    implementation(libs.timber)

    implementation(libs.sqldelight)
    implementation(libs.sqlite)

    implementation(libs.profileinstaller)
    baselineProfile(project(":baselineprofile"))
}

// Copies the debug APK to COPY_BUILD_DESTINATION after each assembleDebug
val copyDebugApk by tasks.registering(Copy::class) {
    description = "Copies the debug APK to COPY_BUILD_DESTINATION."
    include("**/*.apk")
    into(providers.gradleProperty("COPY_BUILD_DESTINATION"))
    doNotTrackState("The destination can be any folder, with files from outside this build")
}
androidComponents {
    onVariants(selector().withName("debug")) { variant ->
        copyDebugApk.configure {
            from(variant.artifacts.get(SingleArtifact.APK))
        }
    }
}
tasks.named { it == "assembleDebug" }.configureEach {
    finalizedBy(copyDebugApk)
}
