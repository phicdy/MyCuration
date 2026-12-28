import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

// The lint version is always the AGP version with its major version increased by 23
val agpVersion: String = libs.versions.gradle.get()
val agpMajor = agpVersion.substringBefore('.')
val lintVersion = "${agpMajor.toInt() + 23}${agpVersion.removePrefix(agpMajor)}"

dependencies {
    // Lint provides these at runtime
    compileOnly("com.android.tools.lint:lint-api:$lintVersion")

    testImplementation("com.android.tools.lint:lint:$lintVersion")
    testImplementation("com.android.tools.lint:lint-tests:$lintVersion")
    testImplementation(libs.junit)
}
