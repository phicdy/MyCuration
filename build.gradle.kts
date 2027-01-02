import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.TestExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    repositories {
        google()
        // See settings.gradle.kts
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
        maven { url = uri("https://www.jetbrains.com/intellij-repository/releases") }
        maven { url = uri("https://jetbrains.bintray.com/intellij-third-party-dependencies") }
    }
    dependencies {
        classpath(libs.gradle)
        classpath("com.google.gms:google-services:4.6.0")
        classpath("com.google.firebase:firebase-crashlytics-gradle:3.0.8")
        classpath(libs.dagger.hilt.gradle)
        classpath(libs.sqldelight.gradle)
    }
}

plugins {
    alias(libs.plugins.kotlin.gradle) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.baselineprofile) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.google.ksp) apply false
}

allprojects {
    repositories {
        google()
        // See settings.gradle.kts
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
        maven {
            url = uri("https://jitpack.io")
            content {
                includeGroup("com.github.deano2390")
            }
        }
    }
}

// Shared with feature_setting, which shows it in the settings screen
val appVersionName by extra("1.14.0")

subprojects {
    when (name) {
        // lint_rules is a plain JVM module with the custom lint rules.
        // baselineprofile configures everything in its own build file.
        "lint_rules", "baselineprofile" -> return@subprojects

        "app" -> {
            apply(plugin = "com.android.application")
            apply(plugin = "com.google.devtools.ksp")
            apply(from = "$rootDir/jacoco.gradle.kts")
        }

        "benchmark" -> apply(plugin = "com.android.test")

        else -> {
            apply(plugin = "com.android.library")
            apply(plugin = "com.google.devtools.ksp")
            apply(from = "$rootDir/jacoco.gradle.kts")
        }
    }

    extensions.configure<CommonExtension> {
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }

        defaultConfig.minSdk = 28

        compileOptions.apply {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }

        testOptions.unitTests.isReturnDefaultValues = true

        // Bug in Gradle plugin 4.0.0
        lint.disable += "RequiredSize"
    }

    // Library modules have no targetSdk/versionName/versionCode in the AGP 9 DSL
    extensions.findByType<ApplicationExtension>()?.defaultConfig?.apply {
        targetSdk = 36
        versionName = appVersionName
        versionCode = 64
    }
    extensions.findByType<TestExtension>()?.defaultConfig?.targetSdk = 36

    extensions.configure<KotlinAndroidProjectExtension> {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }
    }

    // Compose UI tests of the modules with composables run on the JVM with Robolectric
    pluginManager.withPlugin("org.jetbrains.kotlin.plugin.compose") {
        // Including the Android resources fails the test task of a module without tests
        if (!file("src/test").exists()) return@withPlugin
        extensions.configure<CommonExtension> {
            testOptions.unitTests.isIncludeAndroidResources = true
        }
        tasks.withType<Test>().configureEach {
            extensions.configure<JacocoTaskExtension> {
                // Robolectric loads the classes without a location, which JaCoCo skips by default
                isIncludeNoLocationClasses = true
                excludes = listOf("jdk.internal.*")
            }
        }
        dependencies {
            "testImplementation"(platform(rootProject.libs.compose.bom))
            "testImplementation"(rootProject.libs.compose.ui.test.junit4)
            "testImplementation"(rootProject.libs.androidx.test)
            "testImplementation"(rootProject.libs.androidx.test.core)
            // AndroidJUnit4 runs the tests with Robolectric on the JVM, so only the runtime needs it
            "testRuntimeOnly"(rootProject.libs.robolectric)
            // Declares the activity that hosts the content of the Compose tests
            "testRuntimeOnly"(rootProject.libs.compose.ui.test.manifest)
        }
    }

    if (name != "benchmark") {
        dependencies {
            "lintChecks"(project(":lint_rules"))

            val composeBom = platform(rootProject.libs.compose.bom)
            "implementation"(composeBom)
            "implementation"("androidx.compose.material:material")
            "implementation"("androidx.compose.foundation:foundation")
            "implementation"("androidx.compose.ui:ui")
            "implementation"("androidx.compose.ui:ui-tooling-preview")
            "debugImplementation"("androidx.compose.ui:ui-tooling")
            "implementation"("androidx.compose.material:material-icons-core")
            "implementation"("androidx.compose.runtime:runtime-livedata")

            "implementation"("androidx.activity:activity-compose:1.13.1")
            "implementation"("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")

            "testImplementation"(rootProject.libs.junit)
            "testImplementation"("org.mockito.kotlin:mockito-kotlin:6.4.0")
            "testImplementation"(rootProject.libs.assertj)
        }
    }
}
