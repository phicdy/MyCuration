import java.io.ByteArrayOutputStream
import java.io.OutputStream
import javax.inject.Inject

plugins {
    id("com.android.library")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.ksp)
    id("dagger.hilt.android.plugin")
}

// Returns the short hash and subject of HEAD, or "unknown" when git or the repository is not available
abstract class GitLastCommitValueSource : ValueSource<String, ValueSourceParameters.None> {
    @get:Inject
    abstract val execOperations: ExecOperations

    override fun obtain(): String =
        try {
            val output = ByteArrayOutputStream()
            val result = execOperations.exec {
                commandLine("git", "log", "-1", "--format=%h %s")
                standardOutput = output
                errorOutput = OutputStream.nullOutputStream()
                isIgnoreExitValue = true
            }
            val commit = output.toString(Charsets.UTF_8).trim()
            if (result.exitValue == 0 && commit.isNotEmpty()) commit else "unknown"
        } catch (_: Exception) {
            "unknown"
        }
}

android {
    defaultConfig {
        buildConfigField("String", "APP_VERSION_NAME", "\"${rootProject.extra["appVersionName"]}\"")
        buildConfigField("String", "GIT_LAST_COMMIT", "\"\"")
    }
    buildTypes {
        debug {
            val gitLastCommit = providers.of(GitLastCommitValueSource::class) {}.get()
            // Escape the commit subject so that it is a valid Java string literal
            val escapedGitLastCommit = gitLastCommit.replace("\\", "\\\\").replace("\"", "\\\"")
            buildConfigField("String", "GIT_LAST_COMMIT", "\"$escapedGitLastCommit\"")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
    namespace = "com.phicdy.mycuration.setting"
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":feature_license"))
    implementation(project(":feature_util"))
    implementation(project(":repository"))
    implementation(project(":resource"))
    implementation(project(":tracker"))

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.appcompat)
    implementation(libs.core)
    implementation(libs.bundles.lifecycle)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)

    testImplementation(libs.coroutines.test)
}
